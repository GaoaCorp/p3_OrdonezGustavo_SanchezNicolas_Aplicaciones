package com.nicolas.microinternships.core.data.repository

import com.nicolas.microinternships.core.data.local.database.dao.UsuarioDao
import com.nicolas.microinternships.core.data.local.database.entity.UsuarioEntity
import com.nicolas.microinternships.core.data.session.PasswordHasher
import com.nicolas.microinternships.core.data.session.SessionManager
import com.nicolas.microinternships.core.domain.model.DomainError
import com.nicolas.microinternships.core.domain.model.DomainResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AuthRepositoryImplTest {

    private lateinit var dao: UsuarioDao
    private lateinit var session: SessionManager
    private lateinit var repo: AuthRepositoryImpl

    @Before
    fun setup() {
        dao = mockk(relaxed = true)
        session = mockk(relaxed = true)
        repo = AuthRepositoryImpl(dao, session)
    }

    @Test
    fun `register fails when fields are empty`() = runTest {
        val res = repo.register("", "a@b.co", "UDES", "123456")
        assertTrue(res is DomainResult.Failure)
        assertEquals(DomainError.EmptyFields, (res as DomainResult.Failure).error)
    }

    @Test
    fun `register fails when email is invalid`() = runTest {
        val res = repo.register("N", "not-an-email", "UDES", "123456")
        assertTrue(res is DomainResult.Failure)
        assertEquals(DomainError.InvalidEmail, (res as DomainResult.Failure).error)
    }

    @Test
    fun `register fails when password too short`() = runTest {
        val res = repo.register("N", "a@b.co", "UDES", "123")
        assertTrue(res is DomainResult.Failure)
        assertEquals(DomainError.PasswordTooShort, (res as DomainResult.Failure).error)
    }

    @Test
    fun `register fails when email already taken`() = runTest {
        coEvery { dao.findByEmail("a@b.co") } returns UsuarioEntity(
            id = 1L, nombre = "x", email = "a@b.co",
            universidad = "u", passwordHash = "h", createdAt = 0L
        )
        val res = repo.register("N", "a@b.co", "UDES", "123456")
        assertTrue(res is DomainResult.Failure)
        assertEquals(DomainError.EmailAlreadyTaken, (res as DomainResult.Failure).error)
    }

    @Test
    fun `register succeeds and stores session`() = runTest {
        coEvery { dao.findByEmail(any()) } returns null
        coEvery { dao.insert(any()) } returns 42L
        val capturedId = slot<Long>()
        coEvery { session.setCurrentUserId(capture(capturedId)) } returns Unit

        val res = repo.register("Test", "x@udes.edu.co", "UDES", "secret123")

        assertTrue(res is DomainResult.Success)
        assertEquals(42L, capturedId.captured)
    }

    @Test
    fun `login fails on empty fields`() = runTest {
        val res = repo.login("", "")
        assertTrue(res is DomainResult.Failure)
        assertEquals(DomainError.EmptyFields, (res as DomainResult.Failure).error)
    }

    @Test
    fun `login fails when user does not exist`() = runTest {
        coEvery { dao.findByEmail("x@y.co") } returns null
        val res = repo.login("x@y.co", "any")
        assertTrue(res is DomainResult.Failure)
        assertEquals(DomainError.InvalidCredentials, (res as DomainResult.Failure).error)
    }

    @Test
    fun `login fails on wrong password`() = runTest {
        val hash = PasswordHasher.hash("rightpw")
        coEvery { dao.findByEmail("a@b.co") } returns UsuarioEntity(
            id = 1L, nombre = "N", email = "a@b.co",
            universidad = "u", passwordHash = hash, createdAt = 0L
        )
        val res = repo.login("a@b.co", "wrong")
        assertTrue(res is DomainResult.Failure)
        assertEquals(DomainError.InvalidCredentials, (res as DomainResult.Failure).error)
    }

    @Test
    fun `login succeeds with correct credentials and stores session`() = runTest {
        val hash = PasswordHasher.hash("correctpw")
        coEvery { dao.findByEmail("a@b.co") } returns UsuarioEntity(
            id = 7L, nombre = "N", email = "a@b.co",
            universidad = "u", passwordHash = hash, createdAt = 0L
        )
        val res = repo.login("a@b.co", "correctpw")
        assertTrue(res is DomainResult.Success)
        assertEquals(7L, (res as DomainResult.Success).data.id)
        coVerify { session.setCurrentUserId(7L) }
    }

    @Test
    fun `logout clears session`() = runTest {
        repo.logout()
        coVerify { session.clear() }
    }

    @Test
    fun `currentUser returns null when no session`() = runTest {
        coEvery { session.currentUserId } returns flowOf(null)
        assertEquals(null, repo.currentUser())
    }
}
