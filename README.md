# Spring Conventions Plugins

Gradle plugins for applying conventions to a project maintained by the Spring team. Gradle 7.x, 8.x, and 9.x are supported.



## Using the Conventions

To use the conventions, apply its settings plugin in your `settings.gradle` file:

```groovy
plugins {
	id "io.spring.conventions.settings" version "<<version>>"
}
```

The settings plugin registers a settings extension named `spring`.
The extension is used to provide build-wide configuration to the conventions.

To opt into individual conventions, apply the relevant plugin at the project level.

### Legal Conventions

The `io.spring.conventions.legal` plugin provides legal conventions.
It:

- Configures published jars (classes, sources, and javadoc) to contain the `LICENSE` and `NOTICE` files from the root directory in `META-INF`.
- Configures the `<license>` of each published pom based on the `LICENSE` in the root directory.

#### OSS Pom Content

The poms of artifacts available as OSS contain the following `<licenses>` element:

```xml
  <licenses>
    <license>
      <name>Apache License, Version 2.0</name>
      <url>https://www.apache.org/licenses/LICENSE-2.0</url>
    </license>
  </licenses>
```

#### Commercial Pom Content

The poms of commercially available artifacts contain the following `<licenses>` element:

```xml
  <licenses>
    <license>
      <name>Broadcom Foundation Agreement</name>
      <url>https://www.broadcom.com/company/legal/licensing</url>
    </license>
  </licenses>
```

### Pom Conventions

The `io.spring.conventions.pom` plugin provides broader pom conventions.
It configures the `<url>`, `<name>`, `<description>`, `<organization>`, and `<developers>` elements.
For projects that are available as OSS (determined by examining the `LICENSE` in the root directory), it also configures `<issueManagement>`, and `<scm>`.

#### OSS Pom content

When combined with the legal conventions, the poms of artifacts available as OSS have the following content:

```xml
<project xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd" xmlns="http://maven.apache.org/POM/4.0.0"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
  <modelVersion>4.0.0</modelVersion>
  <groupId>org.springframework.example</groupId>
  <artifactId>spring-example</artifactId>
  <version>1.0.0</version>
  <name>spring-example</name>
  <url>https://spring.io/projects/spring-example</url>
  <organization>
    <name>Broadcom Inc.</name>
    <url>https://spring.io</url>
  </organization>
  <licenses>
    <license>
      <name>Apache License, Version 2.0</name>
      <url>https://www.apache.org/licenses/LICENSE-2.0</url>
    </license>
  </licenses>
  <developers>
    <developer>
      <name>Spring</name>
      <email>ask@spring.io</email>
      <organization>Broadcom Inc.</organization>
      <organizationUrl>https://spring.io</organizationUrl>
    </developer>
  </developers>
  <scm>
    <connection>scm:git:git://github.com/spring-projects/spring-example.git</connection>
    <developerConnection>scm:git:ssh://git@github.com:spring-projects/spring-example.git</developerConnection>
    <url>https://github.com/spring-projects/spring-example</url>
  </scm>
  <issueManagement>
    <system>GitHub</system>
    <url>https://github.com/spring-projects/spring-example/issues</url>
  </issueManagement>
</project>
```

#### Commercial Pom content

When combined with the legal conventions, the poms of commercially available artifacts have the following content:

```xml
<project xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd" xmlns="http://maven.apache.org/POM/4.0.0"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
  <modelVersion>4.0.0</modelVersion>
  <groupId>org.springframework.example</groupId>
  <artifactId>spring-example</artifactId>
  <version>1.0.0</version>
  <name>spring-example</name>
  <url>https://enterprise.spring.io/projects/spring-example</url>
  <organization>
    <name>Broadcom Inc.</name>
    <url>https://spring.io</url>
  </organization>
  <licenses>
    <license>
      <name>Broadcom Foundation Agreement</name>
      <url>https://www.broadcom.com/company/legal/licensing</url>
    </license>
  </licenses>
  <developers>
    <developer>
      <name>Spring</name>
      <email>ask@spring.io</email>
      <organization>Broadcom Inc.</organization>
      <organizationUrl>https://spring.io</organizationUrl>
    </developer>
  </developers>
</project>
```

The diff from the OSS content is as follows:

```diff
8c8
<   <url>https://spring.io/projects/spring-example</url>
---
>   <url>https://enterprise.spring.io/projects/spring-example</url>
15,16c15,16
<       <name>Apache License, Version 2.0</name>
<       <url>https://www.apache.org/licenses/LICENSE-2.0</url>
---
>       <name>Broadcom Foundation Agreement</name>
>       <url>https://www.broadcom.com/company/legal/licensing</url>
27,35d26
<   <scm>
<     <connection>scm:git:git://github.com/spring-projects/spring-example.git</connection>
<     <developerConnection>scm:git:ssh://git@github.com:spring-projects/spring-example.git</developerConnection>
<     <url>https://github.com/spring-projects/spring-example</url>
<   </scm>
<   <issueManagement>
<     <system>GitHub</system>
<     <url>https://github.com/spring-projects/spring-example/issues</url>
<   </issueManagement>
```

The project's URL has been updated to reference https://enterprise.spring.io.
The license has been updated.
The source code management and issue management sections have been removed.

## Configuring the Conventions

The conventions are configured using the `spring` settings extension.
A Spring project hosted in `spring-projects` will typically only need to configure one value:

```groovy
spring {
	projectIdentifier = "spring-example"
}
```

The identifier is used to form the project's website and GitHub URLs.

Projects hosted in a GitHub org other than `spring-projects` should provide additional configuration:

```groovy
spring {
	projectIdentifier = "spring-cloud-example"
	gitHub {
		organization = "spring-cloud"
	}
}
```

If the name of the project's OSS repository does not match its identifier, it should also be configured:

```groovy
spring {
	projectIdentifier = "spring-example"
	gitHub {
		ossRepository = "spring-different-name"
	}
}
```
