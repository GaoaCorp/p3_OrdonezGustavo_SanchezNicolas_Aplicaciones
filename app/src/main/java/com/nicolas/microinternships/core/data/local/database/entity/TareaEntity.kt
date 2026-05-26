package com.nicolas.microinternships.core.data.local.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tareas",
    indices = [Index("publicadorId"), Index("categoria"), Index("completada")]
)
data class TareaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val pago: Long,
    val publicadorId: Long,
    val publicadorNombre: String,
    val completada: Boolean,
    val createdAt: Long
)
