package com.alif.nmptodo

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.alif.nmptodo.databinding.ActivityRegisterBinding
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.snackbar.Snackbar
import org.json.JSONObject

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener {
            val username = binding.txtUsername.text.toString().trim()
            val password = binding.txtPassword.text.toString()
            val confirm  = binding.txtConfirm.text.toString()

            binding.layoutUsername.error = if (username.isEmpty()) "Username wajib diisi" else null
            binding.layoutPassword.error = if (password.isEmpty()) "Password wajib diisi" else null
            binding.layoutConfirm.error  = if (confirm != password) "Password tidak sama" else null
            if (username.isEmpty() || password.isEmpty() || confirm != password) return@setOnClickListener

            register(username, password)
        }

        binding.btnToLogin.setOnClickListener { finish() }   // kembali ke Login
    }

    private fun register(username: String, password: String) {
        val q = Volley.newRequestQueue(this)
        val request = object : StringRequest(
            Request.Method.POST, Api.BASE_URL + "register.php",
            Response.Listener {
                Log.d("register", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    Toast.makeText(this, "Pendaftaran berhasil, silakan login", Toast.LENGTH_SHORT).show()
                    finish()   // kembali ke LoginActivity
                } else {
                    Snackbar.make(binding.root, obj.getString("message"), Snackbar.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Log.e("register", "error: $it, status: ${it.networkResponse?.statusCode}")
                Snackbar.make(binding.root, "Tidak bisa terhubung ke server", Snackbar.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams() = hashMapOf("username" to username, "password" to password)
        }
        q.add(request)
    }
}