package com.example.proyect0.data

import android.content.Context

class SesionManager(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("sesion", Context.MODE_PRIVATE)

    fun guardarSesion(token: String, idUsuario: Int) {
        prefs.edit()
            .putString("token", token)
            .putInt("id_usuario", idUsuario)
            .apply()
    }

    fun obtenerToken(): String? = prefs.getString("token", null)

    fun obtenerIdUsuario(): Int = prefs.getInt("id_usuario", -1)

    fun haySesion(): Boolean = obtenerToken() != null

    fun cerrarSesion() {
        prefs.edit().remove("token").remove("id_usuario").apply()
    }
}

