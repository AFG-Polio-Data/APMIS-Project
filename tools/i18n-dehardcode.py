#!/usr/bin/env python3
"""De-hardcode apmis-flow UI strings: assign caption keys and reuse existing
translations where possible.

For a given source-module filter, this script:
  1. scans apmis-flow for hardcoded UI strings,
  2. reuses an existing captions.properties key when the English value matches,
  3. otherwise allocates a new key + Captions.java constant and appends the key
     (English value) to captions.properties and an English placeholder to the
     Dari/Pashto variants,
  4. prints a mapping table (string -> key -> constant) for the Java edits.

Usage:
    python tools/i18n-dehardcode.py messaging
"""
import collections
import io
import os
import re
import sys

REPO_ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), os.pardir))
RES_DIR = os.path.join(REPO_ROOT, "sormas-api", "src", "main", "resources")
WEB_SRC = os.path.join(REPO_ROOT, "apmis-flow", "src", "main", "java")
CAPTIONS_JAVA = os.path.join(RES_DIR, os.pardir, "java", "de", "symeda", "sormas",
                             "api", "i18n", "Captions.java")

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
            if not line or line.lstrip().startswith(("#", "!")):
                continue
            match = re.match(r"^\s*([A-Za-z0-9_.-]+)\s*=\s*(.*)$", line)
            if match:
                entries[match.group(1)] = match.group(2).strip()
    return entries


def load_constants(path):
    """Return {constant_name: key} and {key: constant_name} from Captions.java."""
    name_to_key = {}
    key_to_name = {}
    pattern = re.compile(r'String\s+([A-Za-z0-9_]+)\s*=\s*"([^"]+)"\s*;')
    with io.open(path, encoding="utf-8", errors="replace") as handle:
        for line in handle:
            if line.lstrip().startswith("//"):
                continue
            match = pattern.search(line)
            if match:
                name_to_key[match.group(1)] = match.group(2)
                key_to_name[match.group(2)] = match.group(1)
    return name_to_key, key_to_name


def scan(src_dir, module_filter=None):
    findings = []
    for root, _dirs, files in os.walk(src_dir):
        for filename in files:
            if not filename.endswith(".java"):
                continue
            path = os.path.join(root, filename)
            rel = os.path.relpath(path, REPO_ROOT)
            if module_filter and module_filter not in rel:
                continue
            with io.open(path, encoding="utf-8", errors="replace") as handle:
                for lineno, line in enumerate(handle, 1):
                    if line.lstrip().startswith("//"):
                        continue
                    for pattern in HARDCODED_PATTERNS:
                        for match in pattern.finditer(line):
                            findings.append((rel, lineno, match.group(1)))
    return findings


def camel_case(text):
    words = re.split(r"[^A-Za-z0-9]+", text.strip())
    words = [w for w in words if w]
    if not words:
        return "key"
    out = words[0].lower()
    for word in words[1:]:
        out += word[0].upper() + word[1:].lower()
    return out


def find_existing(string, english, by_value, name_to_key):
    target = string.strip().casefold()
    candidates = [camel_case(string)]
    words = string.strip().split()
    if len(words) == 1 and words[0][0].isupper():
        candidates.append("action" + words[0][0].upper() + words[0][1:])
    for candidate in candidates:
        if candidate in english and english[candidate].strip().casefold() == target:
            return candidate
    for key in by_value.get(target, []):
        return key
    return None


def main():
    module_filter = sys.argv[1] if len(sys.argv) > 1 else None
    english = load_properties(os.path.join(RES_DIR, "captions.properties"))
    by_value = collections.defaultdict(list)
    for key, value in english.items():
        by_value[value.casefold()].append(key)
    name_to_key, key_to_name = load_constants(CAPTIONS_JAVA)

    findings = scan(WEB_SRC, module_filter)
    distinct = []
    seen = set()
    for _rel, _lineno, text in findings:
        if text.strip().casefold() not in seen:
            seen.add(text.strip().casefold())
            distinct.append(text.strip())

    new_keys = {}
    new_constants = {}
    mapping = []
    for text in distinct:
        existing_key = find_existing(text, english, by_value, name_to_key)
        if existing_key:
            constant = key_to_name.get(existing_key, camel_case(text))
            if constant in name_to_key and name_to_key[constant] != existing_key:
                constant = camel_case(text)
                while constant in name_to_key:
                    constant += "2"
            mapping.append((text, existing_key, constant, False))
        else:
            key = camel_case(text)
            base = key
            i = 2
            while key in english:
                key = "%s%d" % (base, i)
                i += 1
            constant = base
            while constant in name_to_key or constant in new_constants:
                constant = base + str(i)
                i += 1
            new_keys[key] = text
            new_constants[constant] = key
            mapping.append((text, key, constant, True))

    print("== Mapping (%d distinct strings) ==" % len(mapping))
    for text, key, constant, is_new in sorted(mapping, key=lambda r: (not r[3], r[0].casefold())):
        flag = "NEW " if is_new else "reuse"
        print("  [%s] %-42r -> %s  (%s)" % (flag, text, key, constant))

    if new_keys:
        with io.open(os.path.join(RES_DIR, "captions.properties"), "a", encoding="utf-8") as handle:
            handle.write("\n# apmis-flow de-hardcoded captions\n")
            for key in sorted(new_keys):
                handle.write("%s=%s\n" % (key, new_keys[key]))
        for variant in ("captions_fa-AF.properties", "captions_ps-AF.properties"):
            path = os.path.join(RES_DIR, variant)
            current = load_properties(path)
            with io.open(path, "a", encoding="utf-8") as handle:
                handle.write("\n# apmis-flow de-hardcoded captions\n")
                for key in sorted(new_keys):
                    if key not in current:
                        handle.write("%s=%s\n" % (key, new_keys[key]))
        with io.open(CAPTIONS_JAVA, encoding="utf-8") as handle:
            content = handle.read()
        insertion = "\n".join("	String %s = \"%s\";" % (name, key) for name, key in sorted(new_constants.items()))
        idx = content.rfind("}")
        content = content[:idx] + insertion + "\n" + content[idx:]
        with io.open(CAPTIONS_JAVA, "w", encoding="utf-8") as handle:
            handle.write(content)
        print("\nAdded %d new keys and %d constants." % (len(new_keys), len(new_constants)))


if __name__ == "__main__":
    main()
