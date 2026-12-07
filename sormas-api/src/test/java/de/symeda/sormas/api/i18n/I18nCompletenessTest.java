package de.symeda.sormas.api.i18n;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

import org.junit.Test;

/**
 * Guards structural parity of the shared caption files: every English caption
 * with a non-empty value must exist and be non-empty in Dari and Pashto.
 *
 * This test intentionally does not assert translation quality (i.e. that a
 * value differs from the English text); run tools/i18n-audit.py for that
 * reporting, which exports untranslated keys for translators.
 */
public class I18nCompletenessTest {

	private static final String[] TARGET_FILES = {
		"captions_fa-AF.properties",
		"captions_ps-AF.properties" };

	@Test
	public void captionsAreCompleteInDariAndPashto() throws IOException {
		Properties english = load("captions.properties");

		for (String targetFile : TARGET_FILES) {
			Properties target = load(targetFile);

			for (String key : english.stringPropertyNames()) {
				String englishValue = english.getProperty(key);
				if (englishValue == null || englishValue.trim().isEmpty()) {
					continue; // empty placeholder in the base file is allowed
				}

				assertTrue("Missing key '" + key + "' in " + targetFile, target.containsKey(key));

				String translated = target.getProperty(key);
				assertNotNull("Missing value for key '" + key + "' in " + targetFile, translated);
				assertFalse("Empty value for key '" + key + "' in " + targetFile, translated.trim().isEmpty());
			}
		}
	}

	private Properties load(String resourceName) throws IOException {
		Properties properties = new Properties();
		InputStream stream = getClass().getClassLoader().getResourceAsStream(resourceName);
		assertNotNull("Resource not found on classpath: " + resourceName, stream);
		try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
			properties.load(reader);
		}
		return properties;
	}
}
