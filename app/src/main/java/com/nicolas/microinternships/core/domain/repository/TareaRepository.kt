package com.nicolas.microinternships.core.domain.repository

import com.nicolas.microinternships.core.domain.model.Categoria
import com.nicolas.microinternships.core.domain.model.Tarea
import kotlinx.coroutines.flow.Flow

/**
 * Puerto del dominio para la persistencia de [Tarea].
 * La implementación vive en la capa data y queda invisible para el dominio.
 */
interface TareaRepository {
    fun observeTareas(): Flow<List<Tarea>>
    fun observeTareasByCategoria(categoria: Categoria): Flow<List<Tarea>>
    fun observeTareasByPublicador(publicadorId: Long): Flow<List<Tarea>>
    suspend fun getTareaById(id: Long): Tarea?
    suspend fun addTarea(tarea: Tarea): Long
    suspend fun updateTarea(tarea: Tarea)
    suspend fun deleteTarea(id: Long)
    suspend fun toggleCompletada(id: Long)
}
