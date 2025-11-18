package com.example.plataya.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.plataya.data.repository.Repository
import com.example.plataya.databinding.FragmentRecargaBinding
import com.example.plataya.utils.SessionManager
import kotlinx.coroutines.launch

class RecargaFragment : Fragment() {

    private var _binding: FragmentRecargaBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: Repository
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecargaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = Repository()
        sessionManager = SessionManager(requireContext())

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnRecargar.setOnClickListener {
            val montoStr = binding.etMonto.text.toString()

            if (validateInput(montoStr)) {
                val monto = montoStr.toDouble()
                recargar(monto)
            }
        }

        binding.btnCancelar.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun validateInput(montoStr: String): Boolean {
        if (montoStr.isEmpty()) {
            Toast.makeText(requireContext(), "Ingrese el monto", Toast.LENGTH_SHORT).show()
            return false
        }

        val monto = montoStr.toDoubleOrNull()
        if (monto == null || monto <= 0) {
            Toast.makeText(requireContext(), "Monto inválido", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    private fun recargar(monto: Double) {
        val numero = sessionManager.getNumero() ?: return

        binding.progressBar.visibility = View.VISIBLE
        binding.btnRecargar.isEnabled = false

        lifecycleScope.launch {
            val result = repository.recargar(numero, monto)

            if (result.isSuccess) {
                // Send a signal to the previous fragment to refresh its data
                parentFragmentManager.setFragmentResult("transaction_complete", Bundle.EMPTY)

                Toast.makeText(
                    requireContext(),
                    "Recarga exitosa",
                    Toast.LENGTH_SHORT
                ).show()
                parentFragmentManager.popBackStack()
            } else {
                Toast.makeText(
                    requireContext(),
                    result.exceptionOrNull()?.message ?: "Error en recarga",
                    Toast.LENGTH_SHORT
                ).show()
            }

            binding.progressBar.visibility = View.GONE
            binding.btnRecargar.isEnabled = true
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}