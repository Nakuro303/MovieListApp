package com.nim31230013nim31230024.movielistapp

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

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val txtFullName = findViewById<EditText>(R.id.txtFullName)
        val txtUsername = findViewById<EditText>(R.id.txtUsername)
        val txtPassword = findViewById<EditText>(R.id.txtPassword)
        val txtConfirm = findViewById<EditText>(R.id.txtConfirm)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val btnBack = findViewById<Button>(R.id.btnBack)

        btnRegister.setOnClickListener {
            val name = txtFullName.text.toString().trim()
            val username = txtUsername.text.toString().trim()
            val password = txtPassword.text.toString()
            val confirmPassword = txtConfirm.text.toString()

            if (name.isEmpty()) {
                txtFullName.error = "Full name is required"
            } else if (username.isEmpty()) {
                txtUsername.error = "Username is required"
            } else if (password.isEmpty()) {
                txtPassword.error = "Password is required"
            } else if (confirmPassword.isEmpty()) {
                txtConfirm.error = "Password confirmation is required"
            } else if (password.length < 6) {
                txtPassword.error = "Password must be at least 6 characters"
            } else if (password != confirmPassword) {
                txtConfirm.error = "Passwords do not match"
            } else {
                val request = object : StringRequest(Request.Method.POST, AppConfig.URL_CREATE,
                    Response.Listener<String> { response ->
                        try {
                            val json = JSONObject(response)
                            val status = json.getString("status")

                            if (status == "success") {
                                Toast.makeText(this@RegisterActivity, "Registration Successful", Toast.LENGTH_LONG).show()
                                this@RegisterActivity.finish()
                            } else if (status == "username_taken") {
                                txtUsername.error = "Username is already taken"
                            } else {
                                Toast.makeText(this@RegisterActivity, "Registration failed", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this@RegisterActivity, "Unexpected server response", Toast.LENGTH_LONG).show()
                        }
                    },
                    Response.ErrorListener { error ->
                        Toast.makeText(this@RegisterActivity, "Failed to connect to server (${error.javaClass.simpleName})", Toast.LENGTH_LONG).show()
                    }) {
                    override fun getParams(): MutableMap<String, String> {
                        val params = HashMap<String, String>()
                        params["table"] = "user"
                        params["full_name"] = name
                        params["username"] = username
                        params["password"] = password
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