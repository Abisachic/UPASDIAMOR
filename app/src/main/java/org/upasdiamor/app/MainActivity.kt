package org.upasdiamor.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.view.View
import android.widget.*
import org.json.JSONObject
import java.text.Normalizer
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var preferences: SharedPreferences

    private var bible: JSONObject? = null
    private var bibleError: String? = null
    private var pendingVerse: Int? = null

    private val books = listOf(
        "Génesis" to 50, "Éxodo" to 40, "Levítico" to 27,
        "Números" to 36, "Deuteronomio" to 34, "Josué" to 24,
        "Jueces" to 21, "Rut" to 4, "1 Samuel" to 31,
        "2 Samuel" to 24, "1 Reyes" to 22, "2 Reyes" to 25,
        "1 Crónicas" to 29, "2 Crónicas" to 36, "Esdras" to 10,
        "Nehemías" to 13, "Ester" to 10, "Job" to 42,
        "Salmos" to 150, "Proverbios" to 31, "Eclesiastés" to 12,
        "Cantares" to 8, "Isaías" to 66, "Jeremías" to 52,
        "Lamentaciones" to 5, "Ezequiel" to 48, "Daniel" to 12,
        "Oseas" to 14, "Joel" to 3, "Amós" to 9, "Abdías" to 1,
        "Jonás" to 4, "Miqueas" to 7, "Nahúm" to 3,
        "Habacuc" to 3, "Sofonías" to 3, "Hageo" to 2,
        "Zacarías" to 14, "Malaquías" to 4, "Mateo" to 28,
        "Marcos" to 16, "Lucas" to 24, "Juan" to 21,
        "Hechos" to 28, "Romanos" to 16, "1 Corintios" to 16,
        "2 Corintios" to 13, "Gálatas" to 6, "Efesios" to 6,
        "Filipenses" to 4, "Colosenses" to 4,
        "1 Tesalonicenses" to 5, "2 Tesalonicenses" to 3,
        "1 Timoteo" to 6, "2 Timoteo" to 4, "Tito" to 3,
        "Filemón" to 1, "Hebreos" to 13, "Santiago" to 5,
        "1 Pedro" to 5, "2 Pedro" to 3, "1 Juan" to 5,
        "2 Juan" to 1, "3 Juan" to 1, "Judas" to 1,
        "Apocalipsis" to 22
    )

    private fun isDark(): Boolean =
        preferences.getBoolean("dark_mode", false)

    private fun fontSize(): Int =
        preferences.getInt("font_size", 19).coerceIn(14, 30)

    private fun favorites(): MutableSet<String> =
        preferences.getStringSet("favorites", emptySet())
            ?.toMutableSet() ?: mutableSetOf()
            private fun notes(): JSONObject {
    return try {
        JSONObject(
            preferences.getString("personal_notes", "{}") ?: "{}"
        )
    } catch (e: Exception) {
        JSONObject()
    }
}

private fun saveNote(key: String, text: String) {
    val savedNotes = notes()

    if (text.isBlank()) {
        savedNotes.remove(key)
    } else {
        savedNotes.put(key, text.trim())
    }

    preferences.edit()
        .putString("personal_notes", savedNotes.toString())
        .apply()
}

private fun editNote(
    book: Int,
    chapter: Int,
    verse: Int
) {
    val key = "$book|$chapter|$verse"
    val currentNote = notes().optString(key, "")

    val input = EditText(this).apply {
        setText(currentNote)
        hint = "Escribe tu reflexión sobre este versículo..."
        textSize = 17f
        minLines = 4
        gravity = android.view.Gravity.TOP
    }

    val dialog = android.app.AlertDialog.Builder(this)
        .setTitle("📝 Nota personal")
        .setMessage(
            "${books[book].first} $chapter:$verse"
        )
        .setView(input)
        .setPositiveButton("Guardar") { _, _ ->
            saveNote(key, input.text.toString())
            Toast.makeText(
                this,
                "Nota guardada correctamente",
                Toast.LENGTH_SHORT
            ).show()

            showBible()
        }
        .setNegativeButton("Cancelar", null)

    if (currentNote.isNotEmpty()) {
        dialog.setNeutralButton("Eliminar nota") { _, _ ->
            saveNote(key, "")
            Toast.makeText(
                this,
                "Nota eliminada",
                Toast.LENGTH_SHORT
            ).show()

            showBible()
        }
    }

    dialog.show()
}

private fun markers(): JSONObject {
    return try {
        JSONObject(
            preferences.getString("bible_markers", "{}") ?: "{}"
        )
    } catch (e: Exception) {
        JSONObject()
    }
}

private fun saveMarker(
    key: String,
    category: String,
    title: String,
    description: String
) {
    val savedMarkers = markers()

    if (title.isBlank()) {
        savedMarkers.remove(key)
    } else {
        val marker = JSONObject().apply {
            put("category", category.trim())
            put("title", title.trim())
            put("description", description.trim())
        }

        savedMarkers.put(key, marker)
    }

    preferences.edit()
        .putString("bible_markers", savedMarkers.toString())
        .apply()
}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        preferences = getSharedPreferences(
            "UPASDIAMOR_BIBLIA",
            MODE_PRIVATE
        )

        loadBible()
        showHome()
    }
   
    private fun loadBible() {
        try {
            val json = assets.open("biblia_rv1909.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }

            bible = JSONObject(json)
            bibleError = null

        } catch (e: Exception) {
            bible = null
            bibleError = e.message ?: "Error desconocido"
        }
    }

    private fun normalize(text: String): String {
        return Normalizer.normalize(
            text.lowercase(Locale.ROOT),
            Normalizer.Form.NFD
        ).replace(Regex("\\p{Mn}+"), "")
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun makeLayout(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            setBackgroundColor(
                if (isDark()) 0xFF202124.toInt()
                else 0xFFF7F5EF.toInt()
            )
        }
    }

    private fun makeButton(
        textButton: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = textButton
            textSize = 15f
            isAllCaps = false
            setOnClickListener { action() }
        }
    }

    private fun makeText(
        textValue: String,
        size: Float
    ): TextView {
        return TextView(this).apply {
            text = textValue
            textSize = size
            setTextColor(
                if (isDark()) 0xFFFFFFFF.toInt()
                else 0xFF222222.toInt()
            )
        }
    }

    private fun showHome() {

        val layout = makeLayout()

        layout.addView(makeText("UPASDIAMOR", 30f))
        layout.addView(
            makeText("Tu biblioteca espiritual digital", 16f)
        )
layout.addView(makeButton("📝 Mis notas personales") {
    showNotes()
})
        val savedBook = preferences.getInt("book", 0)
            .coerceIn(0, books.size - 1)

        val savedChapter = preferences.getInt("chapter", 1)
            .coerceIn(1, books[savedBook].second)

        val hasRead = preferences.getBoolean("has_read", false)

        layout.addView(
            makeText(
                if (hasRead)
                    "Última lectura: ${books[savedBook].first} $savedChapter"
                else
                    "Todavía no tienes una lectura guardada.",
                16f
            )
        )

        layout.addView(makeButton("📖 Continuar leyendo") {
            showBible()
        })

        layout.addView(makeButton("📖 Biblia") {
            showBible()
        })

        layout.addView(makeButton("🔎 Buscar en toda la Biblia") {
            showSearch()
        })

        layout.addView(makeButton("⭐ Mis versículos favoritos") {
            showFavorites()
        })

        layout.addView(makeButton("📝 Escuela Sabática") {
            comingSoon()
        })

        layout.addView(makeButton("🎵 Himnario Loores al Rey") {
            comingSoon()
        })

        layout.addView(makeButton("📚 Biblioteca digital") {
            comingSoon()
        })

        layout.addView(makeButton("＋ Importar documento") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
            }
            startActivityForResult(intent, 100)
        })

        status = makeText("UPASDIAMOR 1.6 - En desarrollo", 14f)
        layout.addView(status)

        setContentView(ScrollView(this).apply {
            addView(layout)
        })
    }

    private fun showSearch() {

        val layout = makeLayout()

        layout.addView(makeText("🔎 BUSCADOR BÍBLICO", 24f))
        layout.addView(makeText(
            "Busca palabras, frases o referencias bíblicas.",
            16f
        ))

        val input = EditText(this).apply {
            hint = "Ejemplo: amor, santuario o Juan 3:16"
            textSize = 17f
            setSingleLine(true)
        }

        layout.addView(input)

        val results = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val scroll = ScrollView(this)
        scroll.addView(results)

        layout.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        layout.addView(makeButton("🔍 Buscar") {

            val query = input.text.toString().trim()

            results.removeAllViews()

            if (query.isEmpty()) {
                results.addView(makeText(
                    "Escribe una palabra, frase o referencia.",
                    16f
                ))
                return@makeButton
            }

            val referencePattern =
                Regex("^(.+?)\\s+(\\d+)(?::(\\d+))?$")

            val reference = referencePattern.matchEntire(query)

            if (reference != null) {

                val bookQuery = normalize(
                    reference.groupValues[1].trim()
                )

                val chapter = reference.groupValues[2].toIntOrNull()
                val verse = reference.groupValues[3]
                    .takeIf { it.isNotEmpty() }
                    ?.toIntOrNull()

                val bookPosition = books.indexOfFirst {
                    normalize(it.first) == bookQuery
                }

                if (bookPosition >= 0 && chapter != null &&
                    chapter in 1..books[bookPosition].second
                ) {

                    val chapterObject = bible
                        ?.optJSONObject(books[bookPosition].first)
                        ?.optJSONObject(chapter.toString())

                    if (chapterObject != null) {

                        if (verse != null) {

                            val text = chapterObject.optString(
                                verse.toString(), ""
                            )

                            if (text.isNotEmpty()) {

                                results.addView(makeText(
                                    "Referencia encontrada:",
                                    18f
                                ))

                                results.addView(makeButton(
                                    "${books[bookPosition].first} " +
                                    "$chapter:$verse\n$text"
                                ) {
                                    openPassage(
                                        bookPosition, chapter, verse
                                    )
                                })

                            } else {
                                results.addView(makeText(
                                    "No se encontró ese versículo.",
                                    17f
                                ))
                            }

                        } else {

                            results.addView(makeText(
                                "Capítulo encontrado:",
                                18f
                            ))

                            results.addView(makeButton(
                                "${books[bookPosition].first} $chapter"
                            ) {
                                openPassage(
                                    bookPosition, chapter, null
                                )
                            })
                        }

                    } else {
                        results.addView(makeText(
                            "No se encontró el capítulo.",
                            17f
                        ))
                    }

                } else {
                    results.addView(makeText(
                        "No se reconoció el libro o capítulo.",
                        17f
                    ))
                }

            } else {

                val searchText = normalize(query)
             var count = 0

                for (bookPosition in books.indices) {

                   

                    val bookName = books[bookPosition].first
                    val bookObject = bible?.optJSONObject(bookName)
                        ?: continue

                    for (chapter in 1..books[bookPosition].second) {

                        

                        val chapterObject = bookObject
                            .optJSONObject(chapter.toString())
                            ?: continue

                        val verses = chapterObject.keys().asSequence()
                            .toList()
                            .sortedBy {
                                it.toIntOrNull() ?: Int.MAX_VALUE
                            }

                        for (verse in verses) {

                            

                            val text = chapterObject.optString(verse)
                            val normalizedVerse = normalize(text)

                            if (normalizedVerse.contains(searchText)) {

                                count++

                                val verseNumber =
                                    verse.toIntOrNull() ?: continue

                                results.addView(makeButton(
                                    "${books[bookPosition].first} " +
                                    "$chapter:$verseNumber\n$text"
                                ) {
                                    openPassage(
                                        bookPosition,
                                        chapter,
                                        verseNumber
                                    )
                                })
                            }
                        }
                    }
                }

                if (count == 0) {
    results.addView(makeText(
        "No se encontraron resultados.",
        17f
    ))
} else {
    results.addView(makeText(
        "Total de resultados encontrados: $count",
        16f
    ))
}
            }
        })

        layout.addView(makeButton("Volver al inicio") {
            showHome()
        })

        setContentView(layout)
    }

    private fun openPassage(
        book: Int,
        chapter: Int,
        verse: Int?
    ) {
        preferences.edit()
            .putInt("book", book)
            .putInt("chapter", chapter)
            .putBoolean("has_read", true)
            .apply()

        pendingVerse = verse
        showBible()
    }

    private fun showBible() {

        val layout = makeLayout()

        layout.addView(makeText("📖 SANTA BIBLIA", 25f))
        layout.addView(makeText("Reina-Valera 1909", 17f))

        val savedBook = preferences.getInt("book", 0)
            .coerceIn(0, books.size - 1)

        val savedChapter = preferences.getInt("chapter", 1)
            .coerceIn(1, books[savedBook].second)

        val bookSpinner = Spinner(this)

        bookSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            books.map { it.first }
        )

        bookSpinner.setSelection(savedBook)
        layout.addView(bookSpinner)

        val chapterSpinner = Spinner(this)
        layout.addView(chapterSpinner)

        fun updateChapters(book: Int, chapter: Int) {
            val total = books[book].second

            chapterSpinner.adapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                (1..total).map { "Capítulo $it" }
            )

            chapterSpinner.setSelection(
                (chapter - 1).coerceIn(0, total - 1)
            )
        }

        updateChapters(savedBook, savedChapter)

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        controls.addView(makeButton("A−") {
            val newSize = (fontSize() - 2).coerceAtLeast(14)
            preferences.edit().putInt("font_size", newSize).apply()
            showBible()
        }, LinearLayout.LayoutParams(0, -2, 1f))

        controls.addView(makeButton("A+") {
            val newSize = (fontSize() + 2).coerceAtMost(30)
            preferences.edit().putInt("font_size", newSize).apply()
            showBible()
        }, LinearLayout.LayoutParams(0, -2, 1f))

        controls.addView(makeButton(
            if (isDark()) "☀ Claro" else "🌙 Oscuro"
        ) {
            preferences.edit()
                .putBoolean("dark_mode", !isDark())
                .apply()
            showBible()
        }, LinearLayout.LayoutParams(0, -2, 1f))

        layout.addView(controls)

        layout.addView(makeButton("🔎 Buscar en la Biblia") {
            showSearch()
        })

        val reading = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(12), dp(10), dp(12))
            setBackgroundColor(
                if (isDark()) 0xFF303134.toInt()
                else 0xFFFFFFFF.toInt()
            )
        }

        val readingScroll = ScrollView(this)
        readingScroll.addView(reading)

        layout.addView(
            readingScroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        fun displayChapter(bookPosition: Int, chapter: Int) {

            reading.removeAllViews()

            val bookName = books[bookPosition].first

            val chapterObject = bible
                ?.optJSONObject(bookName)
                ?.optJSONObject(chapter.toString())

            if (chapterObject == null) {
                reading.addView(
                    makeText("No se pudo encontrar este capítulo.", 18f)
                )
                return
            }

            reading.addView(
                makeText("$bookName $chapter", 23f)
            )

            reading.addView(
                makeText("REINA-VALERA 1909", 14f)
            )

            reading.addView(View(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    -1, dp(12)
                )
            })

            val verses = chapterObject.keys().asSequence()
                .toList()
                .sortedBy { it.toIntOrNull() ?: Int.MAX_VALUE }

            val savedFavorites = favorites()

            for (verse in verses) {

                val key = "$bookPosition|$chapter|$verse"
                val isFavorite = savedFavorites.contains(key)

                val verseView = TextView(this).apply {
                    text = "$verse  ${chapterObject.optString(verse)}"
                    textSize = fontSize().toFloat()
                    setTextColor(
                        if (isDark()) 0xFFFFFFFF.toInt()
                        else 0xFF222222.toInt()
                    )
                    setPadding(dp(8), dp(10), dp(8), dp(10))

                    if (isFavorite) {
                        setBackgroundColor(
                            if (isDark()) 0xFF665522.toInt()
                            else 0xFFFFF0B3.toInt()
                        )
                    }

                    setOnClickListener {
                        val current = favorites()

                        if (current.contains(key)) {
                            current.remove(key)
                            Toast.makeText(
                                this@MainActivity,
                                "Versículo eliminado de favoritos",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            current.add(key)
                            Toast.makeText(
                                this@MainActivity,
                                "⭐ Versículo guardado en favoritos",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        preferences.edit()
                            .putStringSet("favorites", current)
                            .apply()

                        displayChapter(bookPosition, chapter)
                    }

                    setOnLongClickListener {
                        val verseNumber = verse.toIntOrNull()

                        if (verseNumber != null) {
                            editNote(bookPosition, chapter, verseNumber)
                        }

                        true
                    }
                }

                reading.addView(verseView)

                val target = pendingVerse
                if (target != null && verse.toIntOrNull() == target) {
                    verseView.post {
                        readingScroll.smoothScrollTo(
                            0, verseView.top
                        )
                    }
                    pendingVerse = null
                }
            }

            readingScroll.post {
                if (pendingVerse == null) {
                    readingScroll.scrollTo(0, 0)
                }
            }
        }

        fun saveReading() {
            val book = bookSpinner.selectedItemPosition
            val chapter = chapterSpinner.selectedItemPosition + 1

            if (book < 0 || chapter < 1) return

            preferences.edit()
                .putInt("book", book)
                .putInt("chapter", chapter)
                .putInt("version", 0)
                .putBoolean("has_read", true)
                .apply()

            displayChapter(book, chapter)
        }

        displayChapter(savedBook, savedChapter)

        var lastBookPosition = savedBook

        bookSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onNothingSelected(parent: AdapterView<*>?) {}

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    if (position != lastBookPosition) {
                        lastBookPosition = position
                        updateChapters(position, 1)
                    }
                    saveReading()
                }
            }

        chapterSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onNothingSelected(parent: AdapterView<*>?) {}

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    saveReading()
                }
            }

        if (bible == null) {
            reading.addView(
                makeText(
                    "Error al cargar la Biblia: ${bibleError ?: "desconocido"}",
                    16f
                )
            )
        }

        layout.addView(makeButton("⭐ Ver mis favoritos") {
            showFavorites()
        })

        layout.addView(makeButton("Volver al inicio") {
            showHome()
        })

        setContentView(layout)
    }

    private fun showFavorites() {

        val layout = makeLayout()

        layout.addView(makeText("⭐ MIS VERSÍCULOS FAVORITOS", 23f))

        val list = favorites().sorted()

        if (list.isEmpty()) {
            layout.addView(
                makeText(
                    "Todavía no tienes versículos favoritos.\n\n" +
                    "Para guardar uno, abre la Biblia y toca el versículo.",
                    17f
                )
            )
        } else {

            for (item in list) {

                val parts = item.split("|")

                if (parts.size != 3) continue

                val book = parts[0].toIntOrNull() ?: continue
                val chapter = parts[1].toIntOrNull() ?: continue
                val verse = parts[2].toIntOrNull() ?: continue

                if (book !in books.indices) continue

                val chapterObject = bible
                    ?.optJSONObject(books[book].first)
                    ?.optJSONObject(chapter.toString())

                val verseText = chapterObject?.optString(
                    verse.toString(), "Texto no disponible"
                ) ?: "Texto no disponible"

                val button = makeButton(
                    "${books[book].first} $chapter:$verse\n$verseText"
                ) {
                    preferences.edit()
                        .putInt("book", book)
                        .putInt("chapter", chapter)
                        .putBoolean("has_read", true)
                        .apply()

                    pendingVerse = verse
                    showBible()
                }

                layout.addView(button)
            }
        }

        layout.addView(makeButton("Volver al inicio") {
            showHome()
        })

        setContentView(ScrollView(this).apply {
            addView(layout)
        })
    }
private fun showNotes() {

    val layout = makeLayout()

    layout.addView(
        makeText("📝 MIS NOTAS PERSONALES", 23f)
    )

    layout.addView(
        makeText(
            "Tus reflexiones y apuntes bíblicos guardados.",
            16f
        )
    )

    val savedNotes = notes()
    val keys = savedNotes.keys().asSequence().toList().sorted()

    if (keys.isEmpty()) {

        layout.addView(
            makeText(
                "Todavía no tienes notas.\n\n" +
                "Abre la Biblia y mantén presionado un versículo " +
                "para escribir tu primera reflexión.",
                17f
            )
        )

    } else {

        for (key in keys) {

            val parts = key.split("|")

            if (parts.size != 3) continue

            val book = parts[0].toIntOrNull() ?: continue
            val chapter = parts[1].toIntOrNull() ?: continue
            val verse = parts[2].toIntOrNull() ?: continue

            if (book !in books.indices) continue

            val noteText = savedNotes.optString(key)

            val button = makeButton(
                "📖 ${books[book].first} $chapter:$verse\n\n" +
                noteText
            ) {
                preferences.edit()
                    .putInt("book", book)
                    .putInt("chapter", chapter)
                    .putBoolean("has_read", true)
                    .apply()

                pendingVerse = verse
                showBible()
            }

            button.setOnLongClickListener {
                editNote(book, chapter, verse)
                true
            }

            layout.addView(button)
        }
    }

    layout.addView(makeButton("Volver al inicio") {
        showHome()
    })

    setContentView(
        ScrollView(this).apply {
            addView(layout)
        }
    )
}
    private fun comingSoon() {
        Toast.makeText(
            this,
            "Este módulo se incorporará próximamente.",
            Toast.LENGTH_SHORT
        ).show()
    }

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val uri: Uri? = data?.data

            status.text =
                "Documento seleccionado: ${uri?.lastPathSegment ?: "sin nombre"}"
        }
    }
}
