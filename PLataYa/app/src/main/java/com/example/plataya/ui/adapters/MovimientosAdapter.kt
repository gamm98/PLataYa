package com.example.plataya.ui.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.plataya.data.models.Movimiento
import com.example.plataya.databinding.ItemMovimientoBinding
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class MovimientosAdapter : ListAdapter<Movimiento, MovimientosAdapter.MovimientoViewHolder>(
    MovimientoDiffCallback()
) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovimientoViewHolder {
        val binding = ItemMovimientoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MovimientoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MovimientoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class MovimientoViewHolder(
        private val binding: ItemMovimientoBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(movimiento: Movimiento) {
            binding.tvDescripcion.text = movimiento.descripcion
            binding.tvFecha.text = formatFecha(movimiento.fecha)

            if (movimiento.tipo == "entrada") {
                if (movimiento.descripcion == "Recarga manual") {
                    binding.tvDestinatario.text = "Recarga"
                } else {
                    // Si la referencia contiene números, usa el contraparteNumero. Si no, usa la referencia.
                    binding.tvDestinatario.text = if (movimiento.referencia?.contains(Regex("\\d")) == true) {
                        movimiento.contraparteNumero
                    } else {
                        movimiento.referencia
                    }
                }
                binding.tvMonto.text = String.format("+ S/ %.2f", movimiento.monto)
                binding.tvMonto.setTextColor(Color.rgb(46, 139, 87)) // Verde oscuro
            } else { // "salida"
                // Nueva validación de prioridad: si la referencia empieza con mayúscula, usar la referencia.
                if (movimiento.referencia?.firstOrNull()?.isUpperCase() == true) {
                    binding.tvDestinatario.text = movimiento.referencia
                } else {
                    // Lógica anterior: si contraparteNumero es nulo o vacío, usar referencia como fallback.
                    binding.tvDestinatario.text = if (movimiento.contraparteNumero.isNullOrEmpty()) {
                        movimiento.referencia
                    } else {
                        movimiento.contraparteNumero
                    }
                }
                binding.tvMonto.text = String.format("- S/ %.2f", movimiento.monto)
                binding.tvMonto.setTextColor(Color.RED)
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
                fecha // Return original date if parsing fails
            }
        }
    }

    class MovimientoDiffCallback : DiffUtil.ItemCallback<Movimiento>() {
        override fun areItemsTheSame(oldItem: Movimiento, newItem: Movimiento): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Movimiento, newItem: Movimiento): Boolean {
            return oldItem == newItem
        }
    }
}