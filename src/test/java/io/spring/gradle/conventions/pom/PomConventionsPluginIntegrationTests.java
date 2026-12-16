/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.gradle.conventions.pom;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import io.spring.gradle.conventions.junit.GradleTest;
import io.spring.gradle.conventions.settings.License;
import org.gradle.testkit.runner.GradleRunner;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.Parameter;
import org.junit.jupiter.params.ParameterizedClass;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link PomConventionsPlugin}.
 */
@ParameterizedClass
@EnumSource(License.class)
class PomConventionsPluginIntegrationTests {

	@Parameter
	private License license;

	@GradleTest
	void pomIsConfigured(GradleRunner gradleRunner, @TempDir Path projectDir) throws IOException {
		List<String> settings = new ArrayList<>();
		settings.add("plugins {");
		settings.add("    id 'io.spring.conventions.settings'");
		settings.add("}");
		settings.add("spring {");
		settings.add("    projectIdentifier = 'spring-example'");
		settings.add("}");
		settings.add("rootProject.name = 'spring-example'");
		Files.write(projectDir.resolve("settings.gradle"), settings, StandardOpenOption.CREATE_NEW);
		List<String> build = new ArrayList<>();
		build.add("plugins {");
		build.add("    id 'io.spring.conventions.pom'");
		build.add("    id 'java'");
		build.add("    id 'maven-publish'");
		build.add("}");
		build.add("java {");
		build.add("    withSourcesJar()");
		build.add("    withJavadocJar()");
		build.add("}");
		build.add("");
		build.add("publishing {");
		build.add("    repositories {");
		build.add("        maven {");
		build.add("            name = 'test'");
		build.add("            url = layout.buildDirectory.dir('test-repository')");
		build.add("        }");
		build.add("    }");
		build.add("    publications {");
		build.add("        publication(MavenPublication) {");
		build.add("            group = 'org.springframework.example'");
		build.add("            version = '1.0.0'");
		build.add("            from components.java");
		build.add("        }");
		build.add("    }");
		build.add("}");
		Files.write(projectDir.resolve("build.gradle"), build, StandardOpenOption.CREATE_NEW);
		try (InputStream in = getClass().getClassLoader()
			.getResourceAsStream(this.license.name().toLowerCase(Locale.ROOT) + "-license.txt")) {
			Files.copy(in, projectDir.resolve("LICENSE"));
		}
		Files.write(projectDir.resolve("NOTICE"), Arrays.asList("notice"), StandardOpenOption.CREATE_NEW);
		gradleRunner.withProjectDir(projectDir.toFile())
			.withArguments("publishAllPublicationsToTestRepository")
			.build();
		List<String> pomContent = Files.readAllLines(projectDir.resolve(
				"build/test-repository/org/springframework/example/spring-example/1.0.0/spring-example-1.0.0.pom"));
		List<String> expected = new ArrayList<>();
		if (this.license == License.APACHE) {
			expected.add("  <url>https://spring.io/projects/spring-example</url>");
		}
		else {
			expected.add("  <url>https://enterprise.spring.io/projects/spring-example</url>");
		}
		expected.add("  <organization>");
		expected.add("    <name>Broadcom Inc.</name>");
		expected.add("    <url>https://spring.io</url>");
		expected.add("  </organization>");
		expected.add("  <developers>");
		expected.add("    <developer>");
		expected.add("      <name>Spring</name>");
		expected.add("      <email>ask@spring.io</email>");
		expected.add("      <organization>Broadcom Inc.</organization>");
		expected.add("      <organizationUrl>https://spring.io</organizationUrl>");
		expected.add("    </developer>");
		expected.add("  </developers>");
		if (this.license == License.APACHE) {
			expected.add("  <scm>");
			expected.add("    <connection>scm:git:git://github.com/spring-projects/spring-example.git</connection>");
			expected.add(
					"    <developerConnection>scm:git:ssh://git@github.com:spring-projects/spring-example.git</developerConnection>");
			expected.add("    <url>https://github.com/spring-projects/spring-example</url>");
			expected.add("  </scm>");
			expected.add("  <issueManagement>");
			expected.add("    <system>GitHub</system>");
			expected.add("    <url>https://github.com/spring-projects/spring-example/issues</url>");
			expected.add("  </issueManagement>");
		}
		expected.add("</project>");
		assertThat(pomContent).containsSequence(expected);
	}

}
