package com.example.plataya

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.plataya.data.repository.Repository
import com.example.plataya.databinding.ActivityMainBinding
import com.example.plataya.utils.SessionManager
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var repository: Repository
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = Repository()
        sessionManager = SessionManager(this)

        if (sessionManager.isLoggedIn()) {
            navigateToHome()
        }

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val dni = binding.etDni.text.toString().trim()
            val clave = binding.etClave.text.toString().trim()

            if (dni.isNotEmpty() && clave.isNotEmpty()) {
                login(dni, clave)
            } else {
                Toast.makeText(this, "Por favor, complete todos los campos", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }

    private fun login(dni: String, clave: String) {
        lifecycleScope.launch {
            val loginResult = repository.login(dni, clave)
            if (loginResult.isSuccess) {
                // Asumiendo que el login devuelve el usuario o su ID.
                // Necesitamos obtener el usuario para guardar sus datos.
                val userResult = repository.getUsuarios().getOrNull()?.find { it.dni == dni }
                if (userResult != null) {
                    sessionManager.saveSession(dni, userResult.numero, userResult.id) // Suponiendo que el modelo Usuario tiene un 'id'
                    navigateToHome()
                } else {
                    Toast.makeText(this@MainActivity, "No se pudo obtener la información del usuario.", Toast.LENGTH_SHORT).show()
                }
            } else {
                val errorMessage = loginResult.exceptionOrNull()?.message ?: "Credenciales inválidas"
                Toast.makeText(this@MainActivity, errorMessage, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        finish()
    }
}
