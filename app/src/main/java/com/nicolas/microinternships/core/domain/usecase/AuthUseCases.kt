package com.nicolas.microinternships.core.domain.usecase

import com.nicolas.microinternships.core.domain.model.DomainResult
import com.nicolas.microinternships.core.domain.model.Usuario
import com.nicolas.microinternships.core.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): DomainResult<Usuario> =
        repository.login(email.trim().lowercase(), password)
}

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(
        nombre: String,
        email: String,
        universidad: String,
        password: String,
        passwordConfirm: String
    ): DomainResult<Usuario> {
        if (password != passwordConfirm) {
            return DomainResult.Failure(
                com.nicolas.microinternships.core.domain.model.DomainError.Unknown(
                    "Las contraseñas no coinciden"
                )
            )
        }
        return repository.register(
            nombre = nombre.trim(),
            email = email.trim().lowercase(),
            universidad = universidad.trim(),
            password = password
        )
    }
}

class LogoutUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke() = repository.logout()
}

class ObserveCurrentUserUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke(): Flow<Usuario?> = repository.observeCurrentUser()
}
