package com.example.plataya.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.plataya.data.repository.Repository
import com.example.plataya.databinding.FragmentTransferenciaBinding
import com.example.plataya.utils.SessionManager
import kotlinx.coroutines.launch

class TransferenciaFragment : Fragment() {

    private var _binding: FragmentTransferenciaBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: Repository
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTransferenciaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = Repository()
        sessionManager = SessionManager(requireContext())

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnEnviar.setOnClickListener {
            val destinatario = binding.etDestinatario.text.toString()
            val montoStr = binding.etMonto.text.toString()
            val clave = binding.etClave.text.toString()
            val descripcion = binding.etDescripcion.text.toString()
            val remitente = sessionManager.getNumero() ?: ""

            if (validateInputs(destinatario, montoStr, clave, descripcion, remitente)) {
                val monto = montoStr.toDouble()
                transferir(destinatario, monto, clave, descripcion)
            }
        }

        binding.btnCancelar.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun validateInputs(
        destinatario: String,
        montoStr: String,
        clave: String,
        descripcion: String,
        remitente: String
    ): Boolean {
        if (destinatario == remitente) {
            Toast.makeText(
                requireContext(),
                "No puedes transferirte dinero a ti mismo",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }

        if (destinatario.isEmpty() || destinatario.length != 9) {
            Toast.makeText(
                requireContext(),
                "Número de destinatario inválido",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }

        if (montoStr.isEmpty()) {
            Toast.makeText(requireContext(), "Ingrese el monto", Toast.LENGTH_SHORT).show()
            return false
        }

        val monto = montoStr.toDoubleOrNull()
        if (monto == null || monto <= 0) {
            Toast.makeText(requireContext(), "Monto inválido", Toast.LENGTH_SHORT).show()
            return false
        }

        if (clave.isEmpty() || clave.length != 6) {
            Toast.makeText(requireContext(), "Clave inválida", Toast.LENGTH_SHORT).show()
            return false
        }

        if (descripcion.isEmpty()) {
            Toast.makeText(requireContext(), "Ingrese una descripción", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    private fun transferir(destinatario: String, monto: Double, clave: String, descripcion: String) {
        val numero = sessionManager.getNumero() ?: return

        binding.progressBar.visibility = View.VISIBLE
        binding.btnEnviar.isEnabled = false

        lifecycleScope.launch {
            val result = repository.transferir(numero, clave, destinatario, monto, descripcion)

            if (result.isSuccess) {
                // Send a signal to the previous fragment to refresh its data
                parentFragmentManager.setFragmentResult("transaction_complete", Bundle.EMPTY)

                Toast.makeText(
                    requireContext(),
                    "Transferencia exitosa",
                    Toast.LENGTH_SHORT
                ).show()
                parentFragmentManager.popBackStack()
            } else {
                Toast.makeText(
                    requireContext(),
                    result.exceptionOrNull()?.message ?: "Error en transferencia",
                    Toast.LENGTH_SHORT
                ).show()
            }

            binding.progressBar.visibility = View.GONE
            binding.btnEnviar.isEnabled = true
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}