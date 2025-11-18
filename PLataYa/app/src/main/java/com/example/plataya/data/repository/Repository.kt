package com.example.plataya.data.repository

import com.example.plataya.data.api.RetrofitClient
import com.example.plataya.data.models.*
import org.json.JSONObject
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter

class Repository {

    private val apiService = RetrofitClient.apiService
    private val dniApiService = RetrofitClient.dniApiService

    suspend fun login(dni: String, clave: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(dni, clave))
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()!!)
            } else {
                var errorMessage = "Error en login"
                response.errorBody()?.string()?.let {
                    try {
                        val errorObj = JSONObject(it)
                        errorMessage = errorObj.getString("message")
                    } catch (_: Exception) {
                    }
                }
                if (errorMessage == "Error en login") {
                    errorMessage = response.body()?.message ?: "Error en login"
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun crearTransaccion(txnIn: TxnIn): Result<Unit> {
        return try {
            val response = apiService.createTransaction(txnIn)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error al crear la transacción"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registrarDispositivo(dni: String, fcmToken: String): Result<Unit> {
        return try {
            val response = apiService.registrarDispositivo(DispositivoRequest(dni, fcmToken))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error al registrar dispositivo"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun validateAge(dni: String): Result<Boolean> {
        return try {
            val response = dniApiService.getPersonByDni(dni)
            if (response.isSuccessful) {
                val person = response.body()
                if (person != null) {
                    val edad = calcularEdad(person.fechaNacimiento)
                    if (edad >= 18) {
                        Result.success(true)
                    } else {
                        Result.failure(Exception("Debe ser mayor de 18 años"))
                    }
                } else {
                    Result.failure(Exception("DNI no encontrado"))
                }
            } else {
                Result.failure(Exception("Error al validar DNI"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun calcularEdad(fechaNacimiento: String): Int {
        return try {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val birthDate = LocalDate.parse(fechaNacimiento, formatter)
            Period.between(birthDate, LocalDate.now()).years
        } catch (e: Exception) {
            0
        }
    }

    suspend fun register(dni: String, correo: String, numero: String, clave: String): Result<Boolean> {
        return try {
            val response = apiService.register(RegisterRequest(dni, correo, numero, clave))
            if (response.isSuccessful) { // If status code is 2xx, it's a success
                Result.success(true)
            } else {
                var errorMessage = "Error en registro"
                response.errorBody()?.string()?.let {
                    try {
                        val errorObj = JSONObject(it)
                        errorMessage = errorObj.getString("message")
                    } catch (_: Exception) {
                        // Keep default error message if parsing fails
                    }
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getUsuarios(): Result<List<Usuario>> {
        return try {
            val response = apiService.getUsuarios()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Error al obtener usuarios"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getNumeroByDni(dni: String): Result<String> {
        return try {
            val response = apiService.getUsuarios()
            if (response.isSuccessful) {
                val usuario = response.body()?.find { it.dni == dni }
                if (usuario != null) {
                    Result.success(usuario.numero)
                } else {
                    Result.failure(Exception("Usuario no encontrado"))
                }
            } else {
                Result.failure(Exception("Error al obtener usuarios"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSaldo(dni: String): Result<Double> {
        return try {
            val response = apiService.getMonedas()
            if (response.isSuccessful) {
                val moneda = response.body()?.find { it.dni == dni }
                Result.success(moneda?.saldo ?: 0.0)
            } else {
                Result.failure(Exception("Error al obtener saldo"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMovimientos(numero: String): Result<List<Movimiento>> {
        return try {
            val response = apiService.getMovimientos(numero)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Error al obtener movimientos"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun transferir(
        remitenteNumero: String,
        clave: String,
        destinatarioNumero: String,
        monto: Double,
        descripcion: String
    ): Result<Boolean> {
        return try {
            val request = TransferenciaRequest(
                remitenteNumero, clave, destinatarioNumero, monto, descripcion
            )
            val response = apiService.transferir(request)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                var errorMessage = "Error en transferencia"
                response.errorBody()?.string()?.let {
                    try {
                        val errorObj = JSONObject(it)
                        errorMessage = errorObj.getString("message")
                    } catch (_: Exception) {}
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun recargar(numero: String, monto: Double): Result<Boolean> {
        return try {
            val response = apiService.recargar(RecargaRequest(numero, monto))
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                var errorMessage = "Error en recarga"
                response.errorBody()?.string()?.let {
                    try {
                        val errorObj = JSONObject(it)
                        errorMessage = errorObj.getString("message")
                    } catch (_: Exception) {}
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPersonInfo(dni: String): Result<PersonResponse> {
        return try {
            val response = dniApiService.getPersonByDni(dni)
            if (response.isSuccessful) {
                val person = response.body()
                if (person != null) {
                    Result.success(person)
                } else {
                    Result.failure(Exception("Persona no encontrada"))
                }
            } else {
                Result.failure(Exception("Error al obtener información"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}