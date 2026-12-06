package com.iguerot.hakodech.core

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import org.jsoup.nodes.Node
import org.jsoup.nodes.TextNode
import java.util.IdentityHashMap

/** Une lettre telle qu'elle figure sur koulam.app — texte repris tel quel, jamais réécrit. */
data class ParsedLetter(
    val page: Int,
    val number: Int,          // numéro de lettre (ou rang dans la page pour les « Compléments » sans numéro)
    val numbered: Boolean,    // true si le numéro vient d'un titre « Lettre n°X »
    val heading: String,      // titre exact, ex. « Lettre n°1 »
    val subtitle: String,     // ex. « Iguerot Kodesh du Rabbi de Loubavitch — lettre n°1, traduction française »
    val date: String,         // ligne date/lieu telle qu'écrite ; vide si absente
    val body: String,         // texte intégral (paragraphes séparés par une ligne vide), notes comprises
)

data class PageEntry(val page: Int, val first: Int?, val last: Int?, val label: String)

object KoulamParser {

    const val BASE = "https://koulam.app/iguerot/"
    fun pageUrl(page: Int) = "${BASE}p/$page/"

    private val LETTER_HEADING = Regex("""^\s*Lettre\s*n\s*[°ºo]?\s*\.?\s*(\d{1,5})\b""", RegexOption.IGNORE_CASE)
    private val PAGE_LINK = Regex("""/iguerot/p/(\d{1,4})/?(?:[?#].*)?$""")
    private val RANGE = Regex("""(\d{1,5})\s*[–—\-]\s*(\d{1,5})""")
    private val SINGLE = Regex("""(\d{1,5})""")
    private val SUBTITLE = Regex("""^\s*Iguerot\s+Kodesh""", RegexOption.IGNORE_CASE)
    private val DATE_WORDS = Regex(
        """(?i)(tichri|tishri|h[ée]chvan|kislev|t[ée]vet|ch[ée]vat|chvat|adar|nissan|iyar|sivan|tamouz|\bav\b|eloul|""" +
            """janvier|f[ée]vrier|\bmars\b|avril|\bmai\b|juin|juillet|ao[uû]t|septembre|octobre|novembre|d[ée]cembre|""" +
            """\b5[67]\d\d\b|\b19\d\d\b|\b20\d\d\b)"""
    )
    private val REDIGEE = Regex("""(?i)r[ée]dig[ée]e""")
    private val NAV_TEXT = Regex(
        """(?i)^(\W*)(lettres?\s+(suivantes?|pr[ée]c[ée]dentes?)|sommaire|retour|accueil|t[ée]l[ée]charger|""" +
            """voir (toutes|aussi)|page suivante|page pr[ée]c[ée]dente)\b"""
    )
    private val SKIP_CONTAINERS = Regex("""(?i)(^|[\s_-])(nav|navbar|breadcrumb|footer|cta|download|banner|menu|share|cookie)([\s_-]|$)""")

    private val BLOCK_TAGS = setOf(
        "p", "li", "blockquote", "pre", "h1", "h2", "h3", "h4", "h5", "h6",
        "div", "dd", "dt", "figcaption", "td", "th", "section", "article", "aside", "header", "footer"
    )

    private val SUPERSCRIPT = mapOf(
        '0' to '⁰', '1' to '¹', '2' to '²', '3' to '³', '4' to '⁴',
        '5' to '⁵', '6' to '⁶', '7' to '⁷', '8' to '⁸', '9' to '⁹'
    )

    // ---------------------------------------------------------------- Sommaire

    fun parseIndex(html: String): List<PageEntry> {
        val doc = Jsoup.parse(html, BASE)
        val byPage = LinkedHashMap<Int, PageEntry>()
        for (a in doc.select("a[href]")) {
            val href = a.absUrl("href").ifEmpty { a.attr("href") }
            val p = PAGE_LINK.find(href)?.groupValues?.get(1)?.toIntOrNull() ?: continue
            if (p <= 0 || byPage.containsKey(p)) continue
            val label = a.text().trim()
            val r = RANGE.find(label)
            val (first, last) = when {
                r != null -> r.groupValues[1].toInt() to r.groupValues[2].toInt()
                else -> SINGLE.find(label)?.groupValues?.get(1)?.toInt()?.let { it to it } ?: (null to null)
            }
            byPage[p] = PageEntry(p, first, last, label.ifEmpty { "Page $p" })
        }
        return byPage.values.sortedBy { it.page }
    }

    // ---------------------------------------------------------------- Page de lettres

    fun parsePage(html: String, page: Int): List<ParsedLetter> {
        val doc: Document = Jsoup.parse(html, pageUrl(page))
        doc.select("script, style, noscript, template, svg, form, button, iframe, nav").remove()
        val body = doc.body() ?: return emptyList()

        val all = body.allElements
        val order = IdentityHashMap<Element, Int>(all.size)
        all.forEachIndexed { i, e -> order[e] = i }

        val headingTags = setOf("h1", "h2", "h3", "h4")
        val candidates = all.filter { it.tagName() in headingTags && !insideSkipped(it) }
        var delimiters = candidates.filter { LETTER_HEADING.containsMatchIn(it.text()) && it.text().length <= 90 }
        val numbered = delimiters.isNotEmpty()
        if (!numbered) {
            // Pages « Compléments » : on découpe sur les titres de même niveau que le premier titre de contenu.
            val h = candidates.filter { it.tagName() != "h1" && it.text().isNotBlank() && !NAV_TEXT.containsMatchIn(it.text()) }
            val level = h.firstOrNull()?.tagName()
            delimiters = if (level != null) h.filter { it.tagName() == level } else emptyList()
        }
        if (delimiters.isEmpty()) return emptyList()

        // Conteneur commun aux lettres : on ignore tout ce qui est en dehors (menus, pied de page du site).
        val container = commonAncestor(delimiters) ?: body
        val delimSet = delimiters.toHashSet()

        // Blocs de texte dans l'ordre du document : blocs « feuilles » + texte libre placé
        // directement à côté d'autres blocs (ex. <header><h2>…</h2><span>sous-titre</span></header>).
        val blocks = ArrayList<TextBlock>()
        for (e in container.allElements) {
            val isBlock = e === container || e.tagName() in BLOCK_TAGS
            if (!isBlock || e in delimSet || insideDelimiter(e, delimSet) || insideSkipped(e)) continue
            val pos = order[e]?.toDouble() ?: continue
            if (isLeafBlock(e) && e !== container) {
                if (!isNavigation(e)) blockText(e).takeIf { it.isNotBlank() }?.let { blocks.add(TextBlock(pos, it)) }
                continue
            }
            // Bloc non-feuille : récupérer les suites de nœuds en ligne (texte, <span>, <em>…).
            val run = ArrayList<Node>()
            var runPos = pos + 0.5
            for (child in e.childNodes()) {
                if (child is Element && (child.tagName() in BLOCK_TAGS || child.select(BLOCK_SELECTOR).isNotEmpty())) {
                    flushRun(run, runPos, blocks)
                    runPos = (order[child.allElements.last()] ?: order[child] ?: 0) + 0.5
                } else {
                    if (run.isEmpty() && child is Element) runPos = (order[child] ?: 0).toDouble()
                    run.add(child)
                }
            }
            flushRun(run, runPos, blocks)
        }
        blocks.sortBy { it.pos }

        val positions = delimiters.map { (order[it] ?: 0).toDouble() }
        val blocksPer = List(delimiters.size) { ArrayList<String>() }
        for (b in blocks) {
            var idx = -1
            for (i in positions.indices) if (positions[i] < b.pos) idx = i else break
            if (idx >= 0) blocksPer[idx].add(b.text)
        }

        return delimiters.mapIndexedNotNull { i, h ->
            val heading = h.text().trim()
            val letterBlocks = blocksPer[i]
            if (letterBlocks.isEmpty()) return@mapIndexedNotNull null
            val number = if (numbered) LETTER_HEADING.find(heading)!!.groupValues[1].toInt() else i + 1

            var subtitle = ""
            var date = ""
            val rest = ArrayList<String>(letterBlocks)
            if (rest.isNotEmpty() && SUBTITLE.containsMatchIn(rest[0]) && rest[0].length < 200) {
                subtitle = rest.removeAt(0)
            }
            // La ligne de date/lieu, si elle existe, est parmi les deux premiers blocs et reste courte.
            for (k in 0 until minOf(2, rest.size)) {
                val b = rest[k]
                if (b.length <= 140 && (REDIGEE.containsMatchIn(b) || (DATE_WORDS.containsMatchIn(b) && b.any(Char::isDigit)))) {
                    date = rest.removeAt(k); break
                }
            }
            ParsedLetter(page, number, numbered, heading, subtitle, date, rest.joinToString("\n\n"))
        }
    }

    // ---------------------------------------------------------------- utilitaires

    private val BLOCK_SELECTOR = BLOCK_TAGS.joinToString(", ")

    private class TextBlock(val pos: Double, val text: String)

    private fun flushRun(run: ArrayList<Node>, pos: Double, out: ArrayList<TextBlock>) {
        if (run.isEmpty()) return
        val wrapper = Element("p")
        run.forEach { wrapper.appendChild(it.clone()) }
        run.clear()
        if (!isNavigation(wrapper)) blockText(wrapper).takeIf { it.isNotBlank() }?.let { out.add(TextBlock(pos, it)) }
    }

    private fun insideDelimiter(e: Element, delims: Set<Element>): Boolean {
        var cur = e.parent()
        while (cur != null) { if (cur in delims) return true; cur = cur.parent() }
        return false
    }

    private fun isLeafBlock(e: Element): Boolean {
        for (d in e.allElements) {
            if (d !== e && d.tagName() in BLOCK_TAGS) return false
        }
        return true
    }

    private fun insideSkipped(e: Element): Boolean {
        var cur: Element? = e
        while (cur != null) {
            val tag = cur.tagName()
            if (tag == "nav" || tag == "body") return tag == "nav"
            val cls = (cur.className() + " " + cur.id())
            if (cls.isNotBlank() && SKIP_CONTAINERS.containsMatchIn(cls)) return true
            if (tag == "footer" && cur.parent()?.tagName() == "body") return true
            cur = cur.parent()
        }
        return false
    }

    private fun isNavigation(e: Element): Boolean {
        val text = e.text().trim()
        if (text.isEmpty()) return true
        val linkLen = e.select("a").sumOf { it.text().trim().length }
        if (linkLen > 0 && linkLen >= text.length * 0.9) return true // bloc constitué uniquement de liens
        if (text.length < 80 && NAV_TEXT.containsMatchIn(text)) return true
        return false
    }

    private fun commonAncestor(els: List<Element>): Element? {
        if (els.isEmpty()) return null
        var anc: Element? = els[0].parent()
        while (anc != null) {
            val a = anc
            if (els.all { isDescendant(it, a) }) return a
            anc = a.parent()
        }
        return null
    }

    private fun isDescendant(e: Element, anc: Element): Boolean {
        var cur: Element? = e.parent()
        while (cur != null) { if (cur === anc) return true; cur = cur.parent() }
        return false
    }

    /** Texte d'un bloc : espaces normalisés, <br> → saut de ligne, appels de notes en exposant. */
    fun blockText(e: Element): String {
        val sb = StringBuilder()
        fun walk(n: Node) {
            when (n) {
                is TextNode -> sb.append(n.text())
                is Element -> when (n.tagName()) {
                    "br" -> sb.append('\n')
                    "sup" -> {
                        val t = n.text().trim()
                        if (t.isNotEmpty() && t.all { it.isDigit() }) t.forEach { sb.append(SUPERSCRIPT[it]) }
                        else n.childNodes().forEach { walk(it) }
                    }
                    else -> n.childNodes().forEach { walk(it) }
                }
            }
        }
        if (e.tagName() == "li") {
            val parent = e.parent()
            if (parent?.tagName() == "ol") sb.append("${e.elementSiblingIndex() + 1}. ") else sb.append("• ")
        }
        e.childNodes().forEach { walk(it) }
        return sb.toString()
            .replace(' ', ' ')
            .lines().joinToString("\n") { it.replace(Regex("[ \\t]+"), " ").trim() }
            .trim()
    }
}
