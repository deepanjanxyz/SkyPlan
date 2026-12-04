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

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
  }
}

rootProject.name = "BangaDin"

include(
  ":app",
  ":core:calendar",
  ":core:designsystem",
  ":core:localization",
  ":core:location",
  ":core:reminders",
  ":core:weather",
  ":features:today",
  ":features:calendar",
  ":features:reminders",
  ":features:weather",
  ":features:widgets",
)
