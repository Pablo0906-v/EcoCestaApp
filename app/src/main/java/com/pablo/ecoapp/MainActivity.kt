package com.pablo.ecoapp

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.ai.client.generativeai.GenerativeModel
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val CAMERA_REQUEST_CODE = 100
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    // Configuración de Gemini con tu API KEY
    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = "AIzaSyAeWpCQXGLnwY9a3JZW5nvwxEY-TdYDDbg"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnEscanear = findViewById<Button>(R.id.btnEscanear)
        val btnManual = findViewById<Button>(R.id.btnManual)
        val tvTituloHome = findViewById<TextView>(R.id.tvTituloHome)

        // Recuperar nombre del usuario para el saludo
        val sharedPref = getSharedPreferences("EcoCestaLogin", Context.MODE_PRIVATE)
        val nombre = sharedPref.getString("USER_NAME", "Usuario")
        tvTituloHome.text = "¡Hola, $nombre!"

        btnEscanear.setOnClickListener {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            startActivityForResult(intent, CAMERA_REQUEST_CODE)
        }

        btnManual.setOnClickListener {
            // Esto lo haremos en el siguiente paso
            Toast.makeText(this, "Entrada manual próximamente", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == CAMERA_REQUEST_CODE && resultCode == RESULT_OK) {
            val imageBitmap = data?.extras?.get("data") as Bitmap
            leerTextoDelTicket(imageBitmap)
        }
    }

    private fun leerTextoDelTicket(bitmap: Bitmap) {
        val image = InputImage.fromBitmap(bitmap, 0)
        Toast.makeText(this, "Leyendo ticket...", Toast.LENGTH_SHORT).show()

        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                if (visionText.text.isNotEmpty()) {
                    enviarTextoAGemini(visionText.text)
                } else {
                    Toast.makeText(this, "No se detectó texto en la imagen", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error OCR: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun enviarTextoAGemini(textoSucio: String) {
        val prompt = """
            Analiza este texto extraído de un ticket de supermercado:
            '$textoSucio'
            
            Extrae solo los productos y sus cantidades. 
            Preséntalos en una lista limpia, un producto por línea, usa emojis de comida.
            No añadidas comentarios extras, solo la lista.
        """.trimIndent()

        MainScope().launch {
            try {
                val response = generativeModel.generateContent(prompt)
                val resultado = response.text ?: "No pude entender el ticket."
                mostrarDialogoConfirmacion(resultado)
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Error IA: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun mostrarDialogoConfirmacion(datos: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Productos Detectados")
        builder.setMessage(datos)
        builder.setPositiveButton("Añadir a Despensa") { dialog, _ ->
            Toast.makeText(this, "¡Guardado con éxito!", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }
        builder.setNegativeButton("Cancelar") { dialog, _ -> dialog.dismiss() }
        builder.show()
    }
}