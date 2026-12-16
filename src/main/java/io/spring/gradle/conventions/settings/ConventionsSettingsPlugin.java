/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.gradle.conventions.settings;

import org.gradle.api.Plugin;
import org.gradle.api.initialization.Settings;

/**
 * {@link Settings} {@link Plugin plugin} for Spring conventions.
 *
 * @author Andy Wilkinson
 */
public class ConventionsSettingsPlugin implements Plugin<Settings> {

	@Override
	public void apply(Settings target) {
		SpringConventionsExtension conventionsSettings = target.getExtensions()
			.create("spring", SpringConventionsExtension.class, target.getProviders().provider(target::getRootDir));
		target.getGradle()
			.beforeProject((project) -> project.getExtensions()
				.add(SpringConventionsExtension.class, "spring", conventionsSettings));
	}

}
