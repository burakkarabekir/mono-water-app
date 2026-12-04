plugins {
    alias(libs.plugins.convention.cmp.application)
    alias(libs.plugins.convention.room)
    alias(libs.plugins.convention.ktlint)
    alias(libs.plugins.convention.detekt)
    alias(libs.plugins.convention.screenshot)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("com.bksd:bksd-design-tokens")
            implementation("com.bksd:bksd-components")
            implementation("com.bksd:bksd-foundation")
            implementation("com.bksd:bksd-haptics")
            implementation("com.bksd:bksd-notifications")
            implementation("com.bksd:bksd-permissions")
            implementation("com.bksd:bksd-state")
            implementation("com.bksd:bksd-store-db")
            implementation("com.bksd:bksd-store-prefs")
            implementation(libs.kotlinx.datetime)
            implementation(libs.jetbrains.lifecycle.runtime.compose)
        }
        androidMain.dependencies {
            implementation(libs.androidx.window)
        }
        commonTest.dependencies {
            implementation(libs.compose.uiTest)
            implementation("com.bksd:bksd-foundation-testing")
            implementation("com.bksd:bksd-haptics-testing")
            implementation(libs.androidx.appstate.transform.testing)
        }
    }
}

compose.resources {
    packageOfResClass = "com.bksd.mono.water.resources"
}
