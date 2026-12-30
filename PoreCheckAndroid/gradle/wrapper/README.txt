The standard gradle-wrapper.properties file is included.

To keep the downloadable project free of an embedded executable JAR, gradlew and
gradlew.bat fetch the official Gradle 8.13 wrapper JAR on first use and verify it
against Gradle's published SHA-256 checksum before execution. The first Gradle
sync already requires internet access to retrieve Android dependencies.
