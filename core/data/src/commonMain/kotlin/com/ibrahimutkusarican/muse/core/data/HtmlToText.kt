package com.ibrahimutkusarican.muse.core.data

/**
 * The museum's descriptions as plain text. Paragraphs are separated by an empty line. The API uses little HTML:
 * mostly `p`, `br`, `em`, `a`, and rarely a list. This is not for HTML in general.
 */
internal fun String.htmlToText(): String =
    replace(whitespace, " ")
        .replace(lineBreak, "\n")
        .replace(listItem, "\n")
        .replace(blockEdge, "\n\n")
        .replace(tag, "")
        // After the tags are gone, so that an escaped "&lt;" is not mistaken for one.
        .replace(entity) { decode(it.value, it.groupValues[1]) }
        .replace(spaceAroundNewline, "\n")
        .replace(manyNewlines, "\n\n")
        .replace(manySpaces, " ")
        .trim()

private fun decode(whole: String, name: String): String {
    val code = when {
        name.startsWith("#x", ignoreCase = true) -> name.drop(2).toIntOrNull(radix = 16)
        name.startsWith("#") -> name.drop(1).toIntOrNull()
        else -> return namedEntities[name] ?: whole
    }
    return code?.toText() ?: whole
}

private fun Int.toText(): String? = when (this) {
    0xA0 -> " "
    in 0x20..0xD7FF, in 0xE000..0xFFFF -> toChar().toString()
    // Kotlin has no common function for characters that take two Chars.
    in 0x10000..0x10FFFF -> {
        val offset = this - 0x10000
        charArrayOf((0xD800 + (offset shr 10)).toChar(), (0xDC00 + (offset and 0x3FF)).toChar()).concatToString()
    }
    else -> null
}

private val whitespace = Regex("\\s+")
private val lineBreak = Regex("<br\\b[^>]*>", RegexOption.IGNORE_CASE)
private val listItem = Regex("<li\\b[^>]*>", RegexOption.IGNORE_CASE)
private val blockEdge = Regex("</?(?:p|div|ul|ol|blockquote|h[1-6])\\b[^>]*>", RegexOption.IGNORE_CASE)
private val tag = Regex("</?[a-z][^>]*>", RegexOption.IGNORE_CASE)
private val entity = Regex("&(#?\\w+);")
private val spaceAroundNewline = Regex(" *\n *")
private val manyNewlines = Regex("\n{3,}")
private val manySpaces = Regex(" {2,}")

private val namedEntities = mapOf(
    "amp" to "&",
    "lt" to "<",
    "gt" to ">",
    "quot" to "\"",
    "apos" to "'",
    "nbsp" to " ",
    "ndash" to "–",
    "mdash" to "—",
    "lsquo" to "‘",
    "rsquo" to "’",
    "ldquo" to "“",
    "rdquo" to "”",
    "hellip" to "…",
)
