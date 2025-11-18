package com.example.plataya.data.api

import com.example.plataya.data.models.CentralTransferRequest
import com.example.plataya.data.models.CentralTransferResponse
import com.example.plataya.data.models.CentralWalletDetailsResponse
import com.example.plataya.data.models.CentralWalletsResponse
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface CentralApiService {
    @GET("api/v1/wallets")
    suspend fun getWallets(@Header("X-API-Token") token: String): Response<CentralWalletsResponse>

    @GET("api/v1/wallets/{identifier}")
    suspend fun getWalletDetails(
        @Header("X-API-Token") token: String,
        @Path("identifier") identifier: String
    ): Response<CentralWalletDetailsResponse>

    @POST("api/v1/transfer")
    suspend fun transferToOther(
        @Header("X-API-Token") token: String,
        @Body request: CentralTransferRequest
    ): Response<CentralTransferResponse>
}

fun createCentralApiService(): CentralApiService {
    val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    val retrofit = Retrofit.Builder()
        .baseUrl("https://billetera-central-api.onrender.com/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    return retrofit.create(CentralApiService::class.java)
}
