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

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val txtUsername = findViewById<EditText>(R.id.txtUsername)
        val txtPassword = findViewById<EditText>(R.id.txtPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val btnAdmin = findViewById<Button>(R.id.btnAdmin)

        btnLogin.setOnClickListener {
            val username = txtUsername.text.toString().trim()
            val password = txtPassword.text.toString()

            if (username.isEmpty()) {
                txtUsername.error = "Username is required"
            } else if (password.isEmpty()) {
                txtPassword.error = "Password is required"
            } else {
                val request = object : StringRequest(Request.Method.POST, AppConfig.URL_LOGIN,
                    Response.Listener<String> { response ->
                        try {
                            val json = JSONObject(response)
                            val status = json.getString("status")

                            if (status == "success") {
                                val movePage = Intent(this@LoginActivity, MainActivity::class.java)
                                movePage.putExtra("name", json.getString("full_name"))
                                movePage.putExtra("username", json.getString("username"))
                                this@LoginActivity.startActivity(movePage)
                                this@LoginActivity.finish()
                            } else if (status == "username_not_found") {
                                txtUsername.error = "Username is not registered"
                                Toast.makeText(this@LoginActivity, "Username is not registered", Toast.LENGTH_SHORT).show()
                            } else if (status == "wrong_password") {
                                txtPassword.error = "Wrong password"
                                Toast.makeText(this@LoginActivity, "Wrong password", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(this@LoginActivity, "Login failed", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this@LoginActivity, "Unexpected server response", Toast.LENGTH_LONG).show()
                        }
                    },
                    Response.ErrorListener { error ->
                        Toast.makeText(this@LoginActivity, "Failed to connect to server (${error.javaClass.simpleName})", Toast.LENGTH_LONG).show()
                    }) {
                    override fun getParams(): MutableMap<String, String> {
                        val params = HashMap<String, String>()
                        params["username"] = username
                        params["password"] = password
                        params["role"] = "user"
                        return params
                    }
                }
                val queue = Volley.newRequestQueue(this)
                request.retryPolicy = DefaultRetryPolicy(10000, 1, 1.0f)
                queue.add(request)
            }
        }

        btnRegister.setOnClickListener {
            val movePage = Intent(this, RegisterActivity::class.java)
            startActivity(movePage)
        }

        btnAdmin.setOnClickListener {
            val movePage = Intent(this, AdminLoginActivity::class.java)
            startActivity(movePage)
        }
    }
}