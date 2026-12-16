/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.gradle.conventions.settings;

import java.io.File;
import java.util.function.Function;

/**
 * Enumeration of known availabilities.
 *
 * @author Andy Wilkinson
 */
public enum Availability {

	/**
	 * The project is available commercially only to paying customers.
	 */
	COMMERCIAL(License.BROADCOM, (project) -> String.format("https://enterprise.spring.io/projects/%s", project)),

	/**
	 * The project is available as OSS.
	 */
	OSS(License.APACHE, (project) -> String.format("https://spring.io/projects/%s", project));

	private final License license;

	private final Function<String, String> projectUrl;

	Availability(License license, Function<String, String> projectUrl) {
		this.license = license;
		this.projectUrl = projectUrl;
	}

	public String urlOf(String project) {
		return this.projectUrl.apply(project);
	}

	public License getLicense() {
		return this.license;
	}

	public static Availability detect(File root) {
		License license = License.detect(root);
		for (Availability buildType : Availability.values()) {
			if (buildType.license == license) {
				return buildType;
			}
		}
		throw new IllegalStateException("No build type for license '" + license.name() + "'");
	}

}
