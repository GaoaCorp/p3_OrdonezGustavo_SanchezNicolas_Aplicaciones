package com.nicolas.microinternships.core.domain.usecase

import com.nicolas.microinternships.core.domain.model.DomainError
import com.nicolas.microinternships.core.domain.model.DomainResult
import com.nicolas.microinternships.core.domain.model.Tarea
import com.nicolas.microinternships.core.domain.repository.AuthRepository
import com.nicolas.microinternships.core.domain.repository.TareaRepository
import javax.inject.Inject

class AddTareaUseCase @Inject constructor(
    private val tareaRepository: TareaRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        titulo: String,
        descripcion: String,
        categoria: com.nicolas.microinternships.core.domain.model.Categoria,
        pago: Long
    ): DomainResult<Long> {
        val user = authRepository.currentUser()
            ?: return DomainResult.Failure(DomainError.NotAuthenticated)
        val tarea = Tarea(
            titulo = titulo.trim(),
            descripcion = descripcion.trim(),
            categoria = categoria,
            pago = pago,
            publicadorId = user.id,
            publicadorNombre = user.nombre
        )
        if (!tarea.isValid()) return DomainResult.Failure(DomainError.TareaInvalid)
        val id = tareaRepository.addTarea(tarea)
        return DomainResult.Success(id)
    }
}
