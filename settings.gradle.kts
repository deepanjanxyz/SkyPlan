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
