package com.nicolas.microinternships.core.data.mapper

import com.nicolas.microinternships.core.data.local.database.entity.TareaEntity
import com.nicolas.microinternships.core.data.local.database.entity.UsuarioEntity
import com.nicolas.microinternships.core.domain.model.Categoria
import com.nicolas.microinternships.core.domain.model.Tarea
import com.nicolas.microinternships.core.domain.model.Usuario

fun TareaEntity.toDomain(): Tarea = Tarea(
    id = id,
    titulo = titulo,
    descripcion = descripcion,
    categoria = Categoria.fromString(categoria),
    pago = pago,
    publicadorId = publicadorId,
    publicadorNombre = publicadorNombre,
    completada = completada,
    createdAt = createdAt
)

fun Tarea.toEntity(): TareaEntity = TareaEntity(
    id = id,
    titulo = titulo,
    descripcion = descripcion,
    categoria = categoria.name,
    pago = pago,
    publicadorId = publicadorId,
    publicadorNombre = publicadorNombre,
    completada = completada,
    createdAt = createdAt
)

fun UsuarioEntity.toDomain(): Usuario = Usuario(
    id = id,
    nombre = nombre,
    email = email,
    universidad = universidad,
    createdAt = createdAt
)
