package com.nicolas.microinternships.core.domain.repository

import com.nicolas.microinternships.core.domain.model.DomainResult
import com.nicolas.microinternships.core.domain.model.Usuario
import kotlinx.coroutines.flow.Flow

/**
 * Puerto del dominio para autenticación local.
 * Modela el caso de uso de un MVP educativo sin backend real:
 * usuarios y contraseñas (hash) viven en Room.
 */
interface AuthRepository {
    fun observeCurrentUser(): Flow<Usuario?>
    suspend fun currentUser(): Usuario?
    suspend fun login(email: String, password: String): DomainResult<Usuario>
    suspend fun register(
        nombre: String,
        email: String,
        universidad: String,
        password: String
    ): DomainResult<Usuario>
    suspend fun logout()
}
