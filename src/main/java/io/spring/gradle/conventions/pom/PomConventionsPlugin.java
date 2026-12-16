/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.gradle.conventions.pom;

import io.spring.gradle.conventions.settings.Availability;
import io.spring.gradle.conventions.settings.SpringConventionsExtension;
import org.gradle.api.Action;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.publish.PublishingExtension;
import org.gradle.api.publish.maven.MavenPom;
import org.gradle.api.publish.maven.MavenPomDeveloperSpec;
import org.gradle.api.publish.maven.MavenPomIssueManagement;
import org.gradle.api.publish.maven.MavenPomOrganization;
import org.gradle.api.publish.maven.MavenPomScm;
import org.gradle.api.publish.maven.MavenPublication;
import org.gradle.api.publish.maven.plugins.MavenPublishPlugin;

/**
 * {@link Plugin} that applies pom conventions.
 *
 * @author Andy Wilkinson
 */
public class PomConventionsPlugin implements Plugin<Project> {

	@Override
	public void apply(Project target) {
		target.getPlugins().withType(MavenPublishPlugin.class, (mavenPublishPlugin) -> configurePublishedPoms(target));
	}

	private void configurePublishedPoms(Project target) {
		PublishingExtension publishing = target.getExtensions().getByType(PublishingExtension.class);
		publishing.getPublications()
			.withType(MavenPublication.class)
			.configureEach((mavenPublication) -> mavenPublication.pom(new PomConfigurer(target)));
	}

	private static final class PomConfigurer implements Action<MavenPom> {

		private final Project project;

		private final SpringConventionsExtension spring;

		private PomConfigurer(Project project) {
			this.project = project;
			this.spring = project.getExtensions().getByType(SpringConventionsExtension.class);
		}

		@Override
		public void execute(MavenPom pom) {
			Availability availability = this.spring.getAvailability().get();
			pom.getUrl().set(this.spring.getProjectIdentifier().map(availability::urlOf));
			pom.getName().set(this.project.provider(this.project::getName));
			pom.getDescription().set(this.project.provider(this.project::getDescription));
			pom.organization(this::configureOrganization);
			pom.developers(this::configureDevelopers);
			if (availability == Availability.OSS) {
				pom.issueManagement(this::configureIssueManagement);
				pom.scm(this::configureScm);
			}
		}

		private void configureOrganization(MavenPomOrganization organization) {
			organization.getName().set("Broadcom Inc.");
			organization.getUrl().set("https://spring.io");
		}

		private void configureDevelopers(MavenPomDeveloperSpec developers) {
			developers.developer((developer) -> {
				developer.getName().set("Spring");
				developer.getEmail().set("ask@spring.io");
				developer.getOrganization().set("Broadcom Inc.");
				developer.getOrganizationUrl().set("https://spring.io");
			});
		}

		private void configureIssueManagement(MavenPomIssueManagement issueManagement) {
			issueManagement.getSystem().set("GitHub");
			issueManagement.getUrl()
				.set(String.format("https://github.com/%s/%s/issues", this.spring.getGitHub().getOrganization().get(),
						this.spring.getGitHub().getOssRepository().get()));
		}

		private void configureScm(MavenPomScm scm) {
			String repository = this.spring.getGitHub().getOrganization().get() + "/"
					+ this.spring.getGitHub().getOssRepository().get();
			scm.getConnection().set(String.format("scm:git:git://github.com/%s.git", repository));
			scm.getDeveloperConnection().set(String.format("scm:git:ssh://git@github.com:%s.git", repository));
			scm.getUrl().set(String.format("https://github.com/%s", repository));
		}

	}

}
