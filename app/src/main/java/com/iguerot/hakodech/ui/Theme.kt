package com.iguerot.hakodech.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.iguerot.hakodech.core.Highlighter

val Forest = Color(0xFF263F35)
val ForestDark = Color(0xFF1B2E26)
val Gold = Color(0xFFC5A568)
val GoldLight = Color(0xFFE9DDBF)
val GoldDeep = Color(0xFF8A6D3B)
val Cream = Color(0xFFF7F2E8)
val Ink = Color(0xFF26352E)
val Muted = Color(0xFF6B756F)
val Highlight = Color(0x66C5A568)

@Composable
fun IguerotTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Forest, onPrimary = Color.White,
            secondary = Gold, onSecondary = Forest,
            secondaryContainer = GoldLight, onSecondaryContainer = Forest,
            background = Cream, onBackground = Ink,
            surface = Color.White, onSurface = Ink,
            surfaceVariant = Color(0xFFF1EADB), onSurfaceVariant = Muted,
            outline = Color(0xFFD8CBAE),
        ),
        content = content
    )
}

/** Texte d'origine avec les mots recherchés surlignés en or (le texte lui-même n'est jamais modifié). */
fun highlighted(text: String, ranges: List<IntRange>): AnnotatedString = buildAnnotatedString {
    append(text)
    for (r in ranges) {
        if (r.first >= 0 && r.last < text.length) {
            addStyle(SpanStyle(background = Highlight, fontWeight = FontWeight.SemiBold, color = ForestDark), r.first, r.last + 1)
        }
    }
}

fun highlightedTerms(text: String, terms: List<String>): AnnotatedString =
    if (terms.isEmpty()) AnnotatedString(text) else highlighted(text, Highlighter.findRanges(text, terms))
