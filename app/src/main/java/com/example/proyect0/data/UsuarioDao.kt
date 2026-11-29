package com.example.proyect0.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface UsuarioDao {
    // guardar insertar nuevo usuario
    @Insert
    suspend fun registrarUsuario(usuario: Usuario): Long


    @Query("SELECT * FROM usuarios_table WHERE nombreUsuario = :usuario AND contrasena = :pass")
    suspend fun iniciarSesion(usuario: String, pass: String): Usuario?


    @Query("SELECT * FROM usuarios_table WHERE id = :id")
    suspend fun obtenerPorId(id: Int): Usuario?

    @Query("UPDATE usuarios_table SET presupuestoMensual = :monto WHERE id = :id")
    suspend fun actualizarPresupuesto(id: Int, monto: Double)
}