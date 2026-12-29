import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    id("muse.kmp.library")
}

kotlin {
    targets.withType<KotlinNativeTarget>().configureEach {
        binaries.framework {
            baseName = "SharedLogic"
            isStatic = true
            // The modules whose types Swift uses. The rest stays out of the framework's API.
            export(dependencies.project(":core:ai"))
            export(dependencies.project(":core:design"))
            export(dependencies.project(":core:domain"))
            export(dependencies.project(":presentation"))
        }
    }
    sourceSets {
        commonMain.dependencies {
            // Exported to Swift, so they have to be api.
            api(project(":core:ai"))
            api(project(":core:design"))
            api(project(":core:domain"))
            api(project(":presentation"))
            // implementation: androidApp must not see these.
            implementation(project(":core:data"))
            implementation(project(":core:database"))
            implementation(project(":core:network"))
            // api: sharedModules() returns Koin modules.
            api(libs.koin.core)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.koin.test)
        }
    }
}
