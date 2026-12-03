package com.example.ud06cp00_hrm.adapter

import android.view.View
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.ud06cp00_hrm.Pelicula
import com.example.ud06cp00_hrm.R
import com.example.ud06cp00_hrm.databinding.ItemPeliculaBinding


class PeliculaViewHolder(private val binding: ItemPeliculaBinding) : ViewHolder(binding.root) {
    fun render(
        pelicula: Pelicula,
        onClickListener: (Pelicula) -> Unit,
        onLongClickListener: (Pelicula, View) -> Unit,
    ) {
        binding.tvNombre.text = pelicula.nombre

        Glide.with(binding.imgPoster.context)
            .load(pelicula.imagen)
            .fitCenter()
            .placeholder(R.drawable.ic_persona_placeholder)
            .error(R.drawable.ic_persona_error)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(binding.imgPoster)
        binding.root.setOnClickListener {
            onClickListener(pelicula)
        }
        binding.root.setOnLongClickListener { view ->
            onLongClickListener(pelicula, view)
            true
        }
    }
}
