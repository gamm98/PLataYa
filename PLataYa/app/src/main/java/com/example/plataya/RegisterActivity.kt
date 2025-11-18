package com.example.plataya

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.plataya.data.repository.Repository
import com.example.plataya.databinding.ActivityRegisterBinding
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var repository: Repository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = Repository()
        setupListeners()
    }

    private fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            val dni = binding.etDni.text.toString()
            val correo = binding.etCorreo.text.toString()
            val numero = binding.etNumero.text.toString()
            val clave = binding.etClave.text.toString()

            if (validateInputs(dni, correo, numero, clave)) {
                validateAgeAndRegister(dni, correo, numero, clave)
            }
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun validateInputs(dni: String, correo: String, numero: String, clave: String): Boolean {
        if (dni.isEmpty() || dni.length != 8) {
            Toast.makeText(this, "DNI debe tener 8 dígitos", Toast.LENGTH_SHORT).show()
            return false
        }

        if (correo.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            Toast.makeText(this, "Correo inválido", Toast.LENGTH_SHORT).show()
            return false
        }

        if (numero.isEmpty() || numero.length != 9) {
            Toast.makeText(this, "Número debe tener 9 dígitos", Toast.LENGTH_SHORT).show()
            return false
        }

        if (clave.isEmpty() || clave.length != 6) {
            Toast.makeText(this, "Clave debe tener 6 dígitos", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    private fun validateAgeAndRegister(dni: String, correo: String, numero: String, clave: String) {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnRegister.isEnabled = false

        lifecycleScope.launch {
            val ageResult = repository.validateAge(dni)

            if (ageResult.isSuccess) {
                register(dni, correo, numero, clave)
            } else {
                Toast.makeText(
                    this@RegisterActivity,
                    ageResult.exceptionOrNull()?.message ?: "Error al validar edad",
                    Toast.LENGTH_LONG
                ).show()

                binding.progressBar.visibility = View.GONE
                binding.btnRegister.isEnabled = true
            }
        }
    }

    private fun register(dni: String, correo: String, numero: String, clave: String) {
        lifecycleScope.launch {
            val registerResult = repository.register(dni, correo, numero, clave)

            if (registerResult.isSuccess) {
                Toast.makeText(
                    this@RegisterActivity,
                    "Registro exitoso. Ahora puedes iniciar sesión",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            } else {
                Toast.makeText(
                    this@RegisterActivity,
                    registerResult.exceptionOrNull()?.message ?: "Error en registro",
                    Toast.LENGTH_SHORT
                ).show()
            }

            binding.progressBar.visibility = View.GONE
            binding.btnRegister.isEnabled = true
        }
    }
}