plugins {
    `kotlin-dsl`
}

dependencies {
    // compileOnly: the root build puts the real plugins on the classpath, once for all modules.
    compileOnly(libs.gradlePlugin.android)
    compileOnly(libs.gradlePlugin.kotlin)
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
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
        register("designTokens") {
            id = "muse.design.tokens"
            implementationClass = "designtokens.DesignTokensPlugin"
        }
    }
}
