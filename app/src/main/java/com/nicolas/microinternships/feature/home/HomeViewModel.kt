package com.nicolas.microinternships.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nicolas.microinternships.core.domain.model.Categoria
import com.nicolas.microinternships.core.domain.model.Tarea
import com.nicolas.microinternships.core.domain.model.Usuario
import com.nicolas.microinternships.core.domain.usecase.GetTareasUseCase
import com.nicolas.microinternships.core.domain.usecase.ObserveCurrentUserUseCase
import com.nicolas.microinternships.core.ui.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getTareas: GetTareasUseCase,
    observeCurrentUser: ObserveCurrentUserUseCase
) : ViewModel() {

    val currentUser: StateFlow<Usuario?> =
        observeCurrentUser().stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _selectedCategory = MutableStateFlow<Categoria?>(null)
    val selectedCategory: StateFlow<Categoria?> = _selectedCategory.asStateFlow()

    private val _state = MutableStateFlow<UiState<List<Tarea>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Tarea>>> = _state.asStateFlow()

    init { observeTareas() }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeTareas() {
        _selectedCategory
            .flatMapLatest { cat -> getTareas(cat) }
            .onEach { list -> _state.value = UiState.Success(list) }
            .catch { e -> _state.value = UiState.Error(e.message ?: "Error desconocido") }
            .launchIn(viewModelScope)
    }

    fun setCategory(cat: Categoria?) { _selectedCategory.value = cat }
}
