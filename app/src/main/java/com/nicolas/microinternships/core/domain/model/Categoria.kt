package com.nicolas.microinternships.core.domain.model

/**
 * Categorías de micro pasantías soportadas en el MVP.
 * Cada categoría define el dominio funcional de la tarea.
 */
enum class Categoria(val label: String, val emoji: String) {
    DISENO("Diseño", "🎨"),
    PROGRAMACION("Programación", "💻"),
    MARKETING("Marketing", "📣"),
    REDACCION("Redacción", "✍️"),
    TUTORIA("Tutoría", "📚"),
    EDICION("Edición", "🎬"),
    INVESTIGACION("Investigación", "🔍"),
    OTRO("Otro", "📌");

    companion object {
        fun fromString(value: String): Categoria =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: OTRO
    }
}
