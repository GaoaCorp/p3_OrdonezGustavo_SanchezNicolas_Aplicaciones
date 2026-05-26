package com.nicolas.microinternships.core.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TareaTest {

    private fun newTarea(
        titulo: String = "Test",
        descripcion: String = "desc",
        pago: Long = 1000L
    ) = Tarea(
        titulo = titulo, descripcion = descripcion,
        categoria = Categoria.DISENO, pago = pago,
        publicadorId = 1L, publicadorNombre = "Test"
    )

    @Test
    fun `isValid returns true for proper task`() {
        assertTrue(newTarea().isValid())
    }

    @Test
    fun `isValid returns false when title blank`() {
        assertFalse(newTarea(titulo = "  ").isValid())
    }

    @Test
    fun `isValid returns false when description blank`() {
        assertFalse(newTarea(descripcion = "").isValid())
    }

    @Test
    fun `isValid returns false when pago is zero or negative`() {
        assertFalse(newTarea(pago = 0L).isValid())
        assertFalse(newTarea(pago = -5L).isValid())
    }
}

class CategoriaTest {

    @Test
    fun `fromString matches case insensitive`() {
        assertEquals(Categoria.DISENO, Categoria.fromString("DISENO"))
        assertEquals(Categoria.DISENO, Categoria.fromString("diseno"))
        assertEquals(Categoria.TUTORIA, Categoria.fromString("tutoria"))
    }

    @Test
    fun `fromString falls back to OTRO for unknown`() {
        assertEquals(Categoria.OTRO, Categoria.fromString("xyz"))
        assertEquals(Categoria.OTRO, Categoria.fromString(""))
    }

    @Test
    fun `all categorias have non blank label and emoji`() {
        Categoria.entries.forEach { cat ->
            assertTrue("label for $cat", cat.label.isNotBlank())
            assertTrue("emoji for $cat", cat.emoji.isNotBlank())
        }
    }
}
