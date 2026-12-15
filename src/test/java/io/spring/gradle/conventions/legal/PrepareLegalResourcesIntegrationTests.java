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

import io.spring.gradle.conventions.junit.GradleTest;
import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.GradleRunner;
import org.gradle.testkit.runner.TaskOutcome;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link PrepareLegalResources}.
 *
 * @author Andy Wilkinson
 */
public class PrepareLegalResourcesIntegrationTests {

	@GradleTest
	void whenLicenseFileDoesNotExistTaskFails(GradleRunner gradleRunner, @TempDir Path projectDir) throws IOException {
		Files.createFile(projectDir.resolve("settings.gradle"));
		List<String> script = new ArrayList<>();
		script.add("import " + PrepareLegalResources.class.getName());
		script.add("");
		script.add("plugins {");
		script.add("    id 'io.spring.conventions.legal' apply false");
		script.add("}");
		script.add("");
		script.add("tasks.register('prepareLegalResources', PrepareLegalResources)");
		Files.createFile(projectDir.resolve("NOTICE"));
		Files.write(projectDir.resolve("build.gradle"), script, StandardOpenOption.CREATE_NEW);
		BuildResult result = gradleRunner.withProjectDir(projectDir.toFile())
			.withPluginClasspath()
			.withArguments("prepareLegalResources")
			.buildAndFail();
		assertThat(result.task(":prepareLegalResources").getOutcome()).isEqualTo(TaskOutcome.FAILED);
	}

	@GradleTest
	void whenNoticeFileDoesNotExistTaskFails(GradleRunner gradleRunner, @TempDir Path projectDir) throws IOException {
		Files.createFile(projectDir.resolve("settings.gradle"));
		List<String> script = new ArrayList<>();
		script.add("import " + PrepareLegalResources.class.getName());
		script.add("");
		script.add("plugins {");
		script.add("    id 'io.spring.conventions.legal' apply false");
		script.add("}");
		script.add("");
		script.add("tasks.register('prepareLegalResources', PrepareLegalResources)");
		Files.createFile(projectDir.resolve("LICENSE"));
		Files.write(projectDir.resolve("build.gradle"), script, StandardOpenOption.CREATE_NEW);
		BuildResult result = gradleRunner.withProjectDir(projectDir.toFile())
			.withPluginClasspath()
			.withArguments("prepareLegalResources")
			.buildAndFail();
		assertThat(result.task(":prepareLegalResources").getOutcome()).isEqualTo(TaskOutcome.FAILED);
	}

	@GradleTest
	void whenLicenseAndNoticeExistThenTheyAreSyncedToDestinationDirectory(GradleRunner gradleRunner,
			@TempDir Path projectDir) throws IOException {
		Files.createFile(projectDir.resolve("settings.gradle"));
		List<String> script = new ArrayList<>();
		script.add("import " + PrepareLegalResources.class.getName());
		script.add("");
		script.add("plugins {");
		script.add("    id 'io.spring.conventions.legal' apply false");
		script.add("}");
		script.add("");
		script.add("tasks.register('prepareLegalResources', PrepareLegalResources)");
		Files.write(projectDir.resolve("LICENSE"), Arrays.asList("license"), StandardOpenOption.CREATE_NEW);
		Files.write(projectDir.resolve("NOTICE"), Arrays.asList("notice"), StandardOpenOption.CREATE_NEW);
		Files.write(projectDir.resolve("build.gradle"), script, StandardOpenOption.CREATE_NEW);
		BuildResult result = gradleRunner.withProjectDir(projectDir.toFile())
			.withPluginClasspath()
			.withArguments("prepareLegalResources")
			.build();
		assertThat(result.task(":prepareLegalResources").getOutcome()).isEqualTo(TaskOutcome.SUCCESS);
		assertThat(projectDir.resolve("build/spring-conventions/legal-resources/LICENSE")).hasContent("license");
		assertThat(projectDir.resolve("build/spring-conventions/legal-resources/NOTICE")).hasContent("notice");
	}

	@GradleTest
	void whenLegalResourcesAreUnchangedTaskIsUpToDate(GradleRunner gradleRunner, @TempDir Path projectDir)
			throws IOException {
		Files.createFile(projectDir.resolve("settings.gradle"));
		List<String> script = new ArrayList<>();
		script.add("import " + PrepareLegalResources.class.getName());
		script.add("");
		script.add("plugins {");
		script.add("    id 'io.spring.conventions.legal' apply false");
		script.add("}");
		script.add("");
		script.add("tasks.register('prepareLegalResources', PrepareLegalResources)");
		Files.write(projectDir.resolve("LICENSE"), Arrays.asList("license"), StandardOpenOption.CREATE_NEW);
		Files.write(projectDir.resolve("NOTICE"), Arrays.asList("notice"), StandardOpenOption.CREATE_NEW);
		Files.write(projectDir.resolve("build.gradle"), script, StandardOpenOption.CREATE_NEW);
		gradleRunner = gradleRunner.withProjectDir(projectDir.toFile())
			.withPluginClasspath()
			.withArguments("prepareLegalResources");
		BuildResult result = gradleRunner.build();
		assertThat(result.task(":prepareLegalResources").getOutcome()).isEqualTo(TaskOutcome.SUCCESS);
		result = gradleRunner.build();
		assertThat(result.task(":prepareLegalResources").getOutcome()).isEqualTo(TaskOutcome.UP_TO_DATE);
	}

	@GradleTest
	void whenNoticeIsChangedTaskSucceeds(GradleRunner gradleRunner, @TempDir Path projectDir) throws IOException {
		Files.createFile(projectDir.resolve("settings.gradle"));
		List<String> script = new ArrayList<>();
		script.add("import " + PrepareLegalResources.class.getName());
		script.add("");
		script.add("plugins {");
		script.add("    id 'io.spring.conventions.legal' apply false");
		script.add("}");
		script.add("");
		script.add("tasks.register('prepareLegalResources', PrepareLegalResources)");
		Files.write(projectDir.resolve("LICENSE"), Arrays.asList("license"), StandardOpenOption.CREATE_NEW);
		Files.write(projectDir.resolve("NOTICE"), Arrays.asList("notice"), StandardOpenOption.CREATE_NEW);
		Files.write(projectDir.resolve("build.gradle"), script, StandardOpenOption.CREATE_NEW);
		gradleRunner = gradleRunner.withProjectDir(projectDir.toFile()).withArguments("prepareLegalResources");
		BuildResult result = gradleRunner.build();
		assertThat(result.task(":prepareLegalResources").getOutcome()).isEqualTo(TaskOutcome.SUCCESS);
		Files.write(projectDir.resolve("NOTICE"), Arrays.asList("notice-2"), StandardOpenOption.CREATE);
		result = gradleRunner.build();
		assertThat(result.task(":prepareLegalResources").getOutcome()).isEqualTo(TaskOutcome.SUCCESS);
		assertThat(projectDir.resolve("build/spring-conventions/legal-resources/LICENSE")).hasContent("license");
		assertThat(projectDir.resolve("build/spring-conventions/legal-resources/NOTICE")).hasContent("notice-2");
	}

	@GradleTest
	void whenLicenseIsChangedTaskSucceeds(GradleRunner gradleRunner, @TempDir Path projectDir) throws IOException {
		Files.createFile(projectDir.resolve("settings.gradle"));
		List<String> script = new ArrayList<>();
		script.add("import " + PrepareLegalResources.class.getName());
		script.add("");
		script.add("plugins {");
		script.add("    id 'io.spring.conventions.legal' apply false");
		script.add("}");
		script.add("");
		script.add("tasks.register('prepareLegalResources', PrepareLegalResources)");
		Files.write(projectDir.resolve("LICENSE"), Arrays.asList("license"), StandardOpenOption.CREATE_NEW);
		Files.write(projectDir.resolve("NOTICE"), Arrays.asList("notice"), StandardOpenOption.CREATE_NEW);
		Files.write(projectDir.resolve("build.gradle"), script, StandardOpenOption.CREATE_NEW);
		gradleRunner = gradleRunner.withProjectDir(projectDir.toFile())
			.withPluginClasspath()
			.withArguments("prepareLegalResources");
		BuildResult result = gradleRunner.build();
		assertThat(result.task(":prepareLegalResources").getOutcome()).isEqualTo(TaskOutcome.SUCCESS);
		Files.write(projectDir.resolve("LICENSE"), Arrays.asList("license-2"), StandardOpenOption.CREATE);
		result = gradleRunner.build();
		assertThat(result.task(":prepareLegalResources").getOutcome()).isEqualTo(TaskOutcome.SUCCESS);
		assertThat(projectDir.resolve("build/spring-conventions/legal-resources/LICENSE")).hasContent("license-2");
		assertThat(projectDir.resolve("build/spring-conventions/legal-resources/NOTICE")).hasContent("notice");
	}

}
