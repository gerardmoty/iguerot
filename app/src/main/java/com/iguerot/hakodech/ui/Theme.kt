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

// Palette « nuit, or et parchemin »
val Navy = Color(0xFF0B1520)          // bleu nuit presque noir
val NavyLight = Color(0xFF15212E)
val Forest = Color(0xFF0F3B2E)       // émeraude profond
val ForestDark = Color(0xFF0D2620)
val Emerald = Color(0xFF1F5C47)
val EmeraldLight = Color(0xFF2E7D62)
val Gold = Color(0xFFCFA54A)         // or antique
val GoldLight = Color(0xFFF3E3B5)
val GoldBright = Color(0xFFF5DC8E)
val GoldDeep = Color(0xFF8C6A1F)
val Cream = Color(0xFFF6EFE2)        // parchemin
val Ink = Color(0xFF1E2B25)
val Muted = Color(0xFF66706A)
val Highlight = Color(0x66CFA54A)
val CardBorder = Color(0x59CFA54A)

/** Dégradé or (reflets) pour anneaux, filets et boutons. */
val GoldBrush = Brush.linearGradient(listOf(Color(0xFFA97C1F), GoldBright, Color(0xFFC9982F), GoldBright, Color(0xFFA97C1F)))
/** Dégradé émeraude pour les bandeaux. */
val ForestBrush = Brush.verticalGradient(listOf(Color(0xFF14483A), ForestDark))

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
            outline = CardBorder,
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
