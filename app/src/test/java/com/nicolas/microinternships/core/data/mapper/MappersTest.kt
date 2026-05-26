package com.nicolas.microinternships.core.data.mapper

import com.nicolas.microinternships.core.data.local.database.entity.TareaEntity
import com.nicolas.microinternships.core.data.local.database.entity.UsuarioEntity
import com.nicolas.microinternships.core.domain.model.Categoria
import com.nicolas.microinternships.core.domain.model.Tarea
import org.junit.Assert.assertEquals
import org.junit.Test

class MappersTest {

    @Test
    fun `TareaEntity maps to domain preserving all fields`() {
        val entity = TareaEntity(
            id = 42L, titulo = "Tut", descripcion = "d",
            categoria = "TUTORIA", pago = 50_000L,
            publicadorId = 7L, publicadorNombre = "G",
            completada = true, createdAt = 1234L
        )
        val domain = entity.toDomain()
        assertEquals(42L, domain.id)
        assertEquals("Tut", domain.titulo)
        assertEquals(Categoria.TUTORIA, domain.categoria)
        assertEquals(50_000L, domain.pago)
        assertEquals(true, domain.completada)
    }

    @Test
    fun `domain Tarea maps to entity preserving all fields`() {
        val domain = Tarea(
            id = 9L, titulo = "P", descripcion = "x",
            categoria = Categoria.PROGRAMACION, pago = 100_000L,
            publicadorId = 3L, publicadorNombre = "N",
            completada = false, createdAt = 5L
        )
        val entity = domain.toEntity()
        assertEquals(9L, entity.id)
        assertEquals("PROGRAMACION", entity.categoria)
        assertEquals(100_000L, entity.pago)
    }

    @Test
    fun `UsuarioEntity maps to domain dropping passwordHash`() {
        val entity = UsuarioEntity(
            id = 1L, nombre = "Test", email = "t@x.co",
            universidad = "UDES", passwordHash = "secret",
            createdAt = 0L
        )
        val domain = entity.toDomain()
        assertEquals(1L, domain.id)
        assertEquals("Test", domain.nombre)
        assertEquals("t@x.co", domain.email)
        assertEquals("UDES", domain.universidad)
    }

    @Test
    fun `unknown categoria string maps to OTRO`() {
        val entity = TareaEntity(
            id = 1L, titulo = "x", descripcion = "y",
            categoria = "INVALID_VALUE", pago = 1L,
            publicadorId = 1L, publicadorNombre = "p",
            completada = false, createdAt = 0L
        )
        assertEquals(Categoria.OTRO, entity.toDomain().categoria)
    }
}
