package com.nicolas.microinternships.feature.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nicolas.microinternships.core.domain.model.DomainError
import com.nicolas.microinternships.core.domain.model.DomainResult
import com.nicolas.microinternships.core.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val nombre: String = "",
    val email: String = "",
    val universidad: String = "",
    val password: String = "",
    val passwordConfirm: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val register: RegisterUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    fun onNombre(v: String) = _state.update { it.copy(nombre = v, error = null) }
    fun onEmail(v: String) = _state.update { it.copy(email = v, error = null) }
    fun onUniversidad(v: String) = _state.update { it.copy(universidad = v, error = null) }
    fun onPassword(v: String) = _state.update { it.copy(password = v, error = null) }
    fun onPasswordConfirm(v: String) = _state.update { it.copy(passwordConfirm = v, error = null) }

    fun submit() {
        val s = _state.value
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            val res = register(s.nombre, s.email, s.universidad, s.password, s.passwordConfirm)
            when (res) {
                is DomainResult.Success ->
                    _state.update { it.copy(loading = false, success = true) }
                is DomainResult.Failure ->
                    _state.update { it.copy(loading = false, error = errorMsg(res.error)) }
            }
        }
    }

    private fun errorMsg(e: DomainError): String = when (e) {
        DomainError.EmptyFields -> "Todos los campos son obligatorios"
        DomainError.InvalidEmail -> "Correo no válido"
        DomainError.PasswordTooShort -> "La contraseña debe tener al menos 6 caracteres"
        DomainError.EmailAlreadyTaken -> "Ese correo ya está registrado"
        else -> e.message
    }
}
