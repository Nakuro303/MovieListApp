package com.nim31230013nim31230024.movielistapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.tabs.TabLayout
import org.json.JSONArray
import org.json.JSONObject

class AdminActivity : AppCompatActivity() {
    private lateinit var rvUser: RecyclerView
    private lateinit var rvAnnouncement: RecyclerView
    private lateinit var tvEmptyUser: TextView
    private lateinit var tvEmptyAnnouncement: TextView
    private lateinit var queue: RequestQueue

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_admin)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnLogout = findViewById<Button>(R.id.btnLogout)
        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)
        val layoutUser = findViewById<LinearLayout>(R.id.layoutUser)
        val layoutAnnouncement = findViewById<LinearLayout>(R.id.layoutAnnouncement)
        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etContent = findViewById<EditText>(R.id.etContent)
        val btnCreate = findViewById<Button>(R.id.btnCreate)
        rvUser = findViewById(R.id.rvUser)
        rvAnnouncement = findViewById(R.id.rvAnnouncement)
        tvEmptyUser = findViewById(R.id.tvEmptyUser)
        tvEmptyAnnouncement = findViewById(R.id.tvEmptyAnnouncement)

        queue = Volley.newRequestQueue(this)
        rvUser.layoutManager = LinearLayoutManager(this)
        rvAnnouncement.layoutManager = LinearLayoutManager(this)

        btnLogout.setOnClickListener {
            val movePage = Intent(this, LoginActivity::class.java)
            movePage.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(movePage)
            finish()
        }

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                if (tab?.position == 0) {
                    layoutUser.visibility = View.VISIBLE
                    layoutAnnouncement.visibility = View.GONE
                } else {
                    layoutUser.visibility = View.GONE
                    layoutAnnouncement.visibility = View.VISIBLE
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
            }
        })

        btnCreate.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val content = etContent.text.toString().trim()

            if (title.isEmpty()) {
                etTitle.error = "Title is required"
            } else if (content.isEmpty()) {
                etContent.error = "Announcement content is required"
            } else {
                val request = object : StringRequest(Request.Method.POST, AppConfig.URL_CREATE,
                    Response.Listener<String> { response ->
                        try {
                            val json = JSONObject(response)
                            if (json.getString("status") == "success") {
                                Toast.makeText(this@AdminActivity, "Announcement created", Toast.LENGTH_SHORT).show()
                                etTitle.text.clear()
                                etContent.text.clear()
                                loadAnnouncements()
                            } else {
                                Toast.makeText(this@AdminActivity, "Failed to create announcement", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this@AdminActivity, "Unexpected server response", Toast.LENGTH_LONG).show()
                        }
                    },
                    Response.ErrorListener { error ->
                        Toast.makeText(this@AdminActivity, "Failed to connect to server (${error.javaClass.simpleName})", Toast.LENGTH_LONG).show()
                    }) {
                    override fun getParams(): MutableMap<String, String> {
                        val params = HashMap<String, String>()
                        params["table"] = "announcement"
                        params["title"] = title
                        params["content"] = content
                        return params
                    }
                }
                request.retryPolicy = DefaultRetryPolicy(10000, 1, 1.0f)
                queue.add(request)
            }
        }

        loadUsers()
        loadAnnouncements()
    }

    private fun loadUsers() {
        val request = StringRequest(Request.Method.GET, AppConfig.URL_USERS,
            { response ->
                try {
                    val dataArray = JSONArray(response)
                    val dataList = ArrayList<User>()

                    for (i in 0 until dataArray.length()) {
                        val item = dataArray.getJSONObject(i)
                        val id = item.getInt("id")
                        val name = item.getString("full_name")
                        val username = item.getString("username")
                        dataList.add(User(id, name, username))
                    }

                    rvUser.adapter = UserAdapter(dataList) { user ->
                        showDeleteUserDialog(user)
                    }

                    if (dataList.isEmpty()) {
                        tvEmptyUser.visibility = View.VISIBLE
                    } else {
                        tvEmptyUser.visibility = View.GONE
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "User data could not be read", Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                Toast.makeText(this, "Failed to load users", Toast.LENGTH_LONG).show()
            }
        )
        request.retryPolicy = DefaultRetryPolicy(10000, 1, 1.0f)
        queue.add(request)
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

                    rvAnnouncement.adapter = AnnouncementAdapter(dataList) { announcement ->
                        showDeleteAnnouncementDialog(announcement)
                    }

                    if (dataList.isEmpty()) {
                        tvEmptyAnnouncement.visibility = View.VISIBLE
                    } else {
                        tvEmptyAnnouncement.visibility = View.GONE
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Announcement data could not be read", Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                Toast.makeText(this, "Failed to load announcements", Toast.LENGTH_LONG).show()
            }
        )
        request.retryPolicy = DefaultRetryPolicy(10000, 1, 1.0f)
        queue.add(request)
    }

    private fun showDeleteUserDialog(user: User) {
        AlertDialog.Builder(this)
            .setTitle("Delete User")
            .setMessage("Are you sure you want to delete the account ${user.fullName} (${user.username})?")
            .setPositiveButton("Delete") { _, _ ->
                val request = object : StringRequest(Request.Method.POST, AppConfig.URL_DELETE,
                    Response.Listener<String> { response ->
                        try {
                            val json = JSONObject(response)
                            if (json.getString("status") == "success") {
                                Toast.makeText(this@AdminActivity, "Account deleted", Toast.LENGTH_SHORT).show()
                                loadUsers()
                            } else {
                                Toast.makeText(this@AdminActivity, "Failed to delete account", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this@AdminActivity, "Unexpected server response", Toast.LENGTH_LONG).show()
                        }
                    },
                    Response.ErrorListener { error ->
                        Toast.makeText(this@AdminActivity, "Failed to connect to server (${error.javaClass.simpleName})", Toast.LENGTH_LONG).show()
                    }) {
                    override fun getParams(): MutableMap<String, String> {
                        val params = HashMap<String, String>()
                        params["table"] = "user"
                        params["id"] = user.id.toString()
                        return params
                    }
                }
                request.retryPolicy = DefaultRetryPolicy(10000, 1, 1.0f)
                queue.add(request)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteAnnouncementDialog(announcement: Announcement) {
        AlertDialog.Builder(this)
            .setTitle("Delete Announcement")
            .setMessage("Are you sure you want to delete the announcement \"${announcement.title}\"?")
            .setPositiveButton("Delete") { _, _ ->
                val request = object : StringRequest(Request.Method.POST, AppConfig.URL_DELETE,
                    Response.Listener<String> { response ->
                        try {
                            val json = JSONObject(response)
                            if (json.getString("status") == "success") {
                                Toast.makeText(this@AdminActivity, "Announcement deleted", Toast.LENGTH_SHORT).show()
                                loadAnnouncements()
                            } else {
                                Toast.makeText(this@AdminActivity, "Failed to delete announcement", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this@AdminActivity, "Unexpected server response", Toast.LENGTH_LONG).show()
                        }
                    },
                    Response.ErrorListener { error ->
                        Toast.makeText(this@AdminActivity, "Failed to connect to server (${error.javaClass.simpleName})", Toast.LENGTH_LONG).show()
                    }) {
                    override fun getParams(): MutableMap<String, String> {
                        val params = HashMap<String, String>()
                        params["table"] = "announcement"
                        params["id"] = announcement.id.toString()
                        return params
                    }
                }
                request.retryPolicy = DefaultRetryPolicy(10000, 1, 1.0f)
                queue.add(request)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}