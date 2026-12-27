pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "inmuslim-android"
include(":app")
include(":core")
include(":data")
include(":res")
include(":analytics")
include(":feature:fasting")
include(":feature:onboarding")
include(":feature:tasbih")
include(":uicomponents")
