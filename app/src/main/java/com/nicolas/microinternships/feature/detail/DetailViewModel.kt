package com.nicolas.microinternships.feature.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nicolas.microinternships.core.domain.model.Tarea
import com.nicolas.microinternships.core.domain.usecase.DeleteTareaUseCase
import com.nicolas.microinternships.core.domain.usecase.GetTareaByIdUseCase
import com.nicolas.microinternships.core.domain.usecase.ObserveCurrentUserUseCase
import com.nicolas.microinternships.core.domain.usecase.ToggleCompletadaUseCase
import com.nicolas.microinternships.core.ui.state.UiState
import com.nicolas.microinternships.navigation.Destinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getTareaById: GetTareaByIdUseCase,
    private val toggleCompletada: ToggleCompletadaUseCase,
    private val deleteTarea: DeleteTareaUseCase,
    observeCurrentUser: ObserveCurrentUserUseCase
) : ViewModel() {

    private val id: Long = savedStateHandle.get<Long>(Destinations.Detail.ARG_ID) ?: 0L

    val currentUserId = observeCurrentUser()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _state = MutableStateFlow<UiState<Tarea>>(UiState.Loading)
    val state: StateFlow<UiState<Tarea>> = _state.asStateFlow()

    private val _deleted = MutableStateFlow(false)
    val deleted: StateFlow<Boolean> = _deleted.asStateFlow()

    init { reload() }

    private fun reload() {
        viewModelScope.launch {
            val t = getTareaById(id)
            _state.value = if (t != null) UiState.Success(t)
                else UiState.Error("Tarea no encontrada")
        }
    }

    fun toggle() {
        viewModelScope.launch {
            toggleCompletada(id)
            reload()
        }
    }

    fun delete() {
        viewModelScope.launch {
            deleteTarea(id)
            _deleted.value = true
        }
    }
}
