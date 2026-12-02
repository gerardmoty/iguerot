package com.iguerot.hakodech.core

import org.junit.Assert.assertTrue
import org.junit.Test

/** Vérifie l'analyse des pages Koulam, la normalisation et la construction des recherches. */
class CoreTest {
    private fun check(name: String, cond: Boolean) = assertTrue(name, cond)

    @Test
    fun parsingNormalisationRecherche() {
    // Structure A : h2 + p à plat dans <main>, pied de page du site hors <main>
    val a = """<html><body><header class="site-header"><a href="/">Koulam</a></header>
    <nav class="breadcrumb"><a href="/iguerot/">Iguerot</a></nav>
    <main><h1>Lettres 1–20</h1>
    <h2>Lettre n°1</h2><p>Iguerot Kodesh du Rabbi de Loubavitch — lettre n°1, traduction française</p>
    <p>Par la grâce de D.ieu, 12 Tamouz 5688,</p><p>Au grand érudit, le Rav Israël Jacobson,</p>
    <p>Je vous remercie pour votre lettre. Que D.ieu vous accorde une prompte guérison<sup>1</sup> et la Parnassa.</p>
    <p>Mena'hem Schneerson</p><p>(1) Note du traducteur.</p>
    <h2>Lettre n°2</h2><p>Iguerot Kodesh du Rabbi de Loubavitch — lettre n°2, traduction française</p>
    <p>Le Bita'hon apporte la joie dans l'âme, l'enfant grandit.</p><p>M. S.</p>
    <p><a href="/iguerot/p/2/">Lettres suivantes →</a></p>
    </main><footer><p>Téléchargez l'application Koulam</p></footer></body></html>"""
    val la = KoulamParser.parsePage(a, 1)
    check("A: 2 lettres", la.size == 2)
    check("A: numéro 1", la[0].number == 1 && la[0].numbered)
    check("A: sous-titre", la[0].subtitle.startsWith("Iguerot Kodesh"))
    check("A: date", la[0].date == "Par la grâce de D.ieu, 12 Tamouz 5688,")
    check("A: corps commence par destinataire", la[0].body.startsWith("Au grand érudit"))
    check("A: appel de note en exposant", la[0].body.contains("guérison¹"))
    check("A: note conservée", la[0].body.contains("(1) Note du traducteur."))
    check("A: pas de nav dans lettre 2", !la[1].body.contains("suivantes"))
    check("A: pas de pied de page", la.none { it.body.contains("Téléchargez") })
    check("A: lettre 2 sans date", la[1].date == "")

    // Structure B : chaque lettre dans <article>, sous-titre en <span> à côté du titre
    val b = """<html><body><div class="content">
    <article><header><h2>Lettre n°41</h2><span class="sub">Iguerot Kodesh du Rabbi de Loubavitch — lettre n°41, traduction française</span></header>
    <div class="date">B.H., 3 Kislev 5703, Brooklyn</div><div>Texte de la lettre 41.<br>Deuxième ligne.</div></article>
    <article><header><h2>Lettre n°42</h2></header><p>[Rédigée avant 5700]</p><p>Texte 42 sur la santé.</p>
    <ol><li>Première note</li><li>Seconde note</li></ol></article>
    </div><div class="footer-cta"><p>Découvrez l'app</p></div></body></html>"""
    val lb = KoulamParser.parsePage(b, 3)
    check("B: 2 lettres", lb.size == 2)
    check("B: sous-titre en span", lb[0].subtitle.contains("lettre n°41"))
    check("B: date div", lb[0].date.startsWith("B.H., 3 Kislev 5703"))
    check("B: br → saut de ligne", lb[0].body == "Texte de la lettre 41.\nDeuxième ligne.")
    check("B: Rédigée = date", lb[1].date == "[Rédigée avant 5700]")
    check("B: liste numérotée", lb[1].body.contains("2. Seconde note"))
    check("B: pas de CTA", lb.none { it.body.contains("Découvrez") })

    // Structure C : page Compléments sans numéro
    val c = """<html><body><main><h1>Compléments</h1><h2>Lettre au Rav X</h2><p>Texte complément un.</p><h2>Autre lettre</h2><p>Texte deux.</p></main></body></html>"""
    val lc = KoulamParser.parsePage(c, 446)
    check("C: 2 compléments", lc.size == 2 && !lc[0].numbered && lc[1].number == 2)

    // Sommaire
    val idx = """<html><body><a href="/iguerot/p/1/">Lettres 1–20</a><a href="https://koulam.app/iguerot/p/2/">Lettres 21 – 40</a>
    <a href="/iguerot/p/446/">Compléments</a><a href="/iguerot/p/1/">doublon</a><a href="/autre/">x</a></body></html>"""
    val pages = KoulamParser.parseIndex(idx)
    check("Index: 3 pages", pages.size == 3)
    check("Index: plage", pages[1].first == 21 && pages[1].last == 40)
    check("Index: compléments", pages[2].first == null)

    // Normalisation
    check("Norm accents", TextNorm.normalize("Guérison, SANTÉ") == "guerison sante")
    check("Norm translit", TextNorm.normalize("Bita'hon Mena’hem") == "bitahon menahem")
    check("Norm élision", TextNorm.normalize("l'enfant qu’il d'une") == "l enfant qu il d une")
    check("Norm œ", TextNorm.normalize("cœur") == "coeur")
    check("Norm hébreu niqqoud", TextNorm.normalize("שָׁלוֹם") == "שלום")

    // Requêtes
    val q1 = SearchQuery.build("guérison")
    check("Thème auto guérison", q1.theme?.label == "Guérison" && q1.match!!.contains(" OR "))
    val q2 = SearchQuery.build("Bitachon")
    check("Thème Bitachon contient bitahon", q2.match!!.contains("bitahon"))
    val q3 = SearchQuery.build("lettre n°1234")
    check("Numéro", q3.number == 1234)
    val q4 = SearchQuery.build("prière pour l'enfant")
    check("Texte libre ET", q4.match == "priere* pour* enfant*" || q4.match == "priere* pour* enfant*")
    val q5 = SearchQuery.build("Famille")
    check("Expression exacte", q5.match!!.contains("\"chalom bayit\""))

    // Surlignage
    val body = la[1].body
    val r = Highlighter.findRanges(body, listOf("bitahon", "joie*"))
    val words = r.map { body.substring(it.first, it.last + 1) }
    check("Surligne Bita'hon et joie", words == listOf("Bita'hon", "joie"))
    val sn = Highlighter.snippet(la[0].body, SearchQuery.build("guérison").highlightTerms)
    check("Extrait surligné", sn.ranges.any { sn.text.substring(it.first, it.last + 1).startsWith("guérison") })

        }
}
