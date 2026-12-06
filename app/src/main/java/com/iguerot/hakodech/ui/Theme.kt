package com.iguerot.hakodech.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.iguerot.hakodech.core.Highlighter

val Forest = Color(0xFF3F1782)
val ForestDark = Color(0xFF2A0C5E)
val Gold = Color(0xFFC5A568)
val GoldLight = Color(0xFFE9DDBF)
val GoldDeep = Color(0xFF8A6D3B)
val Cream = Color(0xFFF7F3FC)
val Ink = Color(0xFF241638)
val Muted = Color(0xFF6E6380)
val Highlight = Color(0x66C5A568)
val HomeMuted = Color(0xFFE2D7F5)
val HomeCard = Color(0x992A0C5E)
val HomeBrush = Brush.verticalGradient(listOf(Forest, Color(0xFF5224A8), Color(0xFF3A1480), ForestDark))

@Composable
fun IguerotTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Forest, onPrimary = Color.White,
            secondary = Gold, onSecondary = Forest,
            secondaryContainer = GoldLight, onSecondaryContainer = Forest,
            background = Cream, onBackground = Ink,
            surface = Color.White, onSurface = Ink,
            surfaceVariant = Color(0xFFEFE8FA), onSurfaceVariant = Muted,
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
