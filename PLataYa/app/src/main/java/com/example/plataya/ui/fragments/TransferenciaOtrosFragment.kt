package com.example.plataya.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.plataya.data.api.CentralApiService
import com.example.plataya.data.api.createCentralApiService
import com.example.plataya.data.models.CentralWallet
import com.example.plataya.data.models.CentralTransferRequest
import com.example.plataya.data.models.TxnIn
import com.example.plataya.data.repository.Repository
import com.example.plataya.databinding.FragmentTransferenciaOtrosBinding
import com.example.plataya.utils.SessionManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class TransferenciaOtrosFragment : Fragment() {

    private var _binding: FragmentTransferenciaOtrosBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager
    private lateinit var centralApiService: CentralApiService
    private lateinit var repository: Repository

    private var searchJob: Job? = null
    private var availableWallets: List<CentralWallet> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTransferenciaOtrosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())
        centralApiService = createCentralApiService()
        repository = Repository()

        setupListeners()
    }

    private fun setupListeners() {
        binding.etDestinatario.addTextChangedListener { text ->
            searchJob?.cancel()
            searchJob = lifecycleScope.launch {
                delay(500) // Debounce para no llamar a la API en cada tecla
                text?.toString()?.let {
                    if (it.length >= 9) {
                        searchWallets(it)
                    }
                }
            }
        }

        binding.btnEnviar.setOnClickListener {
            performTransfer()
        }

        binding.btnCancelar.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun searchWallets(identifier: String) {
        lifecycleScope.launch {
            try {
                val response = centralApiService.getWalletDetails("sk_plataya_PnGHEeEZU4M6yuQK2Pkm4gPmGHE7hXNWU2tXZvF7aJdgeSnFFVZG", identifier)
                if (response.isSuccessful && response.body()?.found == true) {
                    availableWallets = response.body()?.walletsDisponibles ?: emptyList()
                    val walletStrings = availableWallets.map { "${it.userName} - ${it.appName}" }
                    
                    if (walletStrings.isNotEmpty()) {
                        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, walletStrings)
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        binding.spinnerWallets.adapter = adapter
                        binding.spinnerWallets.visibility = View.VISIBLE
                    } else {
                        binding.spinnerWallets.visibility = View.GONE
                    }
                } else {
                    binding.spinnerWallets.visibility = View.GONE
                }
            } catch (e: Exception) {
                binding.spinnerWallets.visibility = View.GONE
            }
        }
    }

    private fun performTransfer() {
        val fromIdentifier = sessionManager.getNumero() ?: return
        val usuarioId = sessionManager.getUsuarioId()
        val toIdentifier = binding.etDestinatario.text.toString()
        val montoStr = binding.etMonto.text.toString()
        val descripcionOriginal = binding.etDescripcion.text.toString() // Descripcion del usuario

        if (availableWallets.isEmpty() || binding.spinnerWallets.selectedItemPosition < 0) {
            Toast.makeText(requireContext(), "Seleccione una billetera de destino", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedWallet = availableWallets[binding.spinnerWallets.selectedItemPosition]
        val toAppName = selectedWallet.appName ?: return
        val toUserName = selectedWallet.userName ?: "Usuario sin nombre"
        
        val monto = montoStr.toDoubleOrNull()
        if (monto == null || monto <= 0) {
            Toast.makeText(requireContext(), "Monto inválido", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                // Paso 1: Llamar a la API Central para efectuar la transferencia
                val centralRequest = CentralTransferRequest(fromIdentifier, toIdentifier, toAppName, monto, descripcionOriginal)
                val centralResponse = centralApiService.transferToOther("sk_plataya_PnGHEeEZU4M6yuQK2Pkm4gPmGHE7hXNWU2tXZvF7aJdgeSnFFVZG", centralRequest)

                if (centralResponse.isSuccessful && centralResponse.body()?.success == true) {
                    // Paso 2: Si la transferencia externa fue exitosa, registrarla en nuestro propio backend
                    val txnIn = TxnIn(
                        usuarioId = usuarioId,
                        tipo = "salida",
                        monto = monto,
                        descripcion = toAppName, // Descripción es el nombre de la app destino
                        referencia = toUserName    // Referencia es el nombre del usuario destino
                    )
                    repository.crearTransaccion(txnIn)

                    Toast.makeText(requireContext(), "Transferencia exitosa", Toast.LENGTH_LONG).show()
                    
                    // Notificar a la pantalla anterior para que se actualice
                    parentFragmentManager.setFragmentResult("transaction_complete", Bundle.EMPTY)
                    parentFragmentManager.popBackStack()
                } else {
                    Toast.makeText(requireContext(), "Error en la transferencia externa: ${centralResponse.errorBody()?.string()}", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
