package com.iguerot.hakodech.core

/**
 * Découpage d'un texte en passages pour la lecture à voix haute.
 * Chaque passage est une plage EXACTE du texte d'origine (début inclus, fin exclue),
 * ce qui permet de retrouver la position de chaque mot lu pour le surligner.
 */
object TextChunks {

    /** Plages [début, fin) d'au plus [max] caractères, coupées aux paragraphes, puis aux phrases, puis aux espaces. */
    fun ranges(text: String, max: Int): List<Pair<Int, Int>> {
        // 1. Paragraphes (séparés par une ligne vide), sans les espaces de bord.
        val paras = ArrayList<Pair<Int, Int>>()
        var start = 0
        for (m in Regex("\n\\s*\n").findAll(text)) {
            trimmed(text, start, m.range.first)?.let { paras.add(it) }
            start = m.range.last + 1
        }
        trimmed(text, start, text.length)?.let { paras.add(it) }

        // 2. Paragraphes trop longs : coupe aux phrases / espaces.
        val pieces = ArrayList<Pair<Int, Int>>()
        for ((a, b) in paras) {
            var s = a
            while (b - s > max) {
                val limit = s + max
                var cut = lastSentenceEnd(text, s, limit)
                if (cut < s + max / 3) cut = text.lastIndexOf(' ', limit - 1)
                val end = if (cut <= s) limit else cut + 1
                trimmed(text, s, end)?.let { pieces.add(it) }
                s = end
            }
            trimmed(text, s, b)?.let { pieces.add(it) }
        }

        // 3. Regroupe les petits paragraphes voisins jusqu'à [max].
        val out = ArrayList<Pair<Int, Int>>()
        for (p in pieces) {
            val last = out.lastOrNull()
            if (last != null && p.second - last.first <= max) out[out.size - 1] = last.first to p.second
            else out.add(p)
        }
        return out
    }

    /** Dernière fin de phrase (. ! ? … suivi d'un blanc) avant [limit], ou -1. */
    private fun lastSentenceEnd(text: String, from: Int, limit: Int): Int {
        var i = minOf(limit, text.length) - 2
        while (i >= from) {
            val c = text[i]
            if ((c == '.' || c == '!' || c == '?' || c == '\u2026') && text[i + 1].isWhitespace()) return i
            i--
        }
        return -1
    }

    /** Plages [début, fin) des phrases de [text]. */
    fun sentences(text: String): List<Pair<Int, Int>> {
        val out = ArrayList<Pair<Int, Int>>()
        var s = 0
        var i = 0
        while (i < text.length) {
            val c = text[i]
            val end = (c == '.' || c == '!' || c == '?' || c == '\u2026') && (i + 1 == text.length || text[i + 1].isWhitespace())
            if (end || c == '\n') {
                trimmed(text, s, i + 1)?.let { out.add(it) }
                s = i + 1
            }
            i++
        }
        trimmed(text, s, text.length)?.let { out.add(it) }
        return out
    }

    private fun trimmed(text: String, a: Int, b: Int): Pair<Int, Int>? {
        var s = a; var e = b
        while (s < e && text[s].isWhitespace()) s++
        while (e > s && text[e - 1].isWhitespace()) e--
        return if (e > s) s to e else null
    }

    /** Mot contenant la position [i] (plage [début, fin)), ou null si [i] tombe sur un blanc. */
    fun wordAt(text: String, i: Int): Pair<Int, Int>? {
        if (i < 0 || i >= text.length) return null
        fun isWordChar(c: Char) = c.isLetterOrDigit() || c == '\'' || c == '’' || c == '-'
        var idx = i
        if (!isWordChar(text[idx])) {
            // chercher le mot suivant tout proche (ponctuation, espace)
            var j = idx
            while (j < text.length && j - idx < 3 && !isWordChar(text[j])) j++
            if (j >= text.length || !isWordChar(text[j])) return null
            idx = j
        }
        var s = idx; var e = idx
        while (s > 0 && isWordChar(text[s - 1])) s--
        while (e < text.length && isWordChar(text[e])) e++
        return s to e
    }

    /** Index du dernier élément de [starts] (trié) inférieur ou égal à [t]. */
    fun indexAt(starts: IntArray, t: Int): Int {
        var lo = 0; var hi = starts.size - 1; var ans = -1
        while (lo <= hi) {
            val mid = (lo + hi) ushr 1
            if (starts[mid] <= t) { ans = mid; lo = mid + 1 } else hi = mid - 1
        }
        return ans
    }
}
