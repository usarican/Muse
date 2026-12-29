plugins {
    id("muse.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:database"))
            implementation(project(":core:domain"))
            implementation(project(":core:network"))
            implementation(libs.androidx.datastore.preferencesCore)
            implementation(libs.koin.core)
        }
        commonTest.dependencies {
            implementation(libs.androidx.room.runtime)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
        }
    }
}

// Host tests run on a computer, but the Android artifact only has SQLite for Android devices.
configurations.named("androidHostTestRuntimeClasspath") {
    resolutionStrategy.dependencySubstitution {
        substitute(module("androidx.sqlite:sqlite-bundled"))
            .using(module(libs.androidx.sqlite.bundledJvm.get().toString()))
    }
}
