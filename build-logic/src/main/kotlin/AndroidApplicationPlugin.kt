import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

/** The Android app: SDK levels, JVM target, Compose. */
class AndroidApplicationPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.application")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

        extensions.configure<ApplicationExtension> {
            compileSdk {
                version = release(libs.int("android-compileSdk")) {
                    minorApiLevel = libs.int("android-compileSdkMinor")
                }
            }
            defaultConfig {
                minSdk = libs.int("android-minSdk")
                targetSdk = libs.int("android-targetSdk")
            }
            compileOptions {
                sourceCompatibility = JavaVersion.toVersion(MUSE_JVM_TARGET.target)
                targetCompatibility = JavaVersion.toVersion(MUSE_JVM_TARGET.target)
            }
            buildFeatures {
                compose = true
            }
        }

        extensions.configure<KotlinAndroidProjectExtension> {
            compilerOptions {
                jvmTarget.set(MUSE_JVM_TARGET)
            }
        }
    }
}
