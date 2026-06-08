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

rootProject.name = "WiFiAnalyzer"

include(":app")
include(":core")
include(":core-database")
include(":feature-dashboard")
include(":feature-scanner")
include(":feature-channel-graph")
include(":feature-settings")
