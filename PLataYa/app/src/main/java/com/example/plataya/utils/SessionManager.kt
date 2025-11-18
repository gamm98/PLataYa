package com.example.plataya.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("PLataYaPrefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_DNI = "dni"
        private const val KEY_NUMERO = "numero"
        private const val KEY_USUARIO_ID = "usuario_id"
        private const val KEY_IS_LOGGED = "is_logged"
    }

    fun saveSession(dni: String, numero: String, usuarioId: Int) {
        prefs.edit().apply {
            putString(KEY_DNI, dni)
            putString(KEY_NUMERO, numero)
            putInt(KEY_USUARIO_ID, usuarioId)
            putBoolean(KEY_IS_LOGGED, true)
            apply()
        }
    }

    fun getDni(): String? = prefs.getString(KEY_DNI, null)

    fun getNumero(): String? = prefs.getString(KEY_NUMERO, null)

    fun getUsuarioId(): Int = prefs.getInt(KEY_USUARIO_ID, -1)

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED, false)

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}