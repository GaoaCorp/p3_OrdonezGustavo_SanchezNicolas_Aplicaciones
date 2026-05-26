package com.nicolas.microinternships.core.domain.usecase

import com.nicolas.microinternships.core.domain.model.DomainResult
import com.nicolas.microinternships.core.domain.model.Usuario
import com.nicolas.microinternships.core.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class RegisterUseCaseTest {

    private val authRepo: AuthRepository = mockk()
    private val useCase = RegisterUseCase(authRepo)

    @Test
    fun `fails when passwords do not match`() = runTest {
        val res = useCase("N", "a@b.co", "UDES", "abcdef", "xyz")
        assertTrue(res is DomainResult.Failure)
    }

    @Test
    fun `delegates to repository when passwords match`() = runTest {
        coEvery { authRepo.register(any(), any(), any(), any()) } returns
            DomainResult.Success(Usuario(id = 1L, nombre = "N",
                email = "a@b.co", universidad = "UDES"))

        val res = useCase("N", "a@b.co", "UDES", "abcdef", "abcdef")

        assertTrue(res is DomainResult.Success)
        coVerify { authRepo.register("N", "a@b.co", "UDES", "abcdef") }
    }

    @Test
    fun `normalizes email to lowercase and trims`() = runTest {
        coEvery { authRepo.register(any(), any(), any(), any()) } returns
            DomainResult.Success(Usuario(id = 1L, nombre = "N",
                email = "a@b.co", universidad = "u"))

        useCase("  N  ", "  A@B.CO  ", "UDES", "abcdef", "abcdef")

        coVerify { authRepo.register("N", "a@b.co", "UDES", "abcdef") }
    }
}

class LoginUseCaseTest {

    private val authRepo: AuthRepository = mockk()
    private val useCase = LoginUseCase(authRepo)

    @Test
    fun `delegates to repository with normalized email`() = runTest {
        coEvery { authRepo.login(any(), any()) } returns
            DomainResult.Success(Usuario(id = 1L, nombre = "N",
                email = "a@b.co", universidad = "u"))

        useCase("  A@B.CO  ", "pwd")

        coVerify { authRepo.login("a@b.co", "pwd") }
    }
}
