package com.example.volleydemo.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.volleydemo.R
import com.example.volleydemo.model.MovieItem

class MovieAdapter(
    private var movies: List<MovieItem> = emptyList(),
    private val onItemClick: (MovieItem) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    fun updateMovies(newMovies: List<MovieItem>) {
        this.movies = newMovies
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_movie, parent, false)
        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]
        holder.bind(movie, onItemClick)
    }

    override fun getItemCount(): Int = movies.size

    class MovieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivPoster: ImageView = itemView.findViewById(R.id.ivPoster)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvYear: TextView = itemView.findViewById(R.id.tvYear)

        fun bind(movie: MovieItem, onItemClick: (MovieItem) -> Unit) {
            tvTitle.text = movie.title
            tvYear.text = movie.year

            if (movie.poster != "N/A" && movie.poster.isNotEmpty()) {
                Glide.with(itemView.context)
                    .load(movie.poster)
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(ivPoster)
            } else {
                ivPoster.setImageResource(R.drawable.ic_launcher_background)
            }

            itemView.setOnClickListener {
                onItemClick(movie)
            }
        }
    }
}
