/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.gradle.conventions.legal;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.jar.JarFile;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;

import io.spring.gradle.conventions.junit.GradleTest;
import io.spring.gradle.conventions.settings.License;
import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.GradleRunner;
import org.gradle.testkit.runner.TaskOutcome;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.Parameter;
import org.junit.jupiter.params.ParameterizedClass;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link LegalConventionsPlugin}.
 *
 * @author Andy Wilkinson
 */
class LegalConventionsPluginIntegrationTests {

	@GradleTest
	void noticeAndLicenseAreAddedToJar(GradleRunner gradleRunner, @TempDir Path projectDir) throws IOException {
		List<String> settings = new ArrayList<>();
		settings.add("plugins {");
		settings.add("    id 'io.spring.conventions.settings'");
		settings.add("}");
		settings.add("rootProject.name = 'test'");
		Files.write(projectDir.resolve("settings.gradle"), settings, StandardOpenOption.CREATE_NEW);
		List<String> script = new ArrayList<>();
		script.add("plugins {");
		script.add("    id 'io.spring.conventions.legal'");
		script.add("    id 'java'");
		script.add("    id 'maven-publish'");
		script.add("}");
		Files.write(projectDir.resolve("build.gradle"), script, StandardOpenOption.CREATE_NEW);
		Files.write(projectDir.resolve("NOTICE"), Arrays.asList("notice"), StandardOpenOption.CREATE_NEW);
		Files.write(projectDir.resolve("LICENSE"), Arrays.asList("license"), StandardOpenOption.CREATE_NEW);
		BuildResult result = gradleRunner.withProjectDir(projectDir.toFile()).withArguments("jar").build();
		assertThat(result.task(":prepareLegalResources").getOutcome()).isEqualTo(TaskOutcome.SUCCESS);
		assertThat(result.task(":jar").getOutcome()).isEqualTo(TaskOutcome.SUCCESS);
		assertThatJarContainsLicenseAndNoticeContent(projectDir);
	}

	@GradleTest
	void noticeAndLicenseAreAddedToSourcesJar(GradleRunner gradleRunner, @TempDir Path projectDir) throws IOException {
		List<String> settings = new ArrayList<>();
		settings.add("plugins {");
		settings.add("    id 'io.spring.conventions.settings'");
		settings.add("}");
		settings.add("rootProject.name = 'test'");
		Files.write(projectDir.resolve("settings.gradle"), settings, StandardOpenOption.CREATE_NEW);
		List<String> script = new ArrayList<>();
		script.add("plugins {");
		script.add("    id 'io.spring.conventions.legal'");
		script.add("    id 'java'");
		script.add("    id 'maven-publish'");
		script.add("}");
		script.add("java {");
		script.add("    withSourcesJar()");
		script.add("    withJavadocJar()");
		script.add("}");
		Files.write(projectDir.resolve("build.gradle"), script, StandardOpenOption.CREATE_NEW);
		Files.write(projectDir.resolve("NOTICE"), Arrays.asList("notice"), StandardOpenOption.CREATE_NEW);
		Files.write(projectDir.resolve("LICENSE"), Arrays.asList("license"), StandardOpenOption.CREATE_NEW);
		BuildResult result = gradleRunner.withProjectDir(projectDir.toFile()).withArguments("sourcesJar").build();
		assertThat(result.task(":prepareLegalResources").getOutcome()).isEqualTo(TaskOutcome.SUCCESS);
		assertThat(result.task(":sourcesJar").getOutcome()).isEqualTo(TaskOutcome.SUCCESS);
		assertThatJarContainsLicenseAndNoticeContent(projectDir);
	}

	@GradleTest
	void noticeAndLicenseAreAddedToJavadocJar(GradleRunner gradleRunner, @TempDir Path projectDir) throws IOException {
		List<String> settings = new ArrayList<>();
		settings.add("plugins {");
		settings.add("    id 'io.spring.conventions.settings'");
		settings.add("}");
		settings.add("rootProject.name = 'test'");
		Files.write(projectDir.resolve("settings.gradle"), settings, StandardOpenOption.CREATE_NEW);
		List<String> script = new ArrayList<>();
		script.add("plugins {");
		script.add("    id 'io.spring.conventions.legal'");
		script.add("    id 'java'");
		script.add("    id 'maven-publish'");
		script.add("}");
		script.add("java {");
		script.add("    withSourcesJar()");
		script.add("    withJavadocJar()");
		script.add("}");
		Files.write(projectDir.resolve("build.gradle"), script, StandardOpenOption.CREATE_NEW);
		Files.write(projectDir.resolve("NOTICE"), Arrays.asList("notice"), StandardOpenOption.CREATE_NEW);
		Files.write(projectDir.resolve("LICENSE"), Arrays.asList("license"), StandardOpenOption.CREATE_NEW);
		BuildResult result = gradleRunner.withProjectDir(projectDir.toFile()).withArguments("javadocJar").build();
		assertThat(result.task(":prepareLegalResources").getOutcome()).isEqualTo(TaskOutcome.SUCCESS);
		assertThat(result.task(":javadocJar").getOutcome()).isEqualTo(TaskOutcome.SUCCESS);
		assertThatJarContainsLicenseAndNoticeContent(projectDir);
	}

	private void assertThatJarContainsLicenseAndNoticeContent(Path projectDir) throws IOException {
		try (Stream<Path> files = Files.list(projectDir.resolve("build").resolve("libs"))) {
			List<Path> contents = files.collect(Collectors.toList());
			assertThat(contents).hasSize(1);
			Path jar = contents.get(0);
			try (JarFile jarFile = new JarFile(jar.toFile())) {
				ZipEntry notice = jarFile.getEntry("META-INF/NOTICE");
				assertThat(notice).isNotNull();
				assertThat(jarFile.getInputStream(notice)).hasContent("notice");
				ZipEntry license = jarFile.getEntry("META-INF/LICENSE");
				assertThat(license).isNotNull();
				assertThat(jarFile.getInputStream(license)).hasContent("license");
			}
		}
	}

	@Nested
	@ParameterizedClass
	@EnumSource(License.class)
	class PomLicense {

		@Parameter
		private License license;

		@GradleTest
		void publishedPomContainsLicenseInformation(GradleRunner gradleRunner, @TempDir Path projectDir)
				throws IOException {
			List<String> settings = new ArrayList<>();
			settings.add("plugins {");
			settings.add("    id 'io.spring.conventions.settings'");
			settings.add("}");
			settings.add("rootProject.name = 'test'");
			Files.write(projectDir.resolve("settings.gradle"), settings, StandardOpenOption.CREATE_NEW);
			List<String> build = new ArrayList<>();
			build.add("plugins {");
			build.add("    id 'io.spring.conventions.legal'");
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
			build.add("            group = 'com.example'");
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
			List<String> pomContent = Files
				.readAllLines(projectDir.resolve("build/test-repository/com/example/test/1.0.0/test-1.0.0.pom"));
			List<String> expected = new ArrayList<>();
			expected.add("  <licenses>");
			expected.add("    <license>");
			expected.add("      <name>" + this.license.getName() + "</name>");
			expected.add("      <url>" + this.license.getUrl() + "</url>");
			expected.add("    </license>");
			expected.add("  </licenses>");
			assertThat(pomContent).containsSequence(expected);
		}

		@GradleTest
		void publishedBomContainsLicenseInformation(GradleRunner gradleRunner, @TempDir Path projectDir)
				throws IOException {
			List<String> settings = new ArrayList<>();
			settings.add("plugins {");
			settings.add("    id 'io.spring.conventions.settings'");
			settings.add("}");
			settings.add("rootProject.name = 'test'");
			Files.write(projectDir.resolve("settings.gradle"), settings, StandardOpenOption.CREATE_NEW);
			List<String> build = new ArrayList<>();
			build.add("plugins {");
			build.add("    id 'io.spring.conventions.legal'");
			build.add("    id 'java-platform'");
			build.add("    id 'maven-publish'");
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
			build.add("            group = 'com.example'");
			build.add("            version = '1.0.0'");
			build.add("            from components.javaPlatform");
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
			List<String> pomContent = Files
				.readAllLines(projectDir.resolve("build/test-repository/com/example/test/1.0.0/test-1.0.0.pom"));
			List<String> expected = new ArrayList<>();
			expected.add("  <licenses>");
			expected.add("    <license>");
			expected.add("      <name>" + this.license.getName() + "</name>");
			expected.add("      <url>" + this.license.getUrl() + "</url>");
			expected.add("    </license>");
			expected.add("  </licenses>");
			assertThat(pomContent).containsSequence(expected);
		}

	}

}
