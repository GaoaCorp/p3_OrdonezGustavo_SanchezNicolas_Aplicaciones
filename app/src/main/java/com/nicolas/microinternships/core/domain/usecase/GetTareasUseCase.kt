package com.nicolas.microinternships.core.domain.usecase

import com.nicolas.microinternships.core.domain.model.Categoria
import com.nicolas.microinternships.core.domain.model.Tarea
import com.nicolas.microinternships.core.domain.repository.TareaRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTareasUseCase @Inject constructor(
    private val repository: TareaRepository
) {
    operator fun invoke(categoria: Categoria? = null): Flow<List<Tarea>> =
        if (categoria == null) repository.observeTareas()
        else repository.observeTareasByCategoria(categoria)
}
