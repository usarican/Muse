import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** A shared module: Android and iOS targets, host tests, kotlin.test. */
class KmpLibraryPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.multiplatform")
        pluginManager.apply("com.android.kotlin.multiplatform.library")
        // Coverage of the host tests. The root project puts the modules together in one report.
        pluginManager.apply("org.jetbrains.kotlinx.kover")

        extensions.configure<KotlinMultiplatformExtension> {
            iosArm64()
            iosSimulatorArm64()

            targets.withType<KotlinMultiplatformAndroidLibraryTarget>().configureEach {
                // ":core:domain" becomes "….muse.core.domain"
                namespace = BASE_PACKAGE + path.replace(':', '.')
                compileSdk {
                    version = release(libs.int("android-compileSdk")) {
                        minorApiLevel = libs.int("android-compileSdkMinor")
                    }
                }
                minSdk = libs.int("android-minSdk")
                compilerOptions {
                    jvmTarget.set(MUSE_JVM_TARGET)
                }
                withHostTest {}
            }

            sourceSets.commonTest.dependencies {
                implementation(libs.findLibrary("kotlin-test").get())
            }
        }
    }
}
