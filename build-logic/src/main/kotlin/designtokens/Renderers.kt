package designtokens

const val TOKENS_SOURCE = "design-tokens/muse.tokens.json"
private const val HEADER = "Generated from $TOKENS_SOURCE by ./gradlew generateDesignTokens. Do not edit."

fun DesignTokens.toKotlin(): String = buildString {
    val android = Platform.Android
    appendLine("// $HEADER")
    appendLine("package com.ibrahimutkusarican.muse.theme")
    appendLine()
    appendLine("/** Raw values. Colors are 0xAARRGGBB, sizes are dp, or sp for type. MuseTheme turns them into Compose types. */")
    appendLine("object MuseTokens {")

    fun section(name: String, lines: List<String>, last: Boolean = false) {
        appendLine("    object $name {")
        lines.forEach { appendLine("        $it") }
        appendLine("    }")
        if (!last) appendLine()
    }

    fun colors(value: (ColorToken) -> String) = color.visibleTo(android).flatMap { (name, token) ->
        listOf("/** ${color.use(name, token)} */", "const val ${name.screaming()}: Long = ${argb(value(token))}")
    }

    fun numbers(family: Family<NumberToken>) = family.visibleTo(android).flatMap { (name, token) ->
        listOf("/** ${family.use(name, token)} */", "const val ${name.screaming()} = ${token.value}")
    }

    section("Light", colors { it.light })
    section("Dark", colors { it.dark })
    section(
        "Type",
        type.visibleTo(android).flatMapIndexed { index, (name, token) ->
            listOfNotNull("".takeIf { index > 0 }) + listOf(
                "/** ${type.use(name, token)} */",
                "object ${name.pascal()} {",
                "    const val FAMILY = \"${token.family}\"",
                "    const val SIZE = ${token.size}",
                "    const val LINE_HEIGHT = ${token.line}",
                "    const val WEIGHT = ${token.weight}",
                "    const val TRACKING = ${token.tracking}",
                "}",
            )
        },
    )
    section("Spacing", numbers(spacing))
    section("Radius", numbers(radius))
    section("Size", numbers(size), last = true)
    appendLine("}")
}.trimLineEnds()

fun DesignTokens.toSwift(): String = buildString {
    val ios = Platform.Ios
    appendLine("// $HEADER")
    appendLine()
    appendLine("/// Raw values. Colors are 0xAARRGGBB, sizes are points. MuseTheme turns them into SwiftUI types.")
    appendLine("enum MuseTokens {")

    fun section(name: String, lines: List<String>, last: Boolean = false) {
        appendLine("    enum $name {")
        lines.forEach { appendLine("        $it") }
        appendLine("    }")
        if (!last) appendLine()
    }

    fun colors(value: (ColorToken) -> String) = color.visibleTo(ios).flatMap { (name, token) ->
        listOf("/// ${color.use(name, token)}", "static let ${name.camel()}: UInt32 = ${argb(value(token))}")
    }

    fun numbers(family: Family<NumberToken>) = family.visibleTo(ios).flatMap { (name, token) ->
        listOf("/// ${family.use(name, token)}", "static let ${name.camel()}: Double = ${token.value}")
    }

    section("Light", colors { it.light })
    section("Dark", colors { it.dark })
    section(
        "Typography", // "Type" is reserved in Swift
        type.visibleTo(ios).flatMapIndexed { index, (name, token) ->
            listOfNotNull("".takeIf { index > 0 }) + listOf(
                "/// ${type.use(name, token)}",
                "enum ${name.pascal()} {",
                "    static let family = \"${token.family}\"",
                "    static let size: Double = ${token.size}",
                "    static let lineHeight: Double = ${token.line}",
                "    static let weight = ${token.weight}",
                "    static let tracking: Double = ${token.tracking}",
                "}",
            )
        },
    )
    section("Spacing", numbers(spacing))
    section("Radius", numbers(radius))
    section("Size", numbers(size), last = true)
    appendLine("}")
}.trimLineEnds()

fun DesignTokens.toMarkdown(): String = buildString {
    appendLine("# Design tokens")
    appendLine()
    appendLine("<!-- $HEADER -->")
    appendLine()
    appendLine(
        "Generated from [`muse.tokens.json`](../../$TOKENS_SOURCE). Change a value there, run " +
            "`./gradlew generateDesignTokens`, then bring the Muse Design System in line. Why: " +
            "[ADR 0008](../adr/0008-generated-design-tokens.md).",
    )
    appendLine()
    appendLine("Rules that hold everywhere are in [README.md](README.md). How themes use these: [theme-code.md](theme-code.md).")

    fun table(title: String, columns: List<String>, rows: List<List<String>>) {
        appendLine()
        appendLine("## $title")
        appendLine()
        appendLine(columns.row())
        appendLine(columns.map { "---" }.row())
        rows.forEach { appendLine(it.row()) }
    }

    val semantic = listOf(color, type, spacing, radius, size).flatMap { it.semantic }
    table(
        "Semantic names",
        listOf("Name", "iOS", "Android", "Use"),
        semantic.map { listOf(it.name.code(), it.ios.code(), it.md.code(), it.use) },
    )
    appendLine()
    appendLine("Code uses these names. A platform token that has a semantic name is not generated under its own name.")

    for ((title, tokens) in listOf("iOS colors" to color.ios, "Android colors" to color.md)) {
        table(
            title,
            listOf("Token", "Light", "Dark", "Use"),
            tokens.map { listOf(it.name.code(), it.light.code(), it.dark.code(), it.use) },
        )
    }
    table(
        "Type",
        listOf("Style", "Family", "Size / line", "Weight", "Tracking", "Use"),
        (type.shared + type.ios + type.md).map {
            listOf(it.name.code(), it.family, "${it.size} / ${it.line}", "${it.weight}", "${it.tracking}", it.use)
        },
    )
    for ((title, family) in listOf("Spacing" to spacing, "Radius" to radius, "Touch targets" to size)) {
        table(
            "$title (pt / dp)",
            listOf("Token", "Value", "Use"),
            (family.shared + family.ios + family.md).map { listOf(it.name.code(), "${it.value}", it.use) },
        )
    }
}

private fun argb(value: String) = "0x%08X".format(checkNotNull(argbOrNull(value)))

private fun String.words() = split("-")
private fun String.screaming() = replace('-', '_').uppercase()
private fun String.pascal() = words().joinToString("") { it.replaceFirstChar(Char::uppercase) }
private fun String.camel() = pascal().replaceFirstChar(Char::lowercase)
private fun String.code() = "`$this`"
private fun List<String>.row() = joinToString(" | ", "| ", " |")
private fun String.trimLineEnds() = lines().joinToString("\n") { it.trimEnd() }
