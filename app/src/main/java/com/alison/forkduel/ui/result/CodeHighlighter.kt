package com.alison.forkduel.ui.result

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

// The colors used for each kind of token (taken from colors.xml by the caller).
data class CodeColors(
    val keyword: Color,
    val function: Color,
    val string: Color,
    val plain: Color
)

private val KOTLIN_KEYWORDS = setOf(
    "fun", "return", "val", "var", "for", "in", "if", "else", "when", "while", "until"
)

// Splits code into tokens, in priority order:
// 1. a string literal: "..."
// 2. a word (identifier or keyword)
// 3. any other single character (spaces, symbols, line breaks)
private val TOKEN_REGEX = Regex("\"[^\"]*\"|[A-Za-z_][A-Za-z0-9_]*|.", RegexOption.DOT_MATCHES_ALL)

// Very small Kotlin syntax highlighter, good enough for the short snippets
// shown in the duel. The old XML layout did this by hand with one TextView per
// colored piece; here any snippet from the JSON gets colored automatically.
fun highlightKotlin(code: String, colors: CodeColors): AnnotatedString = buildAnnotatedString {
    TOKEN_REGEX.findAll(code).forEach { match ->
        val token = match.value
        val nextCharacter = code.getOrNull(match.range.last + 1)

        val tokenColor = when {
            token.startsWith('"') -> colors.string
            token in KOTLIN_KEYWORDS -> colors.keyword
            // A word directly followed by "(" is a function name/call, e.g. solve(
            token.first().isLetter() && nextCharacter == '(' -> colors.function
            else -> colors.plain
        }

        withStyle(SpanStyle(color = tokenColor)) {
            append(token)
        }
    }
}
