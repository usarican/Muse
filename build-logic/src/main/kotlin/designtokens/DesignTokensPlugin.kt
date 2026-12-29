package designtokens

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.UntrackedTask
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType
import java.io.File

/** Applied to the root project: one tokens file in, one Kotlin, one Swift and one Markdown file out. */
class DesignTokensPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        val generate = tasks.register<GenerateDesignTokens>("generateDesignTokens") {
            group = "design"
            description = "Writes MuseTokens.kt, MuseTokens.swift and tokens.md from $TOKENS_SOURCE."
        }
        tasks.register<CheckDesignTokens>("checkDesignTokens") {
            group = "verification"
            description = "Fails when a generated token file is out of date."
            mustRunAfter(generate)
        }
        tasks.withType<DesignTokensTask>().configureEach {
            source.set(layout.projectDirectory.file(TOKENS_SOURCE))
            kotlin.set(layout.projectDirectory.file("androidApp/src/main/kotlin/com/ibrahimutkusarican/muse/theme/MuseTokens.kt"))
            swift.set(layout.projectDirectory.file("iosApp/iosApp/Theme/MuseTokens.swift"))
            markdown.set(layout.projectDirectory.file("docs/design/tokens.md"))
        }
    }
}

// Untracked: the generated files are committed sources of other modules, so Gradle must not own them.
@UntrackedTask(because = "It takes milliseconds and works on committed files")
abstract class DesignTokensTask : DefaultTask() {
    @get:Internal abstract val source: RegularFileProperty
    @get:Internal abstract val kotlin: RegularFileProperty
    @get:Internal abstract val swift: RegularFileProperty
    @get:Internal abstract val markdown: RegularFileProperty

    protected fun render(): Map<File, String> {
        val tokens = DesignTokens.parse(source.get().asFile.readText())
        return mapOf(
            kotlin.get().asFile to tokens.toKotlin(),
            swift.get().asFile to tokens.toSwift(),
            markdown.get().asFile to tokens.toMarkdown(),
        )
    }
}

abstract class GenerateDesignTokens : DesignTokensTask() {
    @TaskAction
    fun generate() = render().forEach { (file, content) ->
        file.parentFile.mkdirs()
        file.writeText(content)
    }
}

abstract class CheckDesignTokens : DesignTokensTask() {
    @TaskAction
    fun check() {
        val stale = render().filter { (file, content) -> !file.exists() || file.readText() != content }.keys
        if (stale.isNotEmpty()) {
            throw GradleException(
                "Out of date: ${stale.joinToString { it.name }}. Run ./gradlew generateDesignTokens and commit the result.",
            )
        }
    }
}
