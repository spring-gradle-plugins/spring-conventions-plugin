/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.gradle.conventions.settings;

import java.io.File;
import java.io.Serializable;

import javax.inject.Inject;

import org.gradle.api.model.ObjectFactory;
import org.gradle.api.provider.Property;
import org.gradle.api.provider.Provider;

/**
 * Settings for Spring project conventions.
 *
 * @author Andy Wilkinson
 */
public abstract class SpringConventionsExtension {

	private final GitHub gitHub;

	@Inject
	public SpringConventionsExtension(Provider<File> root, ObjectFactory objects) {
		this.gitHub = objects.newInstance(GitHub.class);
		this.gitHub.getOrganization().convention("spring-projects");
		this.gitHub.getOssRepository().convention(getProjectIdentifier());
		getAvailability().convention(root.map(Availability::detect));
	}

	/**
	 * The project's identifier, for example {@code spring-framework} or
	 * {@code spring-boot}.
	 * @return the project's identifier
	 */
	public abstract Property<String> getProjectIdentifier();

	/**
	 * The availability of the project. Auto-detected from the {@code LICENSE} file at the
	 * root.
	 * @return the project's availability
	 */
	public abstract Property<Availability> getAvailability();

	/**
	 * The project's GitHub-related settings.
	 * @return settings related to GitHub
	 */
	public GitHub getGitHub() {
		return this.gitHub;
	}

	/**
	 * Settings related to GitHub.
	 */
	public abstract static class GitHub implements Serializable {

		/**
		 * The GitHub organization that hosts the project. {@code spring-projects} by
		 * convention.
		 * @return the project's GitHub organization
		 */
		public abstract Property<String> getOrganization();

		/**
		 * The name of the project's OSS repository. The
		 * {@link SpringConventionsExtension#getProjectIdentifier() project's identifier}
		 * by convention.
		 * @return name of the project's OSS repository
		 */
		public abstract Property<String> getOssRepository();

	}

}
