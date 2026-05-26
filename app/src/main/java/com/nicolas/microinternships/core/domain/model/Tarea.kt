package com.nicolas.microinternships.core.domain.model

/**
 * Modelo de dominio de una micro tarea / micro pasantía.
 *
 * @property id Identificador único.
 * @property titulo Título corto descriptivo.
 * @property descripcion Detalle ampliado, requisitos y entregables.
 * @property categoria Una de [Categoria].
 * @property pago Pago en pesos colombianos (COP), positivo.
 * @property publicadorId Id del usuario que publicó la tarea.
 * @property publicadorNombre Nombre del publicador, denormalizado para listas.
 * @property completada Si la tarea ya fue completada.
 * @property createdAt Timestamp epoch ms de creación.
 */
data class Tarea(
    val id: Long = 0L,
    val titulo: String,
    val descripcion: String,
    val categoria: Categoria,
    val pago: Long,
    val publicadorId: Long,
    val publicadorNombre: String,
    val completada: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    /** Reglas de negocio: una tarea es válida si tiene título, descripción y pago > 0. */
    fun isValid(): Boolean =
        titulo.isNotBlank() && descripcion.isNotBlank() && pago > 0L
}
