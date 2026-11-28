pluginManagement {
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

rootProject.name = "porto"

include(
    ":core:model",
    ":core:io-api",
    ":core:data",
    ":core:designsystem",
    ":engine:api",
    ":engine:code",
    ":engine:pdf",
    ":engine:richtext",
    ":app",
)
