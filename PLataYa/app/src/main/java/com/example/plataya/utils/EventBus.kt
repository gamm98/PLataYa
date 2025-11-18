package com.example.plataya.utils

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Un bus de eventos simple usando SharedFlow para comunicar eventos entre componentes
 * que no tienen una referencia directa, como un Service y un Fragment.
 */
object EventBus {

    // Flow privado y mutable para postear eventos desde dentro del bus
    private val _events = MutableSharedFlow<Unit>()

    // Flow público e inmutable para que los observadores se suscriban
    val events = _events.asSharedFlow()

    // Función para postear un nuevo evento (será llamada por el servicio)
    suspend fun postEvent() {
        _events.emit(Unit) // Emitimos 'Unit' porque solo nos interesa la señal, no el dato
    }
}
