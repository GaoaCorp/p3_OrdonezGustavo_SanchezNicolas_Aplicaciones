package com.nicolas.microinternships.feature.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nicolas.microinternships.core.domain.model.DomainError
import com.nicolas.microinternships.core.domain.model.DomainResult
import com.nicolas.microinternships.core.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val login: LoginUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onEmail(v: String) = _state.update { it.copy(email = v, error = null) }
    fun onPassword(v: String) = _state.update { it.copy(password = v, error = null) }

    fun submit() {
        val s = _state.value
        if (s.email.isBlank() || s.password.isBlank()) {
            _state.update { it.copy(error = "Completa todos los campos") }
            return
        }
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val res = login(s.email, s.password)) {
                is DomainResult.Success ->
                    _state.update { it.copy(loading = false, success = true) }
                is DomainResult.Failure ->
                    _state.update { it.copy(loading = false, error = errorMsg(res.error)) }
            }
        }
    }

    private fun errorMsg(e: DomainError): String = when (e) {
        DomainError.InvalidCredentials -> "Correo o contraseña incorrectos"
        DomainError.EmptyFields -> "Completa todos los campos"
        else -> e.message
    }
}
