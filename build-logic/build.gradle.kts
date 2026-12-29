plugins {
    `kotlin-dsl`
}

dependencies {
    // compileOnly: the root build puts the real plugins on the classpath, once for all modules.
    compileOnly(libs.gradlePlugin.android)
    compileOnly(libs.gradlePlugin.kotlin)
}

gradlePlugin {
    plugins {
        register("kmpLibrary") {
            id = "muse.kmp.library"
            implementationClass = "KmpLibraryPlugin"
        }
        register("androidApplication") {
            id = "muse.android.application"
            implementationClass = "AndroidApplicationPlugin"
        }
    }
}
