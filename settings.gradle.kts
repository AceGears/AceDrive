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

rootProject.name = "AceDrive"

include(":app")
include(":core:domain")
include(":core:data")
include(":core:designsystem")
include(":feature:dashboard")
include(":feature:applibrary")
include(":feature:settings")
