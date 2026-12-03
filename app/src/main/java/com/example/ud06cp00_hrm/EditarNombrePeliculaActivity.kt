package com.example.ud06cp00_hrm

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.ud06cp00_hrm.databinding.ActivityEditarNombrePeliculaBinding


class EditarNombrePeliculaActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_ID_PELICULA = "extra_id_pelicula"
        const val EXTRA_NOMBRE_ACTUAL = "extra_nombre_actual"
        const val EXTRA_NUEVO_NOMBRE = "extra_nuevo_nombre"
    }

    private lateinit var binding: ActivityEditarNombrePeliculaBinding
    private var idPelicula: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEditarNombrePeliculaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        idPelicula = intent.getLongExtra(EXTRA_ID_PELICULA, -1L)
        val nombreActual = intent.getStringExtra(EXTRA_NOMBRE_ACTUAL).orEmpty()
        binding.etNombre.setText(nombreActual)
        binding.etNombre.setSelection(nombreActual.length)
        binding.etNombre.requestFocus()

        binding.btnGuardar.setOnClickListener { guardarNombre() }
        binding.btnCancelar.setOnClickListener { finish() }
    }

    private fun guardarNombre() {
        val nuevoNombre = binding.etNombre.text.toString().trim()
        if (nuevoNombre.isEmpty()) {
            binding.etNombre.error = getString(R.string.error_nombre_vacio)
            return
        }

        val resultado = Intent()
            .putExtra(EXTRA_ID_PELICULA, idPelicula)
            .putExtra(EXTRA_NUEVO_NOMBRE, nuevoNombre)
        setResult(RESULT_OK, resultado)
        finish()
    }
}
