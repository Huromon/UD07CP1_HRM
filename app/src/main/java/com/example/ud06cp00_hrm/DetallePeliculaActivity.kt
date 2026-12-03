package com.example.ud06cp00_hrm

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.ud06cp00_hrm.databinding.ActivityDetallePeliculaBinding


class DetallePeliculaActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_PELICULA = "extra_pelicula"
    }

    private lateinit var binding: ActivityDetallePeliculaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetallePeliculaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        @Suppress("DEPRECATION")
        val pelicula = intent.getSerializableExtra(EXTRA_PELICULA) as? Pelicula
        if (pelicula == null) {
            Toast.makeText(this, R.string.error_pelicula_no_encontrada, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.tvNombre.text = pelicula.nombre
        binding.tvDescripcion.text = pelicula.descripcion
        binding.tvDuracion.text = getString(R.string.detalle_duracion, pelicula.duracion)
        binding.tvFecha.text = getString(R.string.detalle_fecha, pelicula.fecha)
        binding.tvNacionalidad.text = getString(R.string.detalle_nacionalidad, pelicula.nacionalidad)

        Glide.with(this)
            .load(pelicula.imagen)
            .fitCenter()
            .placeholder(R.drawable.ic_persona_placeholder)
            .error(R.drawable.ic_persona_error)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(binding.imgPoster)

        binding.btnVolver.setOnClickListener { finish() }
    }
}
