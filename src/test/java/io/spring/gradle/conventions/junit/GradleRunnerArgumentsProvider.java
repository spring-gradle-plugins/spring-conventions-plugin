/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.gradle.conventions.junit;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.gradle.testkit.runner.GradleRunner;
import org.gradle.util.GradleVersion;
import org.junit.jupiter.api.condition.JRE;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsProvider;
import org.junit.jupiter.params.support.ParameterDeclarations;

/**
 * An {@link ArgumentsProvider} that provides {@link GradleRunner} instances
 * pre-configured to use various versions of Gradle.
 *
 * @author Andy Wilkinson
 */
class GradleRunnerArgumentsProvider implements ArgumentsProvider {

	@Override
	public Stream<? extends Arguments> provideArguments(ParameterDeclarations parameters, ExtensionContext context)
			throws Exception {
		List<Arguments> arguments = new ArrayList<>();
		arguments.add(Arguments.argumentSet("Gradle 7.6.6", gradleRunner("7.6.6")));
		arguments.add(Arguments.argumentSet(GradleVersion.current().toString(), gradleRunner()));
		if (JRE.currentVersionNumber() >= 17) {
			arguments.add(Arguments.argumentSet("Gradle 9.9.4", gradleRunner("9.9.4")));
		}
		return arguments.stream();
	}

	private GradleRunner gradleRunner() {
		return this.gradleRunner(null);
	}

	private GradleRunner gradleRunner(String version) {
		GradleRunner runner = GradleRunner.create().withPluginClasspath();
		if (version != null) {
			runner = runner.withGradleVersion(version);
		}
		return runner;
	}

}
