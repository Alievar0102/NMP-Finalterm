package com.alif.nmptodo

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.alif.nmptodo.databinding.ActivityLoginBinding
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            val username = binding.txtUsername.text.toString().trim()
            val password = binding.txtPassword.text.toString()

            binding.layoutUsername.error = if (username.isEmpty()) "Username wajib diisi" else null
            binding.layoutPassword.error = if (password.isEmpty()) "Password wajib diisi" else null
            if (username.isEmpty() || password.isEmpty()) return@setOnClickListener

            login(username, password)
        }

        binding.btnToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun login(username: String, password: String) {
        val q = Volley.newRequestQueue(this)
        val request = object : StringRequest(
            Request.Method.POST, Api.BASE_URL + "login.php",
            Response.Listener {
                Log.d("login", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    val user = Gson().fromJson(obj.getJSONObject("data").toString(), User::class.java)

                    val intent = Intent(this, MainActivity::class.java)
                    intent.putExtra("iduser", user.id)
                    startActivity(intent)
                    finish()
                } else {
                    Snackbar.make(binding.root, obj.getString("message"), Snackbar.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Log.e("login", "error: $it, cause: ${it.cause}, status: ${it.networkResponse?.statusCode}")
                Snackbar.make(binding.root, "Tidak bisa terhubung ke server", Snackbar.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams() = hashMapOf("username" to username, "password" to password)
        }
        q.add(request)
    }
}