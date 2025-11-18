package com.example.plataya.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.plataya.R
import com.example.plataya.data.repository.Repository
import com.example.plataya.databinding.FragmentInicioBinding
import com.example.plataya.ui.adapters.MovimientosAdapter
import com.example.plataya.utils.EventBus
import com.example.plataya.utils.SessionManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class InicioFragment : Fragment() {

    private var _binding: FragmentInicioBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: Repository
    private lateinit var sessionManager: SessionManager
    private lateinit var movimientosAdapter: MovimientosAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInicioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = Repository()
        sessionManager = SessionManager(requireContext())

        parentFragmentManager.setFragmentResultListener("transaction_complete", this) { _, _ ->
            viewLifecycleOwner.lifecycleScope.launch {
                delay(500)
                loadData()
            }
        }

        setupRecyclerView()
        setupListeners()
        setupEventBusCollector()
        loadData()
    }

    private fun setupEventBusCollector() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                EventBus.events.collect { 
                    loadData()
                }
            }
        }
    }

    private fun setupRecyclerView() {
        movimientosAdapter = MovimientosAdapter()
        binding.rvMovimientos.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = movimientosAdapter
        }
    }

    private fun setupListeners() {
        binding.btnEnviar.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, TransferenciaFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.btnRecargar.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, RecargaFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.btnEnviarOtros.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, TransferenciaOtrosFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    private fun loadData() {
        val dni = sessionManager.getDni() ?: return
        val numero = sessionManager.getNumero() ?: return

        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            loadSaldo(dni)
            loadMovimientos(numero)

            binding.progressBar.visibility = View.GONE
        }
    }

    private suspend fun loadSaldo(dni: String) {
        val saldoResult = repository.getSaldo(dni)

        if (saldoResult.isSuccess) {
            val saldo = saldoResult.getOrNull() ?: 0.0
            binding.tvSaldo.text = String.format("S/ %.2f", saldo)
        } else {
            Toast.makeText(
                requireContext(),
                saldoResult.exceptionOrNull()?.message ?: "Error al cargar saldo",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private suspend fun loadMovimientos(numero: String) {
        val movimientosResult = repository.getMovimientos(numero)

        if (movimientosResult.isSuccess) {
            val movimientos = movimientosResult.getOrNull() ?: emptyList()
            movimientosAdapter.submitList(movimientos)
        } else {
            Toast.makeText(
                requireContext(),
                movimientosResult.exceptionOrNull()?.message ?: "Error al cargar movimientos",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}