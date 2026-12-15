package org.upasdiamor.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.widget.*

class MainActivity : Activity() {
    private lateinit var status: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (20 * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        layout.addView(TextView(this).apply {
            text = "UPASDIAMOR"; textSize = 30f; setPadding(0, 12, 0, 4)
        })
        layout.addView(TextView(this).apply {
            text = "Tu biblioteca espiritual digital"; textSize = 16f
            setPadding(0, 0, 0, 20)
        })
        listOf("📖  Biblia", "📝  Escuela Sabática", "🎵  Himnario", "📚  Biblioteca digital").forEach { label ->
            layout.addView(Button(this).apply {
                text = label; textSize = 18f
                setOnClickListener {
                    Toast.makeText(this@MainActivity, "Esta sección se incorporará progresivamente.", Toast.LENGTH_SHORT).show()
                }
            })
        }
        layout.addView(Button(this).apply {
            text = "＋  Importar documento"
            setOnClickListener {
                val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE); type = "*/*"
                }
                startActivityForResult(i, 100)
            }
        })
        status = TextView(this).apply {
            text = "Versión inicial: módulos en desarrollo."; textSize = 14f
            setPadding(0, 16, 0, 0)
        }
        layout.addView(status)
        setContentView(ScrollView(this).apply { addView(layout) })
    }
    @Deprecated("Deprecated in Android")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            val uri: Uri? = data?.data
            status.text = "Documento seleccionado: ${uri?.lastPathSegment ?: "sin nombre"}"
        }
    }
}
