plugins {
    id("muse.kmp.library")
}

kotlin {
    export {
        swift {
            moduleName = "SharedLogic"
            rootPackage = "com.ibrahimutkusarican.muse"
            xcodeIntegration {
                // One Swift module per Kotlin module. The package is left out of the Swift names.
                configure(project(":core:ai")) { rootPackage = "com.ibrahimutkusarican.muse.core.ai" }
                configure(project(":core:design")) { rootPackage = "com.ibrahimutkusarican.muse.core.design" }
                configure(project(":core:domain")) { rootPackage = "com.ibrahimutkusarican.muse.core.domain" }
                configure(project(":presentation")) { rootPackage = "com.ibrahimutkusarican.muse.presentation" }
            }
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
        iosTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
