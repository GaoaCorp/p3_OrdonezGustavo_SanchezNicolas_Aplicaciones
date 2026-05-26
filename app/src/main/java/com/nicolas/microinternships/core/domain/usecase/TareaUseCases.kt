package com.nicolas.microinternships.core.domain.usecase

import com.nicolas.microinternships.core.domain.model.Tarea
import com.nicolas.microinternships.core.domain.repository.TareaRepository
import javax.inject.Inject

class GetTareaByIdUseCase @Inject constructor(
    private val repository: TareaRepository
) {
    suspend operator fun invoke(id: Long): Tarea? = repository.getTareaById(id)
}

class ToggleCompletadaUseCase @Inject constructor(
    private val repository: TareaRepository
) {
    suspend operator fun invoke(id: Long) = repository.toggleCompletada(id)
}

class DeleteTareaUseCase @Inject constructor(
    private val repository: TareaRepository
) {
    suspend operator fun invoke(id: Long) = repository.deleteTarea(id)
}
