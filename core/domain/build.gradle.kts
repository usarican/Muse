plugins {
    id("muse.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // api: these types appear in the repository interfaces.
            api(libs.kotlinx.coroutines.core)
            api(libs.kotlinx.datetime)
            api(libs.androidx.paging.common)
        }
    }
}
