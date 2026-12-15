package org.upasdiamor.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.view.View
import android.widget.*
import org.json.JSONObject

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var preferences: SharedPreferences

    private var bible: JSONObject? = null
    private var bibleError: String? = null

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

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun makeLayout(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            setBackgroundColor(0xFFF7F5EF.toInt())
        }
    }

    private fun makeButton(
        textButton: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = textButton
            textSize = 17f
            isAllCaps = false
            setOnClickListener { action() }
        }
    }

    private fun showHome() {

        val layout = makeLayout()

        layout.addView(TextView(this).apply {
            text = "UPASDIAMOR"
            textSize = 30f
            setPadding(0, dp(12), 0, dp(4))
        })

        layout.addView(TextView(this).apply {
            text = "Tu biblioteca espiritual digital"
            textSize = 16f
            setPadding(0, 0, 0, dp(20))
        })

        val savedBook = preferences.getInt("book", 0)
            .coerceIn(0, books.size - 1)

        val savedChapter = preferences.getInt("chapter", 1)
            .coerceIn(1, books[savedBook].second)

        val hasRead = preferences.getBoolean("has_read", false)

        layout.addView(TextView(this).apply {
            text = if (hasRead) {
                "Última lectura: ${books[savedBook].first} $savedChapter"
            } else {
                "Todavía no tienes una lectura guardada."
            }
            textSize = 16f
            setPadding(0, dp(8), 0, dp(8))
        })

        layout.addView(makeButton("📖  Continuar leyendo") {
            showBible()
        })

        layout.addView(makeButton("📖  Biblia") {
            showBible()
        })

        layout.addView(makeButton("📝  Escuela Sabática") {
            comingSoon()
        })

        layout.addView(makeButton("🎵  Himnario Loores al Rey") {
            comingSoon()
        })

        layout.addView(makeButton("📚  Biblioteca digital") {
            comingSoon()
        })

        layout.addView(makeButton("＋  Importar documento") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
            }
            startActivityForResult(intent, 100)
        })

        status = TextView(this).apply {
            text = "UPASDIAMOR 1.2 - Lector bíblico"
            textSize = 14f
            setPadding(0, dp(20), 0, 0)
        }

        layout.addView(status)

        setContentView(ScrollView(this).apply {
            addView(layout)
        })
    }

    private fun showBible() {

        val layout = makeLayout()

        layout.addView(TextView(this).apply {
            text = "📖 SANTA BIBLIA"
            textSize = 25f
            setPadding(0, dp(10), 0, dp(15))
        })

        layout.addView(TextView(this).apply {
            text = "Versión bíblica"
            textSize = 16f
        })

        layout.addView(TextView(this).apply {
            text = "Reina-Valera 1909"
            textSize = 18f
            setPadding(0, dp(8), 0, dp(12))
        })

        layout.addView(TextView(this).apply {
            text = "Libro bíblico"
            textSize = 16f
        })

        val bookSpinner = Spinner(this)

        bookSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            books.map { it.first }
        )

        val savedBook = preferences.getInt("book", 0)
            .coerceIn(0, books.size - 1)

        bookSpinner.setSelection(savedBook)
        layout.addView(bookSpinner)

        layout.addView(TextView(this).apply {
            text = "Capítulo"
            textSize = 16f
        })

        val chapterSpinner = Spinner(this)
        layout.addView(chapterSpinner)

        val savedChapter = preferences.getInt("chapter", 1)
            .coerceIn(1, books[savedBook].second)

        fun updateChapters(bookPosition: Int, chapter: Int) {

            val total = books[bookPosition].second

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

        val reading = TextView(this).apply {
            textSize = 19f
            setTextColor(0xFF222222.toInt())
            setPadding(dp(14), dp(18), dp(14), dp(18))
            setBackgroundColor(0xFFFFFFFF.toInt())
        }

        val readingScroll = ScrollView(this)
        readingScroll.addView(reading)

        layout.addView(
            readingScroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        fun displayChapter(bookPosition: Int, chapter: Int) {

            val bookName = books[bookPosition].first

            val bookObject = bible?.optJSONObject(bookName)

            val chapterObject = bookObject?.optJSONObject(
                chapter.toString()
            )

            if (chapterObject == null) {
                reading.text = """
                    No se pudo encontrar este capítulo.

                    Libro: $bookName
                    Capítulo: $chapter

                    Comprueba que el archivo bíblico contiene este pasaje.
                """.trimIndent()
                return
            }

            val verses = chapterObject.keys().asSequence()
                .toList()
                .sortedBy { it.toIntOrNull() ?: Int.MAX_VALUE }

            val text = StringBuilder()

            text.append("REINA-VALERA 1909\n\n")
            text.append("$bookName $chapter\n\n")

            for (verse in verses) {
                val verseText = chapterObject.optString(verse)

                text.append(verse)
                text.append("  ")
                text.append(verseText)
                text.append("\n\n")
            }

            reading.text = text.toString()

            readingScroll.post {
                readingScroll.scrollTo(0, 0)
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

        // Mostrar primero la última lectura guardada.
        displayChapter(savedBook, savedChapter)

        // Evitar que la selección inicial reinicie el capítulo.
        var lastBookPosition = savedBook

        bookSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {}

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

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {}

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
            reading.text = """
                No se pudo cargar la Biblia.

                Error:
                ${bibleError ?: "Desconocido"}

                Comprueba que biblia_rv1909.json esté dentro de assets.
            """.trimIndent()
        }

        layout.addView(makeButton("Volver al inicio") {
            showHome()
        })

        setContentView(layout)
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
