plugins {
    id("muse.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:ai"))
            implementation(project(":core:domain"))
            implementation(libs.koin.core)
            // api: androidApp uses the ViewModels directly.
            api(libs.androidx.lifecycle.viewmodel)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
        }
    }
}
