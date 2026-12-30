pluginManagement { repositories { gradlePluginPortal(); mavenCentral(); maven("https://maven.kikugie.dev/releases") } }
plugins { id("dev.kikugie.stonecutter") version "0.10.2" }
rootProject.name = "smartclean-neoforge-later"
stonecutter { create(rootProject) {
    version("26.2-neoforge", "26.2")
    version("26.3-neoforge", "26.3")
    version("26.4-neoforge", "26.4.1")
    vcsVersion = "26.2-neoforge"
} }