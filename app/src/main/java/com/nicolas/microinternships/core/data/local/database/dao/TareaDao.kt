package com.nicolas.microinternships.core.data.local.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nicolas.microinternships.core.data.local.database.entity.TareaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TareaDao {

    @Query("SELECT * FROM tareas ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<TareaEntity>>

    @Query("SELECT * FROM tareas WHERE categoria = :categoria ORDER BY createdAt DESC")
    fun observeByCategoria(categoria: String): Flow<List<TareaEntity>>

    @Query("SELECT * FROM tareas WHERE publicadorId = :publicadorId ORDER BY createdAt DESC")
    fun observeByPublicador(publicadorId: Long): Flow<List<TareaEntity>>

    @Query("SELECT * FROM tareas WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TareaEntity?

    @Query("SELECT COUNT(*) FROM tareas")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TareaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<TareaEntity>)

    @Update
    suspend fun update(entity: TareaEntity)

    @Query("UPDATE tareas SET completada = NOT completada WHERE id = :id")
    suspend fun toggleCompletada(id: Long)

    @Query("DELETE FROM tareas WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Delete
    suspend fun delete(entity: TareaEntity)
}
