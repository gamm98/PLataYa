package com.example.plataya.data.api

import com.example.plataya.data.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("login/check")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("usuarios")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("registrar-dispositivo")
    suspend fun registrarDispositivo(@Body request: DispositivoRequest): Response<Unit>

    @POST("transacciones")
    suspend fun createTransaction(@Body txnIn: TxnIn): Response<Unit> // Asumiendo que no necesitas un cuerpo en la respuesta

    @GET("listusuarios")
    suspend fun getUsuarios(): Response<List<Usuario>>

    @Headers("Cache-Control: no-cache")
    @GET("monedas")
    suspend fun getMonedas(): Response<List<Moneda>>

    @Headers("Cache-control: no-cache")
    @GET("movimientos")
    suspend fun getMovimientos(
        @Query("usuario_numero") usuarioNumero: String,
        @Query("limit") limit: Int = 10
    ): Response<List<Movimiento>>

    @POST("transferir")
    suspend fun transferir(@Body request: TransferenciaRequest): Response<TransferenciaResponse>

    @POST("recargar")
    suspend fun recargar(@Body request: RecargaRequest): Response<RecargaResponse>
}

interface DniApiService {
    @GET("persons")
    suspend fun getPersonByDni(@Query("q") dni: String): Response<PersonResponse>
}