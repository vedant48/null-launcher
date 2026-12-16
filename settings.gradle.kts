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

rootProject.name = "null"

include(":app")
include(":ui-shell")
include(":updater")
include(":agent-core")
include(":core:model")
include(":core:designsystem")
include(":core:data")
