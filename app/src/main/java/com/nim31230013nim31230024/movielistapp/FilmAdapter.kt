package com.nim31230013nim31230024.movielistapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.toolbox.ImageLoader
import com.android.volley.toolbox.NetworkImageView

class FilmAdapter(val listFilm: List<Film>, val imageLoader: ImageLoader) :
    RecyclerView.Adapter<FilmAdapter.FilmViewHolder>() {

    class FilmViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgPoster = itemView.findViewById<NetworkImageView>(R.id.imgPoster)
        val tvTitle = itemView.findViewById<TextView>(R.id.tvTitle)
        val tvYear = itemView.findViewById<TextView>(R.id.tvYear)
        val tvRating = itemView.findViewById<TextView>(R.id.tvRating)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_film, parent, false)
        return FilmViewHolder(view)
    }

    override fun getItemCount(): Int {
        return listFilm.size
    }

    override fun onBindViewHolder(holder: FilmViewHolder, position: Int) {
        val film = listFilm[position]
        holder.tvTitle.text = film.title
        holder.tvYear.text = "Release year: ${film.year}"
        holder.tvRating.text = "Rating: ${film.rating}"
        holder.imgPoster.setDefaultImageResId(android.R.drawable.ic_menu_gallery)
        holder.imgPoster.setErrorImageResId(android.R.drawable.ic_menu_report_image)
        holder.imgPoster.setImageUrl(film.posterUrl, imageLoader)
    }
}