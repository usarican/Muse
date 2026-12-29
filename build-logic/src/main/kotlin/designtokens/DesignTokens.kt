package designtokens

import groovy.json.JsonException
import groovy.json.JsonSlurper
import kotlin.math.roundToInt

/** The tokens file is wrong. The message names the token, so the build error is enough to fix it. */
class DesignTokenException(message: String) : IllegalArgumentException(message)

enum class Platform(val key: String) { Ios("ios"), Android("md") }

sealed interface Token {
    val name: String
    val use: String
}

data class ColorToken(
    override val name: String,
    val light: String,
    val dark: String,
    override val use: String,
) : Token

data class TypeToken(
    override val name: String,
    val family: String,
    val size: Number,
    val line: Number,
    val weight: Int,
    val tracking: Double,
    override val use: String,
) : Token

/** Spacing, radius and size. The unit is pt on iOS and dp on Android. */
data class NumberToken(
    override val name: String,
    val value: Number,
    override val use: String,
) : Token

/** One meaning, pointing at the token that carries it on each platform. */
data class SemanticToken(val name: String, val ios: String, val md: String, val use: String) {
    fun target(platform: Platform) = if (platform == Platform.Ios) ios else md
}

class Family<T : Token>(
    val shared: List<T>,
    val ios: List<T>,
    val md: List<T>,
    val semantic: List<SemanticToken>,
) {
    fun platform(platform: Platform) = if (platform == Platform.Ios) ios else md

    /**
     * What a platform's code can use, as constant name to token: semantic names first, then shared
     * tokens, then platform tokens that no semantic name covers. A covered platform token is left
     * out on purpose, so that code cannot reach for the platform name.
     */
    fun visibleTo(platform: Platform): List<Pair<String, T>> {
        val byName = (shared + platform(platform)).associateBy { it.name }
        val covered = semantic.map { it.target(platform) }.toSet()
        return semantic.map { it.name to byName.getValue(it.target(platform)) } +
            shared.map { it.name to it } +
            platform(platform).filter { it.name !in covered }.map { it.name.removePrefix("${platform.key}-") to it }
    }

    fun use(name: String, token: T) = semantic.find { it.name == name }?.use ?: token.use
}

class DesignTokens(
    val color: Family<ColorToken>,
    val type: Family<TypeToken>,
    val spacing: Family<NumberToken>,
    val radius: Family<NumberToken>,
    val size: Family<NumberToken>,
) {
    companion object {
        fun parse(json: String): DesignTokens {
            val root = try {
                Node("the tokens file", JsonSlurper().parseText(json))
            } catch (e: JsonException) {
                throw DesignTokenException("The tokens file is not valid JSON: ${e.message}")
            }
            root.allow("color", "type", "spacing", "radius", "size")

            val type = root.child("type")
            val families = type.list("families").associate { it.allow("name", "value").text("name") to it.text("value") }
            val scale = type.list("scale").associateBy { it.allow("name", "size", "line").text("name") }

            return DesignTokens(
                color = root.child("color").family {
                    it.allow("name", "light", "dark", "use")
                    ColorToken(it.name, it.color("light"), it.color("dark"), it.text("use"))
                },
                type = type.family("families", "scale") {
                    it.allow("name", "family", "size", "weight", "tracking", "use")
                    val step = it.lookup("size", scale)
                    TypeToken(
                        name = it.name,
                        family = it.lookup("family", families),
                        size = step.number("size"),
                        line = step.number("line"),
                        weight = it.number("weight").toInt(),
                        tracking = if (it.has("tracking")) it.number("tracking").toDouble() else 0.0,
                        use = it.text("use"),
                    )
                },
                spacing = root.child("spacing").family { numberToken(it) },
                radius = root.child("radius").family { numberToken(it) },
                size = root.child("size").family { numberToken(it) },
            )
        }

        private fun numberToken(node: Node): NumberToken {
            node.allow("name", "value", "use")
            return NumberToken(node.name, node.number("value"), node.text("use"))
        }
    }
}

private val HEX = Regex("#[0-9A-Fa-f]{6}")
private val RGBA = Regex("""rgba\((\d{1,3}),(\d{1,3}),(\d{1,3}),([01](?:\.\d+)?)\)""")

/** `#7A5200` or `rgba(0,0,0,0.12)` as 0xAARRGGBB, or null if it is neither. */
fun argbOrNull(value: String): Long? {
    if (HEX.matches(value)) return 0xFF000000 or value.drop(1).toLong(16)
    val parts = RGBA.matchEntire(value)?.groupValues?.drop(1) ?: return null
    val (red, green, blue) = parts.take(3).map { it.toLong() }
    val alpha = parts[3].toDouble()
    if (maxOf(red, green, blue) > 255 || alpha > 1) return null
    return ((alpha * 255).roundToInt().toLong() shl 24) or (red shl 16) or (green shl 8) or blue
}

/** A JSON object that knows where it is, for error messages. */
private class Node(private val where: String, value: Any?) {
    private val map = value as? Map<*, *> ?: fail("$where must be an object")

    val name: String get() = text("name")

    fun allow(vararg keys: String): Node {
        val unknown = map.keys - keys.toSet()
        if (unknown.isNotEmpty()) fail("$where has an unknown key: ${unknown.joinToString()}")
        return this
    }

    fun has(key: String) = map[key] != null

    fun child(key: String) = Node("\"$key\"", map[key])

    fun list(key: String): List<Node> {
        if (!has(key)) return emptyList()
        val items = map[key] as? List<*> ?: fail("$where: \"$key\" must be a list")
        return items.mapIndexed { index, item ->
            val name = (item as? Map<*, *>)?.get("name") ?: "$key[$index]"
            Node("Token \"$name\"", item)
        }
    }

    fun text(key: String): String {
        val text = map[key] as? String
        if (text.isNullOrBlank()) fail("$where has no \"$key\" value")
        // These end up in a Markdown table and in a code comment.
        if (listOf("\n", "|", "*/", "\"").any { it in text }) fail("$where: \"$key\" has a character that cannot be generated")
        return text
    }

    fun number(key: String): Number = map[key] as? Number ?: fail("$where has no \"$key\" number")

    fun color(key: String): String {
        val value = text(key)
        argbOrNull(value) ?: fail("$where: \"$value\" is not #RRGGBB or rgba(r,g,b,a)")
        return value
    }

    fun <V> lookup(key: String, values: Map<String, V>): V =
        values[text(key)] ?: fail("$where: \"${text(key)}\" is not a known $key")

    fun <T : Token> family(vararg extraKeys: String, read: (Node) -> T): Family<T> {
        allow("shared", "ios", "md", "semantic", *extraKeys)
        val family = Family(
            shared = list("shared").map(read),
            ios = list("ios").map(read),
            md = list("md").map(read),
            semantic = list("semantic").map {
                it.allow("name", "ios", "md", "use")
                SemanticToken(it.name, it.text("ios"), it.text("md"), it.text("use"))
            },
        )
        val names = (family.shared + family.ios + family.md).map { it.name } + family.semantic.map { it.name }
        names.groupBy { it }.values.find { it.size > 1 }?.let { fail("$where has \"${it.first()}\" twice") }

        for (platform in Platform.entries) {
            family.platform(platform).find { platform.key !in it.name.split("-") }?.let {
                fail("$where: \"${it.name}\" is under \"${platform.key}\" but its name does not say so")
            }
            val known = (family.shared + family.platform(platform)).map { it.name }
            family.semantic.find { it.target(platform) !in known }?.let {
                fail("Token \"${it.name}\" points at \"${it.target(platform)}\", which $where does not have for ${platform.key}")
            }
            val constants = family.visibleTo(platform).map { it.first }
            constants.groupBy { it }.values.find { it.size > 1 }?.let {
                fail("$where: two ${platform.key} tokens would both be called \"${it.first()}\"")
            }
        }
        return family
    }
}

private fun fail(message: String): Nothing = throw DesignTokenException(message)
