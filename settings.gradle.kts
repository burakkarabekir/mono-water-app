rootProject.name = "mono-water-app"

pluginManagement {
    val bksdPath: String by settings
    includeBuild("$bksdPath/build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

val bksdPath: String by settings
val appId: String by settings
val appVersion: String = providers.gradleProperty("version").get()

fun versionCodeOf(version: String): Int {
    val (major, minor, patch) = version.substringBefore('-').split('.').map(String::toInt)
    return major * 10_000 + minor * 100 + patch
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
    versionCatalogs {
        create("libs") {
            from(files("$bksdPath/gradle/libs.versions.toml"))
            version("projectApplicationId", appId)
            version("projectVersionName", appVersion)
            version("projectVersionCode", versionCodeOf(appVersion).toString())
        }
    }
}

includeBuild(bksdPath) {
    dependencySubstitution {
        substitute(module("com.bksd:bksd-design-tokens")).using(project(":design-tokens"))
        substitute(module("com.bksd:bksd-components")).using(project(":components"))
        substitute(module("com.bksd:bksd-foundation")).using(project(":foundation"))
        substitute(module("com.bksd:bksd-foundation-testing")).using(project(":foundation:testing"))
        substitute(module("com.bksd:bksd-haptics")).using(project(":haptics"))
        substitute(module("com.bksd:bksd-haptics-testing")).using(project(":haptics:testing"))
        substitute(module("com.bksd:bksd-notifications")).using(project(":notifications"))
        substitute(module("com.bksd:bksd-permissions")).using(project(":permissions"))
        substitute(module("com.bksd:bksd-state")).using(project(":state"))
        substitute(module("com.bksd:bksd-store-db")).using(project(":store:db"))
        substitute(module("com.bksd:bksd-store-prefs")).using(project(":store:prefs"))
    }
}

include(":composeApp")
include(":androidApp")
