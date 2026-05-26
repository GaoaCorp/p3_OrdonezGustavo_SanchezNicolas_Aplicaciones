package com.nicolas.microinternships.feature.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nicolas.microinternships.core.domain.model.Categoria
import com.nicolas.microinternships.core.domain.model.DomainResult
import com.nicolas.microinternships.core.domain.usecase.AddTareaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddTareaUiState(
    val titulo: String = "",
    val descripcion: String = "",
    val categoria: Categoria = Categoria.DISENO,
    val pago: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

@HiltViewModel
class AddTareaViewModel @Inject constructor(
    private val addTarea: AddTareaUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AddTareaUiState())
    val state: StateFlow<AddTareaUiState> = _state.asStateFlow()

    fun onTitulo(v: String) = _state.update { it.copy(titulo = v, error = null) }
    fun onDescripcion(v: String) = _state.update { it.copy(descripcion = v, error = null) }
    fun onCategoria(c: Categoria) = _state.update { it.copy(categoria = c) }
    fun onPago(v: String) = _state.update { it.copy(pago = v.filter { ch -> ch.isDigit() }, error = null) }

    fun submit() {
        val s = _state.value
        if (s.titulo.isBlank()) { _state.update { it.copy(error = "El título es obligatorio") }; return }
        if (s.descripcion.isBlank()) { _state.update { it.copy(error = "La descripción es obligatoria") }; return }
        val pago = s.pago.toLongOrNull()
        if (pago == null || pago <= 0L) {
            _state.update { it.copy(error = "Ingresa un valor de pago válido") }; return
        }
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val res = addTarea(s.titulo, s.descripcion, s.categoria, pago)) {
                is DomainResult.Success ->
                    _state.update { it.copy(loading = false, success = true) }
                is DomainResult.Failure ->
                    _state.update { it.copy(loading = false, error = res.error.message) }
            }
        }
    }
}
