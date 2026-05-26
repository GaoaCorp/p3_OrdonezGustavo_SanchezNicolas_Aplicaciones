package com.nicolas.microinternships.core.domain.model

/**
 * Modelo de dominio del usuario estudiante de la plataforma.
 *
 * @property id Identificador único.
 * @property nombre Nombre completo.
 * @property email Correo institucional (único).
 * @property universidad Universidad a la que pertenece.
 * @property createdAt Timestamp epoch ms.
 */
data class Usuario(
    val id: Long = 0L,
    val nombre: String,
    val email: String,
    val universidad: String,
    val createdAt: Long = System.currentTimeMillis()
)
