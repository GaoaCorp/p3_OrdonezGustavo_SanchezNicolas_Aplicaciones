package com.nicolas.microinternships.core.data.repository

import com.nicolas.microinternships.core.data.local.database.dao.UsuarioDao
import com.nicolas.microinternships.core.data.local.database.entity.UsuarioEntity
import com.nicolas.microinternships.core.data.mapper.toDomain
import com.nicolas.microinternships.core.data.session.PasswordHasher
import com.nicolas.microinternships.core.data.session.SessionManager
import com.nicolas.microinternships.core.domain.model.DomainError
import com.nicolas.microinternships.core.domain.model.DomainResult
import com.nicolas.microinternships.core.domain.model.Usuario
import com.nicolas.microinternships.core.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val usuarioDao: UsuarioDao,
    private val session: SessionManager
) : AuthRepository {

    override fun observeCurrentUser(): Flow<Usuario?> =
        session.currentUserId.map { id ->
            if (id == null) null else usuarioDao.findById(id)?.toDomain()
        }

    override suspend fun currentUser(): Usuario? {
        val id = session.currentUserId.first() ?: return null
        return usuarioDao.findById(id)?.toDomain()
    }

    override suspend fun login(email: String, password: String): DomainResult<Usuario> {
        if (email.isBlank() || password.isBlank()) {
            return DomainResult.Failure(DomainError.EmptyFields)
        }
        val entity = usuarioDao.findByEmail(email)
            ?: return DomainResult.Failure(DomainError.InvalidCredentials)
        if (!PasswordHasher.verify(password, entity.passwordHash)) {
            return DomainResult.Failure(DomainError.InvalidCredentials)
        }
        session.setCurrentUserId(entity.id)
        return DomainResult.Success(entity.toDomain())
    }

    override suspend fun register(
        nombre: String,
        email: String,
        universidad: String,
        password: String
    ): DomainResult<Usuario> {
        if (nombre.isBlank() || email.isBlank() || universidad.isBlank() || password.isBlank()) {
            return DomainResult.Failure(DomainError.EmptyFields)
        }
        if (!isValidEmail(email)) return DomainResult.Failure(DomainError.InvalidEmail)
        if (password.length < 6) return DomainResult.Failure(DomainError.PasswordTooShort)
        if (usuarioDao.findByEmail(email) != null) {
            return DomainResult.Failure(DomainError.EmailAlreadyTaken)
        }
        val entity = UsuarioEntity(
            nombre = nombre,
            email = email,
            universidad = universidad,
            passwordHash = PasswordHasher.hash(password),
            createdAt = System.currentTimeMillis()
        )
        val id = usuarioDao.insert(entity)
        session.setCurrentUserId(id)
        return DomainResult.Success(entity.copy(id = id).toDomain())
    }

    override suspend fun logout() {
        session.clear()
    }

    private fun isValidEmail(email: String): Boolean =
        email.matches(Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
}
