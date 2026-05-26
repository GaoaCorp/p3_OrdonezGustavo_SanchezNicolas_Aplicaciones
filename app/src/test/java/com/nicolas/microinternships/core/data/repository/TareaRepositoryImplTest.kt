package com.nicolas.microinternships.core.data.repository

import app.cash.turbine.test
import com.nicolas.microinternships.core.data.local.database.dao.TareaDao
import com.nicolas.microinternships.core.data.local.database.entity.TareaEntity
import com.nicolas.microinternships.core.domain.model.Categoria
import com.nicolas.microinternships.core.domain.model.Tarea
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TareaRepositoryImplTest {

    private val dao: TareaDao = mockk(relaxed = true)
    private val repo = TareaRepositoryImpl(dao)

    private val sampleEntity = TareaEntity(
        id = 1L, titulo = "T", descripcion = "d",
        categoria = "DISENO", pago = 1000L,
        publicadorId = 1L, publicadorNombre = "x",
        completada = false, createdAt = 0L
    )

    @Test
    fun `observeTareas maps entities to domain`() = runTest {
        every { dao.observeAll() } returns flowOf(listOf(sampleEntity))

        repo.observeTareas().test {
            val list = awaitItem()
            assertEquals(1, list.size)
            assertEquals(Categoria.DISENO, list[0].categoria)
            awaitComplete()
        }
    }

    @Test
    fun `observeTareasByCategoria filters by enum name`() = runTest {
        every { dao.observeByCategoria("TUTORIA") } returns flowOf(emptyList())
        repo.observeTareasByCategoria(Categoria.TUTORIA).test {
            assertEquals(0, awaitItem().size)
            awaitComplete()
        }
        coVerify { dao.observeByCategoria("TUTORIA") }
    }

    @Test
    fun `getTareaById returns null when not found`() = runTest {
        coEvery { dao.getById(99L) } returns null
        assertEquals(null, repo.getTareaById(99L))
    }

    @Test
    fun `addTarea delegates to dao insert and returns id`() = runTest {
        coEvery { dao.insert(any()) } returns 7L
        val t = Tarea(
            titulo = "x", descripcion = "y",
            categoria = Categoria.OTRO, pago = 1L,
            publicadorId = 1L, publicadorNombre = "n"
        )
        assertEquals(7L, repo.addTarea(t))
    }

    @Test
    fun `deleteTarea delegates to dao`() = runTest {
        repo.deleteTarea(5L)
        coVerify { dao.deleteById(5L) }
    }

    @Test
    fun `toggleCompletada delegates to dao`() = runTest {
        repo.toggleCompletada(3L)
        coVerify { dao.toggleCompletada(3L) }
    }
}
