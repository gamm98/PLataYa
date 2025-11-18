package com.example.plataya.data.models

import com.google.gson.annotations.SerializedName

// Login
data class LoginRequest(
    val dni: String,
    val clave: String
)

data class LoginResponse(
    @SerializedName("ok")
    val success: Boolean,
    @SerializedName("usuario_id")
    val usuarioId: Int?,
    val message: String?
)

// Registro
data class RegisterRequest(
    val dni: String,
    val correo: String,
    val numero: String,
    val clave: String
)

data class RegisterResponse(
    val success: Boolean,
    val message: String?
)

// Persona (DNI validation)
data class PersonResponse(
    val dni: String,
    val name: String,
    @SerializedName("last_name")
    val lastName: String,
    @SerializedName("fe_nac")
    val fechaNacimiento: String
)

// Usuario
data class Usuario(
    val id: Int,
    val dni: String,
    val correo: String,
    val numero: String,
    @SerializedName("creado_en")
    val creadoEn: String
)

// Moneda (Saldo)
data class Moneda(
    val id: Int,
    val dni: String,
    val numero: String,
    val saldo: Double
)

// Movimiento
data class Movimiento(
    val id: Int,
    val tipo: String,
    val monto: Double,
    val descripcion: String,
    val fecha: String,
    @SerializedName("saldo_resultante")
    val saldoResultante: Double,
    val referencia: String?,
    @SerializedName("contraparte_numero")
    val contraparteNumero: String?
)

// Transaccion Input
data class TxnIn(
    @SerializedName("usuario_id")
    val usuarioId: Int,
    val tipo: String,
    val monto: Double,
    val descripcion: String,
    val referencia: String? = null
)

// Transferencia
data class TransferenciaRequest(
    val remitente_numero: String,
    val clave: String,
    val destinatario_numero: String,
    val monto: Double,
    val descripcion: String
)

data class TransferenciaResponse(
    val success: Boolean,
    val message: String?
)

// Recarga
data class RecargaRequest(
    val numero: String,
    val monto: Double
)

data class RecargaResponse(
    val success: Boolean,
    val message: String?
)

// Dispositivo (FCM Token)
data class DispositivoRequest(
    val dni: String,
    @SerializedName("fcm_token")
    val fcmToken: String
)

// Modelos para la API Central
data class CentralWalletsResponse(
    val success: Boolean,
    val data: List<CentralWallet>
)

data class CentralWalletDetailsResponse(
    val found: Boolean,
    val identifier: String,
    @SerializedName("wallets_disponibles")
    val walletsDisponibles: List<CentralWallet>
)

data class CentralWallet(
    @SerializedName("wallet_uuid")
    val walletUUID: String?,
    @SerializedName("user_name")
    val userName: String?,
    @SerializedName("app_name")
    val appName: String?,
    @SerializedName("user_identifier")
    val userIdentifier: String?
)

data class CentralTransferRequest(
    val fromIdentifier: String,
    val toIdentifier: String,
    val toAppName: String,
    val monto: Double,
    val descripcion: String
)

data class CentralTransferResponse(
    val success: Boolean,
    val status: String?,
    val centralTransactionId: String?,
    val message: String?
)
