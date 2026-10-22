package com.example.volleydemo

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.bumptech.glide.Glide
import com.example.volleydemo.adapter.MovieAdapter
import com.example.volleydemo.model.MovieDetailResponse
import com.example.volleydemo.model.MovieItem
import com.example.volleydemo.model.MovieSearchResponse
import com.example.volleydemo.network.VolleySingleton
import com.google.gson.Gson

class MainActivity : AppCompatActivity() {

    private companion object {
        private const val TAG = "MovieSearchEngine"
        private const val API_KEY = "dad21020"
    }

    private lateinit var etSearchQuery: EditText
    private lateinit var btnSearch: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatusMessage: TextView
    private lateinit var rvMovies: RecyclerView

    private lateinit var movieAdapter: MovieAdapter
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        setupRecyclerView()
        setupListeners()
    }

    private fun initViews() {
        etSearchQuery = findViewById(R.id.etSearchQuery)
        btnSearch = findViewById(R.id.btnSearch)
        progressBar = findViewById(R.id.progressBar)
        tvStatusMessage = findViewById(R.id.tvStatusMessage)
        rvMovies = findViewById(R.id.rvMovies)
    }

    private fun setupRecyclerView() {
        movieAdapter = MovieAdapter(emptyList()) { movie ->
            onMovieClicked(movie)
        }
        rvMovies.layoutManager = GridLayoutManager(this, 2)
        rvMovies.adapter = movieAdapter
    }

    private fun setupListeners() {
        btnSearch.setOnClickListener {
            performSearch()
        }

        etSearchQuery.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                true
            } else {
                false
            }
        }
    }

    private fun performSearch() {
        val query = etSearchQuery.text.toString().trim()
        if (query.isEmpty()) {
            val warningMsg = "Please enter a movie title to search."
            Toast.makeText(this, warningMsg, Toast.LENGTH_SHORT).show()
            tvStatusMessage.text = warningMsg
            Log.w(TAG, "Search attempt with empty query string.")
            return
        }

        Log.d(TAG, "Initiating Search | Query: '$query'")

        progressBar.visibility = View.VISIBLE
        movieAdapter.updateMovies(emptyList())
        tvStatusMessage.text = "Searching for '$query'..."

        searchMoviesVolley(query)
    }

    private fun searchMoviesVolley(query: String) {
        val url = "https://www.omdbapi.com/?s=${Uri.encode(query)}&apikey=$API_KEY"
        Log.d(TAG, "[Volley] Request URL: $url")

        val jsonObjectRequest = JsonObjectRequest(
            Request.Method.GET,
            url,
            null,
            { response ->
                progressBar.visibility = View.GONE
                try {
                    val searchResponse = gson.fromJson(response.toString(), MovieSearchResponse::class.java)
                    if (searchResponse != null && searchResponse.response.equals("True", ignoreCase = true)) {
                        val movies = searchResponse.search ?: emptyList()
                        Log.d(TAG, "[Volley] Success | Result count: ${movies.size}")
                        movieAdapter.updateMovies(movies)
                        tvStatusMessage.text = "Found ${movies.size} results using Volley"
                    } else {
                        val errorMsg = searchResponse?.error ?: "No matching movies found."
                        Log.w(TAG, "[Volley] API Returned Error: $errorMsg")
                        movieAdapter.updateMovies(emptyList())
                        tvStatusMessage.text = errorMsg
                        Toast.makeText(this@MainActivity, errorMsg, Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "[Volley] JSON Parsing Error", e)
                    tvStatusMessage.text = "Parsing error occurred."
                }
            },
            { error ->
                progressBar.visibility = View.GONE
                val errorMsg = "Network Error (Volley): ${error.localizedMessage ?: error.message ?: "Unknown error"}"
                Log.e(TAG, "[Volley] Request Failed", error)
                tvStatusMessage.text = errorMsg
                Toast.makeText(this@MainActivity, errorMsg, Toast.LENGTH_SHORT).show()
            }
        )

        VolleySingleton.getInstance(this).addToRequestQueue(jsonObjectRequest)
    }

    private fun onMovieClicked(movie: MovieItem) {
        Log.d(TAG, "Fetching Details | Movie: '${movie.title}' (imdbID: ${movie.imdbID})")
        progressBar.visibility = View.VISIBLE
        fetchMovieDetailsVolley(movie.imdbID, movie)
    }

    private fun fetchMovieDetailsVolley(imdbId: String, fallbackMovie: MovieItem) {
        val url = "https://www.omdbapi.com/?i=${Uri.encode(imdbId)}&apikey=$API_KEY"

        val request = JsonObjectRequest(
            Request.Method.GET,
            url,
            null,
            { response ->
                progressBar.visibility = View.GONE
                try {
                    val detail = gson.fromJson(response.toString(), MovieDetailResponse::class.java)
                    Log.d(TAG, "[Volley Detail] Received detail for '${detail.title}'")
                    showMovieDetailsDialog(detail, fallbackMovie)
                } catch (e: Exception) {
                    Log.e(TAG, "[Volley Detail] Parsing error", e)
                    showMovieDetailsDialog(null, fallbackMovie)
                }
            },
            { error ->
                progressBar.visibility = View.GONE
                Log.e(TAG, "[Volley Detail] Request failed", error)
                showMovieDetailsDialog(null, fallbackMovie)
            }
        )

        VolleySingleton.getInstance(this).addToRequestQueue(request)
    }

    private fun showMovieDetailsDialog(detail: MovieDetailResponse?, fallback: MovieItem) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_movie_details, null)

        val ivPoster: ImageView = dialogView.findViewById(R.id.ivDetailPoster)
        val tvTitle: TextView = dialogView.findViewById(R.id.tvDetailTitle)
        val tvYear: TextView = dialogView.findViewById(R.id.tvDetailYear)
        val tvGenre: TextView = dialogView.findViewById(R.id.tvDetailGenre)
        val tvRating: TextView = dialogView.findViewById(R.id.tvDetailRating)
        val tvVotes: TextView = dialogView.findViewById(R.id.tvDetailVotes)
        val tvRuntime: TextView = dialogView.findViewById(R.id.tvDetailRuntime)
        val tvDirector: TextView = dialogView.findViewById(R.id.tvDetailDirector)
        val tvCast: TextView = dialogView.findViewById(R.id.tvDetailCast)
        val tvPlot: TextView = dialogView.findViewById(R.id.tvDetailPlot)
        val btnClose: Button = dialogView.findViewById(R.id.btnCloseDialog)

        val title = detail?.title ?: fallback.title
        val year = detail?.year ?: fallback.year
        val posterUrl = detail?.poster ?: fallback.poster

        tvTitle.text = title
        tvYear.text = "Year: $year"
        tvGenre.text = "Genre: ${detail?.genre ?: "N/A"}"
        tvRating.text = "Rating: ${detail?.imdbRating ?: "N/A"} / 10"
        tvVotes.text = "Votes: ${detail?.imdbVotes ?: "N/A"}"
        tvRuntime.text = "Runtime: ${detail?.runtime ?: "N/A"}"
        tvDirector.text = "Director: ${detail?.director ?: "N/A"}"
        tvCast.text = "Cast: ${detail?.actors ?: "N/A"}"
        tvPlot.text = "Description:\n${detail?.plot ?: "No plot available."}"

        if (!posterUrl.isNullOrEmpty() && posterUrl != "N/A") {
            Glide.with(this)
                .load(posterUrl)
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(ivPoster)
        } else {
            ivPoster.setImageResource(R.drawable.ic_launcher_background)
        }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        btnClose.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}