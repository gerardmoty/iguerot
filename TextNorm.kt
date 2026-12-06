package com.iguerot.hakodech.core

import java.text.Normalizer

/**
 * Normalisation du texte pour la recherche :
 * minuscules, accents supprimés (é → e, niqqoud hébreu retiré), œ → oe,
 * apostrophes de translittération fusionnées (Bita'hon → bitahon, Mena'hem → menahem),
 * mais élisions françaises séparées (l'enfant → l enfant, qu'il → qu il).
 *
 * normalizeWithMap() renvoie aussi, pour chaque caractère normalisé, sa position
 * dans le texte d'origine : cela permet de surligner les mots trouvés dans le texte
 * intégral sans jamais le modifier.
 */
object TextNorm {

    private val ELISIONS = setOf(
        "l", "d", "j", "n", "s", "c", "m", "t",
        "qu", "jusqu", "lorsqu", "puisqu", "quoiqu", "presqu"
    )

    private fun isApostrophe(c: Char) =
        c == '\'' || c == '’' || c == '‘' || c == 'ʼ' || c == '`' || c == '´'

    class Mapped(val text: String, val origin: IntArray)

    fun normalize(s: String): String = normalizeWithMap(s, withMap = false).text

    fun normalizeWithMap(s: String, withMap: Boolean = true): Mapped {
        val sb = StringBuilder(s.length)
        val map = if (withMap) IntArray(s.length * 2 + 4) else IntArray(0)
        var tokenStart = 0 // début du mot courant dans sb

        fun put(ch: Char, i: Int) {
            if (withMap) {
                if (sb.length >= map.size) return // sécurité (n'arrive pas en pratique)
                map[sb.length] = i
            }
            sb.append(ch)
        }
        fun space(i: Int) {
            if (sb.isNotEmpty() && sb[sb.length - 1] != ' ') put(' ', i)
            tokenStart = sb.length
        }

        for (i in s.indices) {
            val c = s[i]
            when {
                isApostrophe(c) -> {
                    val token = sb.substring(tokenStart)
                    if (token in ELISIONS) space(i) // l'enfant → "l enfant"
                    // sinon : apostrophe de translittération, on fusionne (bita'hon → bitahon)
                }
                c.code < 128 -> {
                    if (c.isLetterOrDigit()) put(c.lowercaseChar(), i) else space(i)
                }
                c == 'œ' || c == 'Œ' -> { put('o', i); put('e', i) } // œ Œ
                c == 'æ' || c == 'Æ' -> { put('a', i); put('e', i) } // æ Æ
                Character.getType(c) == Character.NON_SPACING_MARK.toInt() -> { /* niqqoud, accents isolés */ }
                c.isLetterOrDigit() -> {
                    val decomposed = Normalizer.normalize(c.lowercaseChar().toString(), Normalizer.Form.NFD)
                    for (d in decomposed) {
                        if (Character.getType(d) != Character.NON_SPACING_MARK.toInt()) put(d, i)
                    }
                }
                else -> space(i)
            }
        }
        val text = sb.toString()
        return Mapped(text, if (withMap) map.copyOf(text.length) else map)
    }

    /** Découpe une saisie utilisateur en mots normalisés (≥ 2 caractères, ou nombres). */
    fun tokens(s: String): List<String> =
        normalize(s).split(' ').filter { it.length >= 2 || (it.isNotEmpty() && it.all(Char::isDigit)) }
}
