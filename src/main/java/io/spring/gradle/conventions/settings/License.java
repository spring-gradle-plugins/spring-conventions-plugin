/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.gradle.conventions.settings;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Enumeration of supported licenses.
 *
 * @author Andy Wilkinson
 */
public enum License {

	/**
	 * The open source Apache license.
	 */
	APACHE("Apache License, Version 2.0", "https://www.apache.org/licenses/LICENSE-2.0", "Apache License"),

	/**
	 * The commercial Broadcom Foundation Agreement license.
	 */
	BROADCOM("Broadcom Foundation Agreement", "https://www.broadcom.com/company/legal/licensing",
			"Foundation Agreement");

	private final String name;

	private final String url;

	private final String eyecatcher;

	License(String name, String url, String eyecatcher) {
		this.name = name;
		this.url = url;
		this.eyecatcher = eyecatcher;
	}

	public String getName() {
		return this.name;
	}

	public String getUrl() {
		return this.url;
	}

	public static License detect(File root) {
		try {
			Path licenseFile = root.toPath().resolve("LICENSE");
			String content = new String(Files.readAllBytes(licenseFile), StandardCharsets.UTF_8);
			for (License license : License.values()) {
				if (content.contains(license.eyecatcher)) {
					return license;
				}
			}
			throw new IllegalArgumentException(
					String.format("File '%s' does not contain a recognized license", licenseFile));
		}
		catch (IOException ex) {
			throw new UncheckedIOException(ex);
		}
	}

}
