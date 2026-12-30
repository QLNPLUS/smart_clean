pluginManagement { repositories { gradlePluginPortal(); mavenCentral(); maven("https://maven.kikugie.dev/releases") } }
plugins { id("dev.kikugie.stonecutter") version "0.10.2" }
rootProject.name = "smartclean-forge-pair"
stonecutter { create(rootProject) {
    version("1.19.2-forge", "1.19.2")
    version("1.20.1-forge", "1.20.1")
    vcsVersion = "1.19.2-forge"
} }
