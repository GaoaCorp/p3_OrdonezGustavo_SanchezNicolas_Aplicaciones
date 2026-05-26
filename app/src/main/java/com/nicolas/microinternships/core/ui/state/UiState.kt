package com.nicolas.microinternships.core.ui.state

/**
 * Tres estados canónicos de UI: Loading, Success, Error.
 * Definidos en ADR-001 (Single Source of Truth para presentación).
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
