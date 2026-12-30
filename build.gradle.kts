plugins {
    // Loaded once here, so that every module shares one plugin classloader.
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kotlinSerialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false

    alias(libs.plugins.detekt)
}

// Lint runs once, here, over the sources of every module.
val lintedSources = fileTree(rootDir) {
    include("**/*.kt", "**/*.kts")
    exclude("**/build/**", "**/.gradle/**")
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom("config/detekt.yml")
    parallel = true
}

tasks.named<dev.detekt.gradle.Detekt>("detekt") {
    setSource(lintedSources)
}

val ktlint = configurations.create("ktlint")

dependencies {
    ktlint(libs.ktlint.cli) {
        attributes { attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.EXTERNAL)) }
    }
}

fun JavaExec.useKtlint(vararg options: String) {
    group = "verification"
    classpath = ktlint
    mainClass = "com.pinterest.ktlint.Main"
    // ktlint 1.8 opens JDK internals.
    jvmArgs("--add-opens=java.base/java.lang=ALL-UNNAMED")
    args(*options, "**/*.kt", "**/*.kts", "!**/build/**", "!**/.gradle/**")
}

tasks.register<JavaExec>("ktlintCheck") {
    description = "Checks the format of all Kotlin files."
    useKtlint()
    inputs.files(lintedSources, ".editorconfig")
}

tasks.register<JavaExec>("ktlintFormat") {
    description = "Fixes the format of all Kotlin files."
    useKtlint("--format")
}
