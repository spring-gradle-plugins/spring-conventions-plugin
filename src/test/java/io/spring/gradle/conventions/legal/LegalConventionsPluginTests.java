/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.gradle.conventions.legal;

import java.nio.file.Path;

import io.spring.gradle.conventions.settings.SpringConventionsExtension;
import org.gradle.api.Project;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link LegalConventionsPlugin}.
 *
 * @author Andy Wilkinson
 */
class LegalConventionsPluginTests {

	@Test
	void applyingPluginRegistersPrepareLegalResources(@TempDir Path projectDir) {
		Project project = ProjectBuilder.builder().withProjectDir(projectDir.toFile()).build();
		project.getExtensions()
			.create("spring", SpringConventionsExtension.class, project.provider(project::getRootDir));
		project.getPlugins().apply(LegalConventionsPlugin.class);
		assertThat(project.getTasks().findByName("prepareLegalResources")).isInstanceOf(PrepareLegalResources.class);
	}

}
