package com.nim31230013nim31230024.movielistapp

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.util.LruCache
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.DefaultRetryPolicy
import com.android.volley.NoConnectionError
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.TimeoutError
import com.android.volley.toolbox.ImageLoader
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray

class MainActivity : AppCompatActivity() {
    private lateinit var rvFilm: RecyclerView
    private lateinit var rvAnnouncement: RecyclerView
    private lateinit var tvEmptyAnnouncement: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var layoutError: LinearLayout
    private lateinit var tvError: TextView
    private lateinit var queue: RequestQueue
    private lateinit var imageLoader: ImageLoader

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val tvHello = findViewById<TextView>(R.id.tvHello)
        val btnLogout = findViewById<Button>(R.id.btnLogout)
        val btnRetry = findViewById<Button>(R.id.btnRetry)
        rvFilm = findViewById(R.id.rvFilm)
        rvAnnouncement = findViewById(R.id.rvAnnouncement)
        tvEmptyAnnouncement = findViewById(R.id.tvEmptyAnnouncement)
        progressBar = findViewById(R.id.progressBar)
        layoutError = findViewById(R.id.layoutError)
        tvError = findViewById(R.id.tvError)

        val name = intent.getStringExtra("name")
        tvHello.text = "Hello, $name"

        rvFilm.layoutManager = LinearLayoutManager(this)
        rvAnnouncement.layoutManager = LinearLayoutManager(this)

        queue = Volley.newRequestQueue(this)
        imageLoader = ImageLoader(queue, object : ImageLoader.ImageCache {
            private val cache = LruCache<String, Bitmap>(100)
            override fun getBitmap(url: String?): Bitmap? {
                if (url == null) return null
                return cache.get(url)
            }
            override fun putBitmap(url: String?, bitmap: Bitmap?) {
                if (url != null && bitmap != null) {
                    cache.put(url, bitmap)
                }
            }
        })

        btnLogout.setOnClickListener {
            val movePage = Intent(this, LoginActivity::class.java)
            movePage.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(movePage)
            finish()
        }

        btnRetry.setOnClickListener {
            loadMovies()
        }

        loadMovies()
    }

    override fun onResume() {
        super.onResume()
        loadAnnouncements()
    }

    private fun loadAnnouncements() {
        val request = StringRequest(Request.Method.GET, AppConfig.URL_ANNOUNCEMENT,
            { response ->
                try {
                    val dataArray = JSONArray(response)
                    val dataList = ArrayList<Announcement>()

                    for (i in 0 until dataArray.length()) {
                        val item = dataArray.getJSONObject(i)
                        val id = item.getInt("id")
                        val title = item.getString("title")
                        val content = item.getString("content")
                        val createdAt = item.getString("created_at")
                        dataList.add(Announcement(id, title, content, createdAt))
                    }

                    rvAnnouncement.adapter = AnnouncementAdapter(dataList)

                    if (dataList.isEmpty()) {
                        tvEmptyAnnouncement.text = "No announcements yet"
                        tvEmptyAnnouncement.visibility = View.VISIBLE
                        rvAnnouncement.visibility = View.GONE
                    } else {
                        tvEmptyAnnouncement.visibility = View.GONE
                        rvAnnouncement.visibility = View.VISIBLE
                    }
                } catch (e: Exception) {
                    tvEmptyAnnouncement.text = "Announcements could not be loaded"
                    tvEmptyAnnouncement.visibility = View.VISIBLE
                    rvAnnouncement.visibility = View.GONE
                }
            },
            { error ->
                tvEmptyAnnouncement.text = "Announcements could not be loaded"
                tvEmptyAnnouncement.visibility = View.VISIBLE
                rvAnnouncement.visibility = View.GONE
            }
        )
        request.retryPolicy = DefaultRetryPolicy(10000, 1, 1.0f)
        queue.add(request)
    }

    private fun loadMovies() {
        progressBar.visibility = View.VISIBLE
        layoutError.visibility = View.GONE
        rvFilm.visibility = View.GONE

        val request = StringRequest(Request.Method.GET, AppConfig.URL_TVMAZE,
            { response ->
                progressBar.visibility = View.GONE
                try {
                    val dataArray = JSONArray(response)
                    val dataList = ArrayList<Film>()

                    var count = dataArray.length()
                    if (count > AppConfig.MOVIE_COUNT) {
                        count = AppConfig.MOVIE_COUNT
                    }

                    for (i in 0 until count) {
                        val item = dataArray.getJSONObject(i)
                        val id = item.getInt("id")
                        val title = item.getString("name")

                        var year = "-"
                        if (!item.isNull("premiered")) {
                            year = item.getString("premiered").substring(0, 4)
                        }

                        var rating = "-"
                        val ratingObj = item.optJSONObject("rating")
                        if (ratingObj != null && !ratingObj.isNull("average")) {
                            rating = ratingObj.getDouble("average").toString()
                        }

                        var poster = ""
                        val imageObj = item.optJSONObject("image")
                        if (imageObj != null && !imageObj.isNull("medium")) {
                            poster = imageObj.getString("medium").replace("http://", "https://")
                        }

                        dataList.add(Film(id, title, year, rating, poster))
                    }

                    rvFilm.adapter = FilmAdapter(dataList, imageLoader)
                    rvFilm.visibility = View.VISIBLE
                } catch (e: Exception) {
                    showError("Movie data could not be read. Please try again later.")
                }
            },
            { error ->
                progressBar.visibility = View.GONE
                if (error is NoConnectionError || error is TimeoutError) {
                    showError("No internet connection. Check your network and try again.")
                } else {
                    showError("Failed to load movie data. Please try again later.")
                }
            }
        )
        request.retryPolicy = DefaultRetryPolicy(15000, 1, 1.0f)
        queue.add(request)
    }

    private fun showError(pesan: String) {
        tvError.text = pesan
        layoutError.visibility = View.VISIBLE
        rvFilm.visibility = View.GONE
    }
}