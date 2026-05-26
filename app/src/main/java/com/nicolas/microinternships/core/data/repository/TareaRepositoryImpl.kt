package com.nicolas.microinternships.core.data.repository

import com.nicolas.microinternships.core.data.local.database.dao.TareaDao
import com.nicolas.microinternships.core.data.mapper.toDomain
import com.nicolas.microinternships.core.data.mapper.toEntity
import com.nicolas.microinternships.core.domain.model.Categoria
import com.nicolas.microinternships.core.domain.model.Tarea
import com.nicolas.microinternships.core.domain.repository.TareaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TareaRepositoryImpl @Inject constructor(
    private val dao: TareaDao
) : TareaRepository {

    override fun observeTareas(): Flow<List<Tarea>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeTareasByCategoria(categoria: Categoria): Flow<List<Tarea>> =
        dao.observeByCategoria(categoria.name).map { list -> list.map { it.toDomain() } }

    override fun observeTareasByPublicador(publicadorId: Long): Flow<List<Tarea>> =
        dao.observeByPublicador(publicadorId).map { list -> list.map { it.toDomain() } }

    override suspend fun getTareaById(id: Long): Tarea? =
        dao.getById(id)?.toDomain()

    override suspend fun addTarea(tarea: Tarea): Long =
        dao.insert(tarea.toEntity())

    override suspend fun updateTarea(tarea: Tarea) =
        dao.update(tarea.toEntity())

    override suspend fun deleteTarea(id: Long) =
        dao.deleteById(id)

    override suspend fun toggleCompletada(id: Long) =
        dao.toggleCompletada(id)
}
