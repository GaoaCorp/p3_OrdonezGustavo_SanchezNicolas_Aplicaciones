package com.nicolas.microinternships.core.domain.usecase

import com.nicolas.microinternships.core.domain.model.Categoria
import com.nicolas.microinternships.core.domain.model.DomainError
import com.nicolas.microinternships.core.domain.model.DomainResult
import com.nicolas.microinternships.core.domain.model.Usuario
import com.nicolas.microinternships.core.domain.repository.AuthRepository
import com.nicolas.microinternships.core.domain.repository.TareaRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AddTareaUseCaseTest {

    private val tareaRepo: TareaRepository = mockk(relaxed = true)
    private val authRepo: AuthRepository = mockk()
    private val useCase = AddTareaUseCase(tareaRepo, authRepo)

    private val user = Usuario(id = 1L, nombre = "Gustavo",
        email = "g@udes.edu.co", universidad = "UDES")

    @Test
    fun `fails when user not authenticated`() = runTest {
        coEvery { authRepo.currentUser() } returns null

        val res = useCase("Title", "desc", Categoria.DISENO, 1000L)

        assertTrue(res is DomainResult.Failure)
        assertEquals(DomainError.NotAuthenticated, (res as DomainResult.Failure).error)
    }

    @Test
    fun `fails when tarea fields invalid`() = runTest {
        coEvery { authRepo.currentUser() } returns user

        val res = useCase("", "desc", Categoria.DISENO, 1000L)

        assertTrue(res is DomainResult.Failure)
        assertEquals(DomainError.TareaInvalid, (res as DomainResult.Failure).error)
    }

    @Test
    fun `fails when pago is zero`() = runTest {
        coEvery { authRepo.currentUser() } returns user

        val res = useCase("Title", "desc", Categoria.DISENO, 0L)

        assertTrue(res is DomainResult.Failure)
    }

    @Test
    fun `succeeds with valid input and returns id`() = runTest {
        coEvery { authRepo.currentUser() } returns user
        coEvery { tareaRepo.addTarea(any()) } returns 99L

        val res = useCase("Title", "desc", Categoria.DISENO, 5000L)

        assertTrue(res is DomainResult.Success)
        assertEquals(99L, (res as DomainResult.Success).data)
        coVerify { tareaRepo.addTarea(any()) }
    }
}
