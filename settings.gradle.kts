pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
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

rootProject.name = "MyApplication"

// App module
include(":app")

// Core modules
include(":core:common")
include(":core:designsystem")
include(":core:network")
include(":core:database")
include(":core:domain")
include(":core:data")
include(":core:ui")

// Feature modules
include(":feature:home")
include(":feature:auth")
