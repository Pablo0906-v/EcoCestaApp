package com.pablo.ecoapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SignUpActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        val etNombre = findViewById<EditText>(R.id.etNombre)
        val btnRegistrar = findViewById<Button>(R.id.btnRegistrar)

        btnRegistrar.setOnClickListener {
            val nombre = etNombre.text.toString()

            if (nombre.isNotEmpty()) {
                // Guardamos el nombre para saludarlo en el Home
                val prefer = getSharedPreferences("EcoCestaDB", Context.MODE_PRIVATE)
                val editor = prefer.edit()
                editor.putString("usuario_nombre", nombre)
                editor.apply()

                // Ir al Home
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Escribe tu nombre para continuar", Toast.LENGTH_SHORT).show()
            }
        }
    }
}