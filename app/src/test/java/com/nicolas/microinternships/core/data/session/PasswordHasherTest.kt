package com.nicolas.microinternships.core.data.session

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    @Test
    fun `hash produces verifiable output`() {
        val hash = PasswordHasher.hash("hello123")
        assertTrue(PasswordHasher.verify("hello123", hash))
    }

    @Test
    fun `verify fails on wrong password`() {
        val hash = PasswordHasher.hash("correct")
        assertFalse(PasswordHasher.verify("wrong", hash))
    }

    @Test
    fun `same password produces different hashes due to salt`() {
        val a = PasswordHasher.hash("samepw")
        val b = PasswordHasher.hash("samepw")
        assertNotEquals(a, b)
        assertTrue(PasswordHasher.verify("samepw", a))
        assertTrue(PasswordHasher.verify("samepw", b))
    }

    @Test
    fun `verify is tolerant to malformed input`() {
        assertFalse(PasswordHasher.verify("any", "not-a-valid-hash"))
        assertFalse(PasswordHasher.verify("any", ""))
    }

    @Test
    fun `empty password is hashable and verifiable`() {
        val hash = PasswordHasher.hash("")
        assertTrue(PasswordHasher.verify("", hash))
        assertFalse(PasswordHasher.verify("x", hash))
    }
}
