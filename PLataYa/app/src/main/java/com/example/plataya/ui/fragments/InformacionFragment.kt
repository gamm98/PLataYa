package com.example.plataya.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.plataya.data.repository.Repository
import com.example.plataya.databinding.FragmentInformacionBinding
import com.example.plataya.utils.SessionManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class InformacionFragment : Fragment() {

    private var _binding: FragmentInformacionBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: Repository
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInformacionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = Repository()
        sessionManager = SessionManager(requireContext())

        loadAllUserInfo()
    }

    private fun loadAllUserInfo() {
        val dni = sessionManager.getDni() ?: return

        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            // Cargar información de la persona (RENIEC)
            val personResult = repository.getPersonInfo(dni)
            if (personResult.isSuccess) {
                val person = personResult.getOrNull()!!
                binding.tvDni.text = person.dni
                binding.tvNombre.text = person.name
                binding.tvApellido.text = person.lastName
            } else {
                Toast.makeText(requireContext(), "Error al cargar información del DNI", Toast.LENGTH_SHORT).show()
            }

            // Cargar información del usuario (API propia)
            val userResult = repository.getUsuarios()
            if (userResult.isSuccess) {
                val usuario = userResult.getOrNull()?.find { it.dni == dni }
                if (usuario != null) {
                    binding.tvNumero.text = usuario.numero
                    binding.tvFechaCreacion.text = formatFecha(usuario.creadoEn)
                } else {
                    Toast.makeText(requireContext(), "Usuario no encontrado en la API", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "Error al cargar información del usuario", Toast.LENGTH_SHORT).show()
            }

            binding.progressBar.visibility = View.GONE
        }
    }

    private fun formatFecha(fecha: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault())
            outputFormat.timeZone = TimeZone.getTimeZone("America/Lima")
            val date = inputFormat.parse(fecha)
            if (date != null) outputFormat.format(date) else fecha
        } catch (e: Exception) {
            fecha // Devolver fecha original si falla el parseo
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}