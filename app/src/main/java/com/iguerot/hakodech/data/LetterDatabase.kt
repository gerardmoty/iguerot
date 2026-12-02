package com.iguerot.hakodech.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteOpenHelper
import com.iguerot.hakodech.core.PageEntry
import com.iguerot.hakodech.core.ParsedLetter
import com.iguerot.hakodech.core.TextNorm

/** Lettre stockée localement (copie fidèle de la page source). */
data class Letter(
    val id: Long,             // page * 100000 + numéro : unique même pour les « Compléments »
    val number: Int,
    val page: Int,
    val numbered: Boolean,
    val heading: String,
    val subtitle: String,
    val date: String,
    val body: String,
    val fetchedAt: Long,
) {
    val sourceUrl get() = com.iguerot.hakodech.core.KoulamParser.pageUrl(page)
    val title get() = if (numbered) "Lettre n°$number" else heading
    val reference: String
        get() = subtitle.ifBlank {
            if (numbered) "Iguerot Kodesh — lettre n°$number (traduction française)" else "Iguerot Kodesh — Compléments : $heading"
        }

    companion object {
        fun idOf(page: Int, number: Int) = page * 100_000L + number
    }
}

class LetterDatabase(context: Context) : SQLiteOpenHelper(context, "iguerot.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE letters(
                id INTEGER PRIMARY KEY, number INTEGER NOT NULL, page INTEGER NOT NULL,
                numbered INTEGER NOT NULL, heading TEXT NOT NULL, subtitle TEXT NOT NULL,
                date TEXT NOT NULL, body TEXT NOT NULL, fetched_at INTEGER NOT NULL)"""
        )
        db.execSQL("CREATE INDEX idx_letters_number ON letters(number)")
        db.execSQL("CREATE INDEX idx_letters_page ON letters(page)")
        // Index plein texte sur le texte normalisé (sans accents) ; docid = letters.id
        db.execSQL("CREATE VIRTUAL TABLE letters_fts USING fts4(norm)")
        db.execSQL(
            """CREATE TABLE pages(page INTEGER PRIMARY KEY, first INTEGER, last INTEGER,
                label TEXT NOT NULL, fetched_at INTEGER NOT NULL DEFAULT 0, letter_count INTEGER NOT NULL DEFAULT 0)"""
        )
        db.execSQL("CREATE TABLE favorites(id INTEGER PRIMARY KEY, added_at INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE history(id INTEGER PRIMARY KEY, viewed_at INTEGER NOT NULL)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    // ------------------------------------------------------------ Sommaire

    fun savePageIndex(entries: List<PageEntry>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            for (e in entries) {
                val cv = ContentValues().apply {
                    put("page", e.page); put("label", e.label)
                    if (e.first != null) put("first", e.first) else putNull("first")
                    if (e.last != null) put("last", e.last) else putNull("last")
                }
                // Conserver fetched_at / letter_count si la page existe déjà,
                // sauf si sa plage a changé (nouvelles lettres ajoutées) : elle sera retéléchargée.
                db.rawQuery("SELECT last FROM pages WHERE page = ?", arrayOf(e.page.toString())).use { c ->
                    if (c.moveToFirst() && !c.isNull(0) && e.last != null && c.getInt(0) != e.last) cv.put("fetched_at", 0)
                }
                val updated = db.update("pages", cv, "page = ?", arrayOf(e.page.toString()))
                if (updated == 0) db.insert("pages", null, cv)
            }
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }

    fun pageEntries(): List<PageEntry> = readableDatabase.rawQuery(
        "SELECT page, first, last, label FROM pages ORDER BY page", null
    ).use { c ->
        buildList {
            while (c.moveToNext()) add(
                PageEntry(c.getInt(0), if (c.isNull(1)) null else c.getInt(1), if (c.isNull(2)) null else c.getInt(2), c.getString(3))
            )
        }
    }

    fun fetchedPages(): Set<Int> = readableDatabase.rawQuery(
        "SELECT page FROM pages WHERE fetched_at > 0", null
    ).use { c -> buildSet { while (c.moveToNext()) add(c.getInt(0)) } }

    fun pageForNumber(number: Int): Int? = readableDatabase.rawQuery(
        "SELECT page FROM pages WHERE first <= ? AND last >= ? ORDER BY page LIMIT 1",
        arrayOf(number.toString(), number.toString())
    ).use { c -> if (c.moveToFirst()) c.getInt(0) else null }

    // ------------------------------------------------------------ Lettres

    fun savePage(page: Int, letters: List<ParsedLetter>) {
        val now = System.currentTimeMillis()
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.execSQL("DELETE FROM letters_fts WHERE docid IN (SELECT id FROM letters WHERE page = ?)", arrayOf(page))
            db.delete("letters", "page = ?", arrayOf(page.toString()))
            val fts = db.compileStatement("INSERT INTO letters_fts(docid, norm) VALUES(?, ?)")
            for (l in letters) {
                val id = Letter.idOf(page, l.number)
                val cv = ContentValues().apply {
                    put("id", id); put("number", l.number); put("page", page)
                    put("numbered", if (l.numbered) 1 else 0); put("heading", l.heading)
                    put("subtitle", l.subtitle); put("date", l.date); put("body", l.body); put("fetched_at", now)
                }
                if (db.insertWithOnConflict("letters", null, cv, SQLiteDatabase.CONFLICT_REPLACE) == -1L) continue
                fts.clearBindings()
                fts.bindLong(1, id)
                fts.bindString(2, TextNorm.normalize("${l.heading} ${l.date} ${l.body}"))
                fts.executeInsert()
            }
            val cv = ContentValues().apply { put("fetched_at", now); put("letter_count", letters.size) }
            if (db.update("pages", cv, "page = ?", arrayOf(page.toString())) == 0) {
                cv.put("page", page); cv.put("label", "Page $page"); db.insert("pages", null, cv)
            }
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }

    private val COLS = "l.id, l.number, l.page, l.numbered, l.heading, l.subtitle, l.date, l.body, l.fetched_at"

    private fun Cursor.toLetter() = Letter(
        getLong(0), getInt(1), getInt(2), getInt(3) == 1, getString(4), getString(5), getString(6), getString(7), getLong(8)
    )

    private fun query(sql: String, args: Array<String>? = null): List<Letter> =
        readableDatabase.rawQuery(sql, args).use { c -> buildList { while (c.moveToNext()) add(c.toLetter()) } }

    fun letter(id: Long): Letter? = query("SELECT $COLS FROM letters l WHERE l.id = ?", arrayOf(id.toString())).firstOrNull()

    fun lettersOfPage(page: Int): List<Letter> =
        query("SELECT $COLS FROM letters l WHERE l.page = ? ORDER BY l.number", arrayOf(page.toString()))

    fun lettersByNumber(number: Int): List<Letter> =
        query("SELECT $COLS FROM letters l WHERE l.number = ? AND l.numbered = 1 ORDER BY l.page", arrayOf(number.toString()))

    fun randomLetter(): Letter? = query("SELECT $COLS FROM letters l ORDER BY RANDOM() LIMIT 1").firstOrNull()

    fun letterCount(): Int = readableDatabase.rawQuery("SELECT count(*) FROM letters", null)
        .use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }

    /** Recherche plein texte. Renvoie (résultats, nombre total) ; une expression invalide renvoie une liste vide. */
    fun search(match: String, limit: Int): Pair<List<Letter>, Int> = try {
        val total = readableDatabase.rawQuery("SELECT count(*) FROM letters_fts WHERE letters_fts MATCH ?", arrayOf(match))
            .use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
        val rows = query(
            "SELECT $COLS FROM letters_fts f JOIN letters l ON l.id = f.docid WHERE letters_fts MATCH ? ORDER BY l.page, l.number LIMIT $limit",
            arrayOf(match)
        )
        rows to total
    } catch (e: SQLiteException) {
        emptyList<Letter>() to 0
    }

    // ------------------------------------------------------------ Favoris & historique

    fun isFavorite(id: Long): Boolean = readableDatabase.rawQuery(
        "SELECT 1 FROM favorites WHERE id = ?", arrayOf(id.toString())
    ).use { it.moveToFirst() }

    fun setFavorite(id: Long, fav: Boolean) {
        if (fav) writableDatabase.insertWithOnConflict(
            "favorites", null, ContentValues().apply { put("id", id); put("added_at", System.currentTimeMillis()) },
            SQLiteDatabase.CONFLICT_REPLACE
        ) else writableDatabase.delete("favorites", "id = ?", arrayOf(id.toString()))
    }

    fun favorites(): List<Letter> =
        query("SELECT $COLS FROM favorites f JOIN letters l ON l.id = f.id ORDER BY f.added_at DESC")

    fun addHistory(id: Long) {
        val db = writableDatabase
        db.insertWithOnConflict(
            "history", null, ContentValues().apply { put("id", id); put("viewed_at", System.currentTimeMillis()) },
            SQLiteDatabase.CONFLICT_REPLACE
        )
        db.execSQL("DELETE FROM history WHERE id NOT IN (SELECT id FROM history ORDER BY viewed_at DESC LIMIT 300)")
    }

    fun history(): List<Pair<Letter, Long>> = readableDatabase.rawQuery(
        "SELECT $COLS, h.viewed_at FROM history h JOIN letters l ON l.id = h.id ORDER BY h.viewed_at DESC", null
    ).use { c -> buildList { while (c.moveToNext()) add(c.toLetter() to c.getLong(9)) } }

    fun clearHistory() { writableDatabase.delete("history", null, null) }
}
