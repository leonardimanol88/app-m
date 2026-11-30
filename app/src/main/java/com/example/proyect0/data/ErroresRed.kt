package com.example.proyect0.data

import retrofit2.HttpException
import java.io.IOException

fun mensajeDeConexion(error: Throwable): String = when {
    error is HttpException && error.code() == 401 -> "Tu sesión expiró. Cierra sesión y vuelve a entrar."
    error is HttpException -> "El servidor respondió con un error (${error.code()})."
    error is IOException -> "No se pudo conectar con el servidor."
    else -> "Ocurrió un error inesperado."
}