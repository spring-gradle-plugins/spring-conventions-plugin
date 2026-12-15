/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.gradle.conventions.legal;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.jar.JarFile;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;

import io.spring.gradle.conventions.junit.GradleTest;
import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.GradleRunner;
import org.gradle.testkit.runner.TaskOutcome;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link LegalConventionsPlugin}.
 *
 * @author Andy Wilkinson
 */
class LegalConventionsPluginIntegrationTests {

	@GradleTest
	void noticeAndLicenseAreAddedToJar(GradleRunner gradleRunner, @TempDir Path projectDir) throws IOException {
		Files.createFile(projectDir.resolve("settings.gradle"));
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
		Files.createFile(projectDir.resolve("settings.gradle"));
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
		Files.createFile(projectDir.resolve("settings.gradle"));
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

}
