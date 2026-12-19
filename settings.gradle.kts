pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "AetherLauncher"
include(
    ":app",
    ":core",
    ":data",
    ":feature-home",
    ":feature-drawer",
    ":feature-settings",
    ":plugins"
)