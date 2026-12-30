pluginManagement { repositories { gradlePluginPortal(); mavenCentral(); maven("https://maven.kikugie.dev/releases") } }
plugins { id("dev.kikugie.stonecutter") version "0.10.2" }
rootProject.name = "smartclean-neoforge-pair"
stonecutter { create(rootProject) {
    version("1.21.1-neoforge", "1.21.1")
    version("26.1.2-neoforge", "26.1.2")
    vcsVersion = "1.21.1-neoforge"
} }
