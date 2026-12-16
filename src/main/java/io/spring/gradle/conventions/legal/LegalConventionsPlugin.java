/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.gradle.conventions.legal;

import io.spring.gradle.conventions.settings.Availability;
import io.spring.gradle.conventions.settings.License;
import io.spring.gradle.conventions.settings.SpringConventionsExtension;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.plugins.JavaBasePlugin;
import org.gradle.api.plugins.JavaPlatformPlugin;
import org.gradle.api.plugins.PluginContainer;
import org.gradle.api.provider.Provider;
import org.gradle.api.publish.PublishingExtension;
import org.gradle.api.publish.maven.MavenPublication;
import org.gradle.api.publish.maven.plugins.MavenPublishPlugin;
import org.gradle.api.tasks.TaskProvider;
import org.gradle.api.tasks.bundling.Jar;

/**
 * {@link Plugin} that applies legal conventions.
 *
 * @author Andy Wilkinson
 */
public class LegalConventionsPlugin implements Plugin<Project> {

	@Override
	public void apply(Project target) {
		PluginContainer plugins = target.getPlugins();
		SpringConventionsExtension spring = target.getExtensions().getByType(SpringConventionsExtension.class);
		Provider<License> license = spring.getAvailability().map(Availability::getLicense);
		TaskProvider<PrepareLegalResources> prepareLegalResources = registerPrepareLegalResources(target);
		plugins.withType(MavenPublishPlugin.class, (mavenPublishPlugin) -> {
			plugins.withType(JavaBasePlugin.class, (javaBasePlugin) -> {
				includeLegalResourcesInJarFiles(target, prepareLegalResources);
				configureLicenseInPublishedPoms(target, license);
			});
			plugins.withType(JavaPlatformPlugin.class,
					(javaPlatformPlugin) -> configureLicenseInPublishedPoms(target, license));
		});
	}

	private TaskProvider<PrepareLegalResources> registerPrepareLegalResources(Project target) {
		TaskProvider<PrepareLegalResources> prepareLegalResources = target.getTasks()
			.register("prepareLegalResources", PrepareLegalResources.class);
		return prepareLegalResources;
	}

	private void includeLegalResourcesInJarFiles(Project target,
			TaskProvider<PrepareLegalResources> prepareLegalResources) {
		target.getTasks()
			.withType(Jar.class)
			.configureEach((jar) -> jar.metaInf((spec) -> spec.from(prepareLegalResources)));
	}

	private void configureLicenseInPublishedPoms(Project target, Provider<License> license) {
		PublishingExtension publishing = target.getExtensions().getByType(PublishingExtension.class);
		publishing.getPublications().withType(MavenPublication.class).configureEach((mavenPublication) -> {
			mavenPublication.pom((pom) -> {
				pom.licenses((licenses) -> {
					licenses.license((pomLicense) -> {
						pomLicense.getName().set(license.map(License::getName));
						pomLicense.getUrl().set(license.map(License::getUrl));
					});
				});
			});
		});
	}

}
