package com.example.proyect0.data

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @POST("registro")
    suspend fun registro(@Body body: CredencialesRequest): MensajeResponse

    @POST("login")
    suspend fun login(@Body body: CredencialesRequest): LoginResponse

    @GET("perfil")
    suspend fun perfil(): PerfilResponse

    @PUT("perfil")
    suspend fun actualizarPresupuesto(@Body body: PresupuestoRequest): MensajeResponse

    @GET("cargas")
    suspend fun cargas(
        @Query("desde") desde: Long? = null,
        @Query("hasta") hasta: Long? = null
    ): List<CargaDto>

    @POST("cargas")
    suspend fun crearCarga(@Body body: CargaRequest): CargaDto

    @DELETE("cargas/{id}")
    suspend fun borrarCarga(@Path("id") id: Int)

}