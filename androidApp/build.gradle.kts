plugins {
    id("muse.android.application")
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
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

dependencies {
    implementation(project(":core:ai"))
    implementation(project(":core:domain"))
    implementation(project(":presentation"))
    implementation(project(":sharedLogic"))

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)

    implementation(libs.androidx.activity.compose)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.koin.android)
}

// The app never builds with token files that are behind design-tokens/muse.tokens.json.
tasks.named("preBuild") {
    dependsOn(":checkDesignTokens")
}
