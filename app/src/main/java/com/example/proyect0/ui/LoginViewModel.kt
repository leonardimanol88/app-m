package com.example.proyect0.ui

import retrofit2.HttpException
import androidx.annotation.RequiresExtension
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyect0.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

class LoginViewModel(private val repository: UsuarioRepository) : ViewModel() {

    //  variable que guardará el estado del login para que la Vista reaccione
    // inactivo, cargando exito o error
    private val _mensajeLogin = MutableStateFlow("")
    val mensajeLogin: StateFlow<String> = _mensajeLogin.asStateFlow()

    fun verificarCredenciales(usuario: String, contrasena: String) {
        if (usuario.isBlank() || contrasena.isBlank()) {
            _mensajeLogin.value = "Por favor, llena todos los campos"
            return
        }

        viewModelScope.launch {
            _mensajeLogin.value = "Verificando..."

            repository.login(usuario, contrasena).fold(
                onSuccess = { _mensajeLogin.value = "¡Bienvenido, ${it.nombreUsuario}!" },
                onFailure = { _mensajeLogin.value = mensajeDeError(it) }
            )
        }
    }

    fun registrarUsuario(usuario: String, contrasena: String) {
        if (usuario.isBlank() || contrasena.isBlank()) {
            _mensajeLogin.value = "Por favor, llena los campos para registrarte"
            return
        }

        viewModelScope.launch {
            _mensajeLogin.value = "Registrando..."

            repository.registrar(usuario, contrasena).fold(
                onSuccess = { _mensajeLogin.value = "Registro exitoso, ya puedes iniciar sesión." },
                onFailure = { _mensajeLogin.value = mensajeDeError(it) }
            )
        }
    }

    private fun mensajeDeError(error: Throwable): String = when {
        error is HttpException && error.code() == 401 -> "Usuario o contraseña incorrectos"
        error is HttpException && error.code() == 409 -> "Ese usuario ya existe"
        error is HttpException && error.code() == 400 -> "Revisa los datos (la contraseña necesita mínimo 4 caracteres)"
        error is IOException -> "No se pudo conectar con el servidor"
        else -> "Ocurrió un error inesperado"
    }

    fun limpiarMensaje() {
        _mensajeLogin.value = ""
    }

}