package com.iguerot.hakodech.core

/**
 * Thèmes de recherche. Chaque thème élargit la recherche à plusieurs formes
 * (orthographes de translittération, synonymes français). Les termes sont
 * comparés après normalisation (sans accents ni apostrophes).
 * Un terme terminé par '*' est un préfixe (guer* → guérir, guérison…).
 */
data class Theme(val label: String, val terms: List<String>)

object Themes {
    val all = listOf(
        Theme("Guérison", listOf("guerison", "guerir*", "gueri", "guerie", "refoua*", "refoua", "retablissement*", "retablir", "malade*", "maladie*")),
        Theme("Santé", listOf("sante", "medecin*", "docteur*", "operation*", "hopital", "hopitaux", "traitement*")),
        Theme("Parnassa", listOf("parnassa*", "parnossa*", "subsistance*", "gagne pain", "revenu*", "commerce*", "emploi*", "salaire*")),
        Theme("Bitachon", listOf("bitahon", "bitachon", "bitakhon", "confiance")),
        Theme("Joie", listOf("joie*", "simha*", "simcha*", "joyeu*", "allegresse")),
        Theme("Famille", listOf("famille*", "familial*", "chalom bayit", "shalom bayit", "epouse*", "enfants", "parents")),
        Theme("Mariage", listOf("mariage*", "chiddoukh*", "chidoukh*", "fiancailles", "houppa*", "se marier")),
        Theme("Éducation", listOf("education*", "eduquer", "ecole*", "yechiva*", "yeshiva*", "talmud torah", "eleve*")),
        Theme("Étude de la Torah", listOf("etude de la torah", "etudier la torah", "hassidout", "hassidisme", "tanya", "torah")),
        Theme("Mezouzot & Tefilines", listOf("mezouza*", "mezouzot", "tefilines", "tefilin*", "tefillin*")),
        Theme("Tsedaka", listOf("tsedaka*", "tsedakah", "charite", "aumone*")),
        Theme("Inquiétude", listOf("inquietude*", "inquiet*", "soucis", "angoisse*", "anxiete", "peur*", "tristesse")),
    )

    /** Si la saisie correspond à un thème (nom ou l'un de ses termes), on élargit automatiquement. */
    fun match(input: String): Theme? {
        val n = TextNorm.normalize(input).trim()
        if (n.isEmpty()) return null
        return all.firstOrNull { t ->
            TextNorm.normalize(t.label).trim() == n ||
                t.terms.any { it.removeSuffix("*") == n }
        }
    }
}

/** Requête de recherche prête pour SQLite FTS4 + termes pour le surlignage. */
class SearchQuery private constructor(
    val match: String?,           // expression MATCH FTS4 (null si recherche par numéro)
    val number: Int?,             // recherche par numéro de lettre
    val highlightTerms: List<String>, // termes normalisés ; '*' final = préfixe
    val theme: Theme?,
) {
    val isNone: Boolean get() = match == null && number == null

    companion object {
        val EMPTY = SearchQuery(null, null, emptyList(), null)

        fun build(input: String, forcedTheme: Theme? = null): SearchQuery {
            val raw = input.trim()
            if (raw.isEmpty() && forcedTheme == null) return EMPTY

            // « 1234 », « n°1234 », « lettre 1234 »
            val num = Regex("""^(?:lettre\s*)?(?:n\s*[°ºo.]?\s*)?(\d{1,5})$""", RegexOption.IGNORE_CASE)
                .find(raw)?.groupValues?.get(1)?.toIntOrNull()
            if (forcedTheme == null && num != null) return SearchQuery(null, num, emptyList(), null)

            val theme = forcedTheme ?: Themes.match(raw)
            if (theme != null) {
                val parts = theme.terms.map { termToFts(it) }
                return SearchQuery(parts.joinToString(" OR "), null, theme.terms.map { normTerm(it) }, theme)
            }

            val toks = TextNorm.tokens(raw)
            if (toks.isEmpty()) return EMPTY
            // Tous les mots doivent être présents (ET implicite) ; préfixe pour tolérer pluriels/conjugaisons.
            val match = toks.joinToString(" ") { if (it.length >= 3) "$it*" else it }
            return SearchQuery(match, null, toks.map { if (it.length >= 3) "$it*" else it }, null)
        }

        private fun normTerm(t: String): String {
            val star = t.endsWith("*")
            val n = TextNorm.normalize(t.removeSuffix("*")).trim()
            return if (star) "$n*" else n
        }

        /** Un terme d'une seule forme → token ou préfixe ; plusieurs mots → expression exacte entre guillemets. */
        private fun termToFts(t: String): String {
            val n = normTerm(t)
            return if (n.contains(' ')) "\"${n.removeSuffix("*")}\"" else n
        }
    }
}

/** Trouve les passages correspondant aux termes, dans le texte d'origine (positions d'origine). */
object Highlighter {

    fun findRanges(original: String, terms: List<String>, max: Int = 400): List<IntRange> {
        if (terms.isEmpty() || original.isEmpty()) return emptyList()
        val m = TextNorm.normalizeWithMap(original)
        val n = m.text
        val out = ArrayList<IntRange>()
        for (term in terms) {
            val prefix = term.endsWith("*")
            val t = term.removeSuffix("*")
            if (t.isBlank()) continue
            var from = 0
            while (out.size < max) {
                val idx = n.indexOf(t, from)
                if (idx < 0) break
                val startOk = idx == 0 || n[idx - 1] == ' '
                var end = idx + t.length // exclusif
                val endOk = end == n.length || n[end] == ' '
                if (startOk && (endOk || prefix)) {
                    if (prefix) while (end < n.length && n[end] != ' ') end++
                    val os = m.origin[idx]
                    val oe = m.origin[end - 1]
                    out.add(os..oe)
                }
                from = idx + 1
            }
        }
        return merge(out)
    }

    private fun merge(ranges: List<IntRange>): List<IntRange> {
        if (ranges.isEmpty()) return ranges
        val sorted = ranges.sortedBy { it.first }
        val res = ArrayList<IntRange>()
        var cur = sorted[0]
        for (r in sorted.drop(1)) {
            cur = if (r.first <= cur.last + 1) cur.first..maxOf(cur.last, r.last) else { res.add(cur); r }
        }
        res.add(cur)
        return res
    }

    /** Extrait autour de la première occurrence (texte d'origine, coupé aux espaces). */
    class Snippet(val text: String, val ranges: List<IntRange>)

    fun snippet(original: String, terms: List<String>, before: Int = 80, after: Int = 200): Snippet {
        val flat = original.replace(Regex("\\s*\\n+\\s*"), " ")
        val ranges = findRanges(flat, terms)
        if (ranges.isEmpty()) {
            val cut = cutAt(flat, 0, before + after)
            return Snippet(cut, emptyList())
        }
        val first = ranges[0].first
        var start = maxOf(0, first - before)
        if (start > 0) { val sp = flat.indexOf(' ', start); if (sp in start until first) start = sp + 1 }
        var end = minOf(flat.length, first + after)
        if (end < flat.length) { val sp = flat.lastIndexOf(' ', end); if (sp > first) end = sp }
        val prefix = if (start > 0) "… " else ""
        val suffix = if (end < flat.length) " …" else ""
        val body = flat.substring(start, end)
        val shifted = ranges.filter { it.first >= start && it.last < end }
            .map { (it.first - start + prefix.length)..(it.last - start + prefix.length) }
        return Snippet(prefix + body + suffix, shifted)
    }

    private fun cutAt(s: String, start: Int, len: Int): String {
        if (s.length <= len) return s
        val sp = s.lastIndexOf(' ', len)
        return s.substring(start, if (sp > 0) sp else len) + " …"
    }
}
