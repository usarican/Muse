plugins {
    id("muse.android.application")
    alias(libs.plugins.kotlinSerialization)
}

android {
    namespace = "com.ibrahimutkusarican.muse"

    defaultConfig {
        applicationId = "com.ibrahimutkusarican.muse"
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    testOptions {
        // Robolectric draws the real screens on the JVM, with the strings and icons of the app.
        unitTests.isIncludeAndroidResources = true
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
}

dependencies {
    implementation(project(":core:ai"))
    implementation(project(":core:design"))
    implementation(project(":core:domain"))
    implementation(project(":presentation"))
    implementation(project(":sharedLogic"))

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.androidx.lifecycle.viewmodelCompose)
    implementation(libs.androidx.lifecycle.viewmodelNavigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.paging.compose)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.koin.android)
    implementation(libs.material.color.utilities)
    implementation(libs.mlkit.genai.prompt)

    testImplementation(project(":core:network"))
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.uiTest.junit4)
    testImplementation(libs.kotlin.testJunit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    debugImplementation(libs.compose.uiTest.manifest)
}

// The tests run on a computer, but the Android artifact only has SQLite for Android devices.
configurations.matching { it.name.endsWith("UnitTestRuntimeClasspath") }.configureEach {
    resolutionStrategy.dependencySubstitution {
        substitute(module("androidx.sqlite:sqlite-bundled"))
            .using(module(libs.androidx.sqlite.bundledJvm.get().toString()))
    }
}
