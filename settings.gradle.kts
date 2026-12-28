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

rootProject.name = "masud-ui"
include(
    ":masud-ui",
    ":masud-nothing",
    ":masud-ios",
    ":masud-icons",
    ":masud-m3",
    ":masud-material3",
    ":masud-nav-typed",
    ":masud-markdown",
    ":example",
)
