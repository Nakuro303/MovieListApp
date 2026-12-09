package com.nim31230013nim31230024.movielistapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class AdminLoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_admin_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val txtUsername = findViewById<EditText>(R.id.txtUsername)
        val txtPassword = findViewById<EditText>(R.id.txtPassword)
        val btnLoginAdmin = findViewById<Button>(R.id.btnLoginAdmin)
        val btnBack = findViewById<Button>(R.id.btnBack)

        btnLoginAdmin.setOnClickListener {
            val username = txtUsername.text.toString().trim()
            val password = txtPassword.text.toString()

            if (username.isEmpty()) {
                txtUsername.error = "Admin username is required"
            } else if (password.isEmpty()) {
                txtPassword.error = "Admin password is required"
            } else {
                val request = object : StringRequest(Request.Method.POST, AppConfig.URL_LOGIN,
                    Response.Listener<String> { response ->
                        try {
                            val json = JSONObject(response)
                            val status = json.getString("status")

                            if (status == "success") {
                                val movePage = Intent(this@AdminLoginActivity, AdminActivity::class.java)
                                this@AdminLoginActivity.startActivity(movePage)
                                this@AdminLoginActivity.finish()
                            } else if (status == "username_not_found") {
                                txtUsername.error = "Admin username not found"
                                Toast.makeText(this@AdminLoginActivity, "Admin username not found", Toast.LENGTH_SHORT).show()
                            } else if (status == "wrong_password") {
                                txtPassword.error = "Wrong admin password"
                                Toast.makeText(this@AdminLoginActivity, "Wrong admin password", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(this@AdminLoginActivity, "Admin login failed", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this@AdminLoginActivity, "Unexpected server response", Toast.LENGTH_LONG).show()
                        }
                    },
                    Response.ErrorListener { error ->
                        Toast.makeText(this@AdminLoginActivity, "Failed to connect to server (${error.javaClass.simpleName})", Toast.LENGTH_LONG).show()
                    }) {
                    override fun getParams(): MutableMap<String, String> {
                        val params = HashMap<String, String>()
                        params["username"] = username
                        params["password"] = password
                        params["role"] = "admin"
                        return params
                    }
                }
                val queue = Volley.newRequestQueue(this)
                request.retryPolicy = DefaultRetryPolicy(10000, 1, 1.0f)
                queue.add(request)
            }
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}