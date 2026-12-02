#!/usr/bin/env python3
"""APMIS/SORMAS internationalization audit.

Measures translation completeness for the shared caption files and flags
hardcoded UI strings in the web (apmis-flow) and Android (sormas-app) clients.

Usage:
    python tools/i18n-audit.py [--untranslated-csv PATH] [--fail-on-hardcoded]

Exit codes:
    0  audit completed
    1  missing/empty caption keys found (structural parity broken)
    2  hardcoded strings found (only with --fail-on-hardcoded)
"""
import argparse
import io
import os
import re
import sys

REPO_ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), os.pardir))
RES_DIR = os.path.join(REPO_ROOT, "sormas-api", "src", "main", "resources")
WEB_SRC = os.path.join(REPO_ROOT, "apmis-flow", "src", "main", "java")
APP_SRC = os.path.join(REPO_ROOT, "sormas-app", "app", "src", "main", "java")

LANGUAGES = {
    "Dari (fa-AF)": "captions_fa-AF.properties",
    "Pashto (ps-AF)": "captions_ps-AF.properties",
}

CAPTIONS_JAVA = os.path.join(REPO_ROOT, "sormas-api", "src", "main", "java",
                             "de", "symeda", "sormas", "api", "i18n", "Captions.java")
STRINGS_JAVA = os.path.join(REPO_ROOT, "sormas-api", "src", "main", "java",
                            "de", "symeda", "sormas", "api", "i18n", "Strings.java")

# A hardcoded string is a Java string literal that starts with an uppercase
# letter and is passed to a UI-setting API. Punctuation is allowed inside the
# literal (e.g. "Are you sure?"); the scan only looks at the listed APIs.
HARDCODED_PATTERNS = [
    re.compile(r'new\s+(?:Button|Label|H[1-6]|Span|Paragraph|Anchor|Text|Div|NativeLabel)\s*\(\s*"([A-Z][^"]*)"'),
    re.compile(r'\.set(?:Text|Label|Header|Placeholder|Description|Title|Message)\s*\(\s*"([A-Z][^"]*)"'),
    re.compile(r'\.set(?:Positive|Negative|Neutral)Button\s*\(\s*"([A-Z][^"]*)"'),
    re.compile(r'new\s+AppNavItem\s*\(\s*"([A-Z][^"]*)"'),
]


def load_properties(path):
    entries = {}
    if not os.path.exists(path):
        return entries
    with io.open(path, encoding="utf-8", errors="replace") as handle:
        for line in handle:
            line = line.rstrip("\n")
            if not line or line.lstrip().startswith(("#", "!")):
                continue
            match = re.match(r"^\s*([A-Za-z0-9_.-]+)\s*=\s*(.*)$", line)
            if match:
                entries[match.group(1)] = match.group(2).strip()
    return entries


def caption_gaps(english):
    gaps = {}
    for name, filename in LANGUAGES.items():
        target = load_properties(os.path.join(RES_DIR, filename))
        missing = [k for k in english if k not in target]
        empty = [k for k in english if k in target and not target[k] and english[k]]
        untranslated = sorted(
            k for k in english
            if k in target and english[k] and target[k]
            and target[k].casefold() == english[k].casefold()
        )
        gaps[name] = {
            "file": filename,
            "missing": sorted(missing),
            "empty": sorted(empty),
            "untranslated": untranslated,
        }
    return gaps


def constant_keys(java_file):
    """Extract the string-literal keys declared in Captions.java / Strings.java."""
    keys = {}
    if not os.path.exists(java_file):
        return keys
    pattern = re.compile(r'String\s+([A-Za-z0-9_]+)\s*=\s*"([^"]+)"\s*;')
    with io.open(java_file, encoding="utf-8", errors="replace") as handle:
        for line in handle:
            match = pattern.search(line)
            if match:
                keys[match.group(1)] = match.group(2)
    return keys


def missing_constant_keys(java_file, base_keys):
    """Constants whose literal key has no entry in the base properties file."""
    missing = []
    for name, key in sorted(constant_keys(java_file).items()):
        if key not in base_keys:
            missing.append((name, key))
    return missing


def scan_hardcoded(src_dir):
    findings = []
    for root, _dirs, files in os.walk(src_dir):
        for filename in files:
            if not filename.endswith(".java"):
                continue
            path = os.path.join(root, filename)
            rel = os.path.relpath(path, REPO_ROOT)
            try:
                with io.open(path, encoding="utf-8", errors="replace") as handle:
                    for lineno, line in enumerate(handle, 1):
                        if line.lstrip().startswith("//"):
                            continue
                        for pattern in HARDCODED_PATTERNS:
                            for match in pattern.finditer(line):
                                findings.append((rel, lineno, match.group(1)))
            except OSError:
                continue
    return findings


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--untranslated-csv", help="Write untranslated keys to CSV for translators")
    parser.add_argument("--fail-on-hardcoded", action="store_true", help="Exit 2 if hardcoded strings exist")
    args = parser.parse_args()

    english = load_properties(os.path.join(RES_DIR, "captions.properties"))
    gaps = caption_gaps(english)

    print("== Caption translation completeness (base: %d keys) ==" % len(english))
    parity_broken = False
    for name, info in gaps.items():
        print("\n[%s] %s" % (name, info["file"]))
        print("  missing keys          : %d" % len(info["missing"]))
        print("  empty values          : %d" % len(info["empty"]))
        print("  untranslated (== EN)  : %d" % len(info["untranslated"]))
        if info["missing"]:
            parity_broken = True
            for key in info["missing"]:
                print("    MISSING %-40s en=%r" % (key, english.get(key, "")))
        if info["empty"]:
            parity_broken = True
            for key in info["empty"]:
                print("    EMPTY   %-40s en=%r" % (key, english.get(key, "")))

    web_findings = scan_hardcoded(WEB_SRC)
    app_findings = scan_hardcoded(APP_SRC)
    print("\n== Hardcoded UI strings ==")
    print("  apmis-flow (web) : %d" % len(web_findings))
    print("  sormas-app (Android) : %d" % len(app_findings))
    for rel, lineno, text in web_findings[:40] + app_findings[:40]:
        print("    %s:%d  %r" % (rel, lineno, text))

    strings_base = load_properties(os.path.join(RES_DIR, "strings.properties"))
    print("\n== Captions.java / Strings.java constants without base keys ==")
    captions_missing = missing_constant_keys(CAPTIONS_JAVA, english)
    strings_missing = missing_constant_keys(STRINGS_JAVA, strings_base)
    print("  Captions.java constants missing base key : %d" % len(captions_missing))
    print("  Strings.java constants missing base key  : %d" % len(strings_missing))
    for name, key in captions_missing[:40] + strings_missing[:40]:
        print("    %-30s -> %r" % (name, key))
    if captions_missing or strings_missing:
        parity_broken = True

    if args.untranslated_csv:
        rows = ["language,file,key,english_value"]
        for name, info in gaps.items():
            for key in info["untranslated"]:
                rows.append("%s,%s,%s,\"%s\"" % (
                    name, info["file"], key, english.get(key, "").replace('"', '""')))
        out_path = args.untranslated_csv
        with io.open(out_path, "w", encoding="utf-8", newline="") as handle:
            handle.write("\n".join(rows) + "\n")
        print("\nWrote untranslated-key report to %s" % out_path)

    if parity_broken:
        sys.exit(1)
    if args.fail_on_hardcoded and (web_findings or app_findings):
        sys.exit(2)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
