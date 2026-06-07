package com.example.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

fun highlightSyntax(text: String): AnnotatedString {
    return buildAnnotatedString {
        append(text)

        // Very fast, naive syntax highlighting engine using Regex
        
        // Keywords
        val keywords = listOf(
            // Kotlin/Java
            "fun", "class", "val", "var", "import", "package", "override", "public", "private", "protected",
            "return", "if", "else", "for", "while", "when", "true", "false", "null", "suspend", "interface",
            "object", "is", "as", "in", "it", "try", "catch", "finally", "let", "apply", "run", "with",
            "extends", "implements", "throws", "new", "static", "void",
            // Python
            "def", "from", "print", "self", "pass", "yield", "lambda", "global", "nonlocal", // Python
            "elif", "del", "except", "raise", "assert", "with", "yield",
            // JS/TS
            "const", "function", "export", "default", "await", "async", "typeof", "instanceof", "let",
            // C++
            "include", "using", "namespace", "struct", "template", "typename", "virtual", "inline", "friend", "constexpr",
            // PHP
            "echo", "die", "isset", "empty", "require", "include_once", "require_once", "array", "foreach"
        )
        val keywordPattern = "\\b(${keywords.joinToString("|")})\\b".toRegex()
        keywordPattern.findAll(text).forEach { match ->
            addStyle(SpanStyle(color = Color(0xFFC678DD)), match.range.first, match.range.last + 1)
        }
        
        // HTML/XML tags
        val xmlTagPattern = "</?[\\w-]+[^>]*>".toRegex()
        xmlTagPattern.findAll(text).forEach { match ->
            addStyle(SpanStyle(color = Color(0xFFE06C75)), match.range.first, match.range.last + 1)
        }
        
        // CSS classes/ids
        val cssPattern = "[.#][\\w-]+".toRegex()
        cssPattern.findAll(text).forEach { match ->
            addStyle(SpanStyle(color = Color(0xFFD19A66)), match.range.first, match.range.last + 1)
        }

        // String literals
        val stringPattern = "\"[^\"]*\"|'[^']*'".toRegex()
        stringPattern.findAll(text).forEach { match ->
            addStyle(SpanStyle(color = Color(0xFF98C379)), match.range.first, match.range.last + 1)
        }

        // Numbers
        val numberPattern = "\\b\\d+(\\.\\d+)?\\b".toRegex()
        numberPattern.findAll(text).forEach { match ->
            addStyle(SpanStyle(color = Color(0xFFD19A66)), match.range.first, match.range.last + 1)
        }

        // Functions / Annotations
        val functionPattern = "\\b[a-zA-Z_]\\w*(?=\\s*\\()".toRegex()
        functionPattern.findAll(text).forEach { match ->
            addStyle(SpanStyle(color = Color(0xFF61AFEF)), match.range.first, match.range.last + 1)
        }
        
        // Annotations
        val annotationPattern = "@[a-zA-Z_]\\w*".toRegex()
        annotationPattern.findAll(text).forEach { match ->
            addStyle(SpanStyle(color = Color(0xFFE5C07B)), match.range.first, match.range.last + 1)
        }

        // Comments (Single line)
        val commentPattern = "//.*".toRegex()
        commentPattern.findAll(text).forEach { match ->
            addStyle(SpanStyle(color = Color(0xFF5C6370)), match.range.first, match.range.last + 1)
        }
        
        val pythonCommentPattern = "#.*".toRegex()
        pythonCommentPattern.findAll(text).forEach { match ->
            addStyle(SpanStyle(color = Color(0xFF5C6370)), match.range.first, match.range.last + 1)
        }

        // Type definitions
        val typePattern = "\\b[A-Z][a-zA-Z0-9_]*\\b".toRegex()
        typePattern.findAll(text).forEach { match ->
            addStyle(SpanStyle(color = Color(0xFFE5C07B)), match.range.first, match.range.last + 1)
        }
    }
}

class SyntaxHighlighterVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val coloredString = highlightSyntax(text.text)
        return TransformedText(coloredString, OffsetMapping.Identity)
    }
}
