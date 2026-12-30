pluginManagement { repositories { gradlePluginPortal(); mavenCentral(); maven("https://maven.kikugie.dev/releases") } }
plugins { id("dev.kikugie.stonecutter") version "0.10.2" }
rootProject.name = "smartclean-fabric-pair"
stonecutter { create(rootProject) {
    version("1.20.1-fabric", "1.20.1")
    version("1.21.1-fabric", "1.21.1")
    vcsVersion = "1.20.1-fabric"
} }
