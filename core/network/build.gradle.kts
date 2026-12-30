plugins {
    id("muse.kmp.library")
    alias(libs.plugins.kotlinSerialization)
}

// The museum asks for a contact address with every request. The repo is public, so a personal one stays out of it:
// put muse.apiContact=... in ~/.gradle/gradle.properties.
val generateApiContact by tasks.registering(GenerateApiContact::class) {
    contact = providers.gradleProperty("muse.apiContact").orElse("https://github.com/usarican/Muse")
    outputDirectory = layout.buildDirectory.dir("generated/apiContact/kotlin")
}

kotlin {
    sourceSets {
        commonMain {
            kotlin.srcDir(generateApiContact)
        }
        commonMain.dependencies {
            implementation(project(":core:domain"))
            implementation(libs.kermit)
            implementation(libs.koin.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.contentNegotiation)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.serialization.kotlinxJson)
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
        }
    }
}

abstract class GenerateApiContact : DefaultTask() {
    @get:Input
    abstract val contact: Property<String>

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun generate() {
        val value = contact.get()
        // It becomes a Kotlin string and an HTTP header, so nothing that could break either one.
        require(value.matches(Regex("[A-Za-z0-9@:/._+-]+"))) { "muse.apiContact must be an email address or a URL" }
        outputDirectory.file("ApiContact.kt").get().asFile.writeText(
            """
            package com.ibrahimutkusarican.muse.core.network

            internal const val API_CONTACT = "$value"

            """.trimIndent(),
        )
    }
}
