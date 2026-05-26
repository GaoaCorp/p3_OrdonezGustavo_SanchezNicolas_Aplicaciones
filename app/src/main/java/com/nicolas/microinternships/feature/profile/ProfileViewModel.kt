package com.nicolas.microinternships.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nicolas.microinternships.core.domain.model.Tarea
import com.nicolas.microinternships.core.domain.model.Usuario
import com.nicolas.microinternships.core.domain.repository.TareaRepository
import com.nicolas.microinternships.core.domain.usecase.LogoutUseCase
import com.nicolas.microinternships.core.domain.usecase.ObserveCurrentUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val user: Usuario? = null,
    val published: Int = 0,
    val completed: Int = 0,
    val earnings: Long = 0L
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    observeCurrentUser: ObserveCurrentUserUseCase,
    tareaRepo: TareaRepository,
    private val logout: LogoutUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    private val _loggedOut = MutableStateFlow(false)
    val loggedOut: StateFlow<Boolean> = _loggedOut.asStateFlow()

    val currentUser: StateFlow<Usuario?> =
        observeCurrentUser().stateIn(viewModelScope, SharingStarted.Eagerly, null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val tareasFlow = observeCurrentUser()
        .flatMapLatest { u ->
            if (u == null) flowOf(emptyList()) else tareaRepo.observeTareasByPublicador(u.id)
        }

    init {
        observeCurrentUser()
            .onEach { user -> _state.value = _state.value.copy(user = user) }
            .launchIn(viewModelScope)
        tareasFlow
            .onEach { list ->
                _state.value = _state.value.copy(
                    published = list.size,
                    completed = list.count { it.completada },
                    earnings = list.filter { it.completada }.sumOf(Tarea::pago)
                )
            }
            .launchIn(viewModelScope)
    }

    fun doLogout() {
        viewModelScope.launch {
            logout()
            _loggedOut.value = true
        }
    }
}
