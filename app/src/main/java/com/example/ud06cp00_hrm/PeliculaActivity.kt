package com.example.ud06cp00_hrm

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ud06cp00_hrm.adapter.PeliculaAdapter
import com.example.ud06cp00_hrm.databinding.ActivityPeliculaBinding


class PeliculaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPeliculaBinding
    private lateinit var layoutManager: LinearLayoutManager
    private lateinit var adapter: PeliculaAdapter
    private var listaPeliculas: List<Pelicula> = emptyList()

    private val editarNombreLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            if (data != null) {
                val id = data.getLongExtra(EditarNombrePeliculaActivity.EXTRA_ID_PELICULA, -1L)
                val nuevoNombre = data
                    .getStringExtra(EditarNombrePeliculaActivity.EXTRA_NUEVO_NOMBRE)
                    .orEmpty()
                    .trim()
                val pelicula = listaPeliculas.firstOrNull { it.id == id }
                if (pelicula != null && nuevoNombre.isNotEmpty()) {
                    actualizarPelicula(pelicula.copy(nombre = nuevoNombre))
                    Toast.makeText(
                        this,
                        R.string.pelicula_nombre_actualizado,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPeliculaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setSupportActionBar(binding.toolbar)
        binding.swipeRefresh.setOnRefreshListener { recargarLista() }
        listaPeliculas = PeliculaProvider.listaCarga.toList()
        layoutManager = LinearLayoutManager(this)
        binding.rvPeliculas.layoutManager = layoutManager
        binding.rvPeliculas.setHasFixedSize(true)
        binding.rvPeliculas.itemAnimator = DefaultItemAnimator()
        adapter = PeliculaAdapter(
            onClickListener = { pelicula -> onItemSelected(pelicula) },
            onLongClickListener = { pelicula, view -> mostrarMenuContextual(pelicula, view) },
        )
        binding.rvPeliculas.adapter = adapter
        adapter.submitList(listaPeliculas)
    }

    /**
     * Abre la pantalla de detalle con toda la información de la película.
     */
    private fun onItemSelected(pelicula: Pelicula) {
        val intent = Intent(this, DetallePeliculaActivity::class.java)
            .putExtra(DetallePeliculaActivity.EXTRA_PELICULA, pelicula)
        startActivity(intent)
    }

    /**
     * Muestra el menú contextual de una película al mantenerla pulsada.
     */
    private fun mostrarMenuContextual(pelicula: Pelicula, ancla: View) {
        val popupMenu = PopupMenu(this, ancla)
        popupMenu.menuInflater.inflate(R.menu.menu_pelicula_contextual, popupMenu.menu)
        popupMenu.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_editar_nombre -> {
                    abrirEdicionNombre(pelicula)
                    true
                }
                R.id.action_eliminar -> {
                    confirmarEliminarPelicula(pelicula)
                    true
                }
                else -> false
            }
        }
        popupMenu.show()
    }

    /**
     * Abre la pantalla para editar el nombre y recoge el resultado.
     */
    private fun abrirEdicionNombre(pelicula: Pelicula) {
        val intent = Intent(this, EditarNombrePeliculaActivity::class.java)
            .putExtra(EditarNombrePeliculaActivity.EXTRA_ID_PELICULA, pelicula.id)
            .putExtra(EditarNombrePeliculaActivity.EXTRA_NOMBRE_ACTUAL, pelicula.nombre)
        editarNombreLauncher.launch(intent)
    }

    private fun confirmarEliminarPelicula(pelicula: Pelicula) {
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_eliminar_titulo)
            .setMessage(getString(R.string.dialog_eliminar_mensaje, pelicula.nombre))
            .setPositiveButton(R.string.accion_eliminar) { _, _ -> eliminarPelicula(pelicula) }
            .setNegativeButton(R.string.accion_cancelar, null)
            .show()
    }

    private fun eliminarPelicula(pelicula: Pelicula) {
        PeliculaProvider.listaCarga.removeAll { it.id == pelicula.id }
        listaPeliculas = PeliculaProvider.listaCarga.toList()
        adapter.submitList(listaPeliculas)
        Toast.makeText(this, R.string.pelicula_eliminada, Toast.LENGTH_SHORT).show()
    }

    private fun actualizarPelicula(peliculaActualizada: Pelicula) {
        val indice = PeliculaProvider.listaCarga.indexOfFirst { it.id == peliculaActualizada.id }
        if (indice != -1) {
            PeliculaProvider.listaCarga[indice] = peliculaActualizada
        }
        listaPeliculas = PeliculaProvider.listaCarga.toList()
        adapter.submitList(listaPeliculas)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_peliculas, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_recargar -> {
                recargarLista()
                true
            }
            R.id.action_limpiar -> {
                confirmarLimpiarLista()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    /**
     * Vuelve a cargar todas las películas originales.
     */
    private fun recargarLista() {
        PeliculaProvider.recargarPeliculas()
        listaPeliculas = PeliculaProvider.listaCarga.toList()
        adapter.submitList(listaPeliculas)
        binding.swipeRefresh.isRefreshing = false
        Toast.makeText(this, R.string.lista_recargada, Toast.LENGTH_SHORT).show()
    }

    private fun confirmarLimpiarLista() {
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_limpiar_titulo)
            .setMessage(R.string.dialog_limpiar_mensaje)
            .setPositiveButton(R.string.accion_limpiar) { _, _ -> limpiarLista() }
            .setNegativeButton(R.string.accion_cancelar, null)
            .show()
    }

    private fun limpiarLista() {
        PeliculaProvider.limpiarPeliculas()
        listaPeliculas = emptyList()
        adapter.submitList(listaPeliculas)
        binding.swipeRefresh.isRefreshing = false
        Toast.makeText(this, R.string.lista_limpiada, Toast.LENGTH_SHORT).show()
    }

    private fun addPelicula() {
        val nuevaPelicula = Pelicula(
            id = (listaPeliculas.maxOfOrNull { it.id } ?: 0L) + 1,
            nombre = "Nueva Película ${listaPeliculas.size + 1}",
            descripcion = "Desconocida",
            imagen = R.drawable.la_vida_es_bella,
            duracion = 0,
            fecha = 2026,
            nacionalidad = "Desconocida",
        )
        listaPeliculas = listaPeliculas + nuevaPelicula
        adapter.submitList(listaPeliculas) {
            layoutManager.scrollToPosition(listaPeliculas.size - 1)
        }
    }
}
