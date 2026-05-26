package com.nicolas.microinternships.core.domain.model

/**
 * Result envoltorio para resultados de operaciones de dominio.
 * Modela explícitamente éxito y fallo, evitando excepciones no controladas
 * en la capa de presentación.
 */
sealed class DomainResult<out T> {
    data class Success<T>(val data: T) : DomainResult<T>()
    data class Failure(val error: DomainError) : DomainResult<Nothing>()
}

sealed class DomainError(val message: String) {
    data object InvalidCredentials : DomainError("Correo o contraseña incorrectos")
    data object EmailAlreadyTaken : DomainError("Ese correo ya está registrado")
    data object InvalidEmail : DomainError("Correo no válido")
    data object PasswordTooShort : DomainError("La contraseña debe tener al menos 6 caracteres")
    data object EmptyFields : DomainError("Todos los campos son obligatorios")
    data object NotAuthenticated : DomainError("Sesión no iniciada")
    data object TareaInvalid : DomainError("La tarea no cumple las reglas mínimas")
    data class Unknown(val cause: String) : DomainError("Error desconocido: $cause")
}
