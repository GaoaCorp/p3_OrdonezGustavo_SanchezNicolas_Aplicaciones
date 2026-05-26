package com.nicolas.microinternships.core.data.local.seed

import com.nicolas.microinternships.core.data.local.database.MicroInternshipsDatabase
import com.nicolas.microinternships.core.data.local.database.entity.TareaEntity
import com.nicolas.microinternships.core.data.local.database.entity.UsuarioEntity
import com.nicolas.microinternships.core.data.session.PasswordHasher
import com.nicolas.microinternships.core.domain.model.Categoria
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Pre-carga datos realistas en la base local si está vacía.
 * Reemplaza el cableado anterior a JSONPlaceholder (datos Lorem ipsum)
 * por micro pasantías representativas del contexto estudiantil colombiano.
 *
 * Decisión documentada en ADR-003.
 */
@Singleton
class DatabaseSeeder @Inject constructor(
    private val database: MicroInternshipsDatabase
) {

    fun seedIfEmpty(scope: CoroutineScope) {
        scope.launch(Dispatchers.IO) {
            val usuarioDao = database.usuarioDao()
            val tareaDao = database.tareaDao()

            val userIds = if (usuarioDao.count() == 0) {
                seedUsers(usuarioDao::insert)
            } else {
                listOf<Long>()
            }

            if (tareaDao.count() == 0 && userIds.isNotEmpty()) {
                seedTareas(userIds).forEach { tareaDao.insert(it) }
            }
        }
    }

    private suspend fun seedUsers(insert: suspend (UsuarioEntity) -> Long): List<Long> {
        val seedPasswordHash = PasswordHasher.hash("demo123")
        val now = System.currentTimeMillis()
        val users = listOf(
            UsuarioEntity(
                nombre = "Gustavo Ordóñez",
                email = "gustavo@udes.edu.co",
                universidad = "Universidad de Santander (UDES)",
                passwordHash = seedPasswordHash,
                createdAt = now
            ),
            UsuarioEntity(
                nombre = "Nicolás Sánchez",
                email = "nicolas@udes.edu.co",
                universidad = "Universidad de Santander (UDES)",
                passwordHash = seedPasswordHash,
                createdAt = now
            ),
            UsuarioEntity(
                nombre = "María Camila Torres",
                email = "mcamila@unab.edu.co",
                universidad = "Universidad Autónoma de Bucaramanga",
                passwordHash = seedPasswordHash,
                createdAt = now
            ),
            UsuarioEntity(
                nombre = "Juan David Pérez",
                email = "jdperez@uis.edu.co",
                universidad = "Universidad Industrial de Santander",
                passwordHash = seedPasswordHash,
                createdAt = now
            )
        )
        return users.map { insert(it) }
    }

    private fun seedTareas(userIds: List<Long>): List<TareaEntity> {
        val now = System.currentTimeMillis()
        val day = 24L * 60 * 60 * 1000
        val (u1, u2, u3, u4) = userIds.let {
            listOf(it[0], it[1], it[2], it[3])
        }
        // Mantenemos los nombres alineados con los usuarios sembrados
        val n1 = "Gustavo Ordóñez"
        val n2 = "Nicolás Sánchez"
        val n3 = "María Camila Torres"
        val n4 = "Juan David Pérez"

        return listOf(
            TareaEntity(
                titulo = "Diseño de logo para emprendimiento universitario",
                descripcion = "Necesito un logo minimalista para una marca de café estudiantil. " +
                    "Entrega en SVG y PNG, 3 propuestas iniciales y 2 rondas de revisión. " +
                    "Plazo: 5 días.",
                categoria = Categoria.DISENO.name,
                pago = 50_000L,
                publicadorId = u3,
                publicadorNombre = n3,
                completada = false,
                createdAt = now - 1 * day
            ),
            TareaEntity(
                titulo = "Tutoría de Cálculo Diferencial — 2 horas",
                descripcion = "Necesito repaso intensivo de límites y derivadas antes del parcial. " +
                    "Modalidad virtual por Meet. Disponibilidad: jueves o viernes en la noche.",
                categoria = Categoria.TUTORIA.name,
                pago = 40_000L,
                publicadorId = u4,
                publicadorNombre = n4,
                completada = false,
                createdAt = now - 2 * day
            ),
            TareaEntity(
                titulo = "Edición de 3 videos cortos para TikTok",
                descripcion = "Tengo el material grabado (aprox. 20 min en bruto). " +
                    "Necesito 3 clips finales de 30–60s con subtítulos, transiciones y música libre. " +
                    "Plazo: 3 días.",
                categoria = Categoria.EDICION.name,
                pago = 35_000L,
                publicadorId = u2,
                publicadorNombre = n2,
                completada = false,
                createdAt = now - 3 * day
            ),
            TareaEntity(
                titulo = "Traducción de abstract inglés → español",
                descripcion = "Abstract académico de 350 palabras sobre redes neuronales. " +
                    "Requiero terminología técnica precisa y tono formal. Entrega en 24h.",
                categoria = Categoria.REDACCION.name,
                pago = 20_000L,
                publicadorId = u1,
                publicadorNombre = n1,
                completada = false,
                createdAt = now - 4 * day
            ),
            TareaEntity(
                titulo = "Landing page simple para proyecto de grado",
                descripcion = "Necesito una landing one-page responsiva (HTML/CSS o React). " +
                    "Secciones: hero, features, cómo funciona, contacto. " +
                    "Diseño previo en Figma listo para implementar.",
                categoria = Categoria.PROGRAMACION.name,
                pago = 120_000L,
                publicadorId = u3,
                publicadorNombre = n3,
                completada = false,
                createdAt = now - 5 * day
            ),
            TareaEntity(
                titulo = "Manejo de Instagram durante 1 semana",
                descripcion = "Programar 5 publicaciones + 3 historias diarias para cuenta de " +
                    "emprendimiento estudiantil. Yo entrego el contenido base, busco quien lo " +
                    "edite, programe y responda mensajes.",
                categoria = Categoria.MARKETING.name,
                pago = 80_000L,
                publicadorId = u4,
                publicadorNombre = n4,
                completada = false,
                createdAt = now - 6 * day
            ),
            TareaEntity(
                titulo = "Transcripción de 1 hora de entrevista",
                descripcion = "Audio en español, 60 min, calidad buena. Entrega en .docx con " +
                    "marcas de tiempo cada 5 min. Necesito en 48h.",
                categoria = Categoria.REDACCION.name,
                pago = 25_000L,
                publicadorId = u2,
                publicadorNombre = n2,
                completada = false,
                createdAt = now - 7 * day
            ),
            TareaEntity(
                titulo = "Diseño de presentación profesional (15 slides)",
                descripcion = "Sustentación de proyecto de grado. Necesito plantilla coherente, " +
                    "diagramas limpios y diseño visual consistente. Contenido lo entrego yo.",
                categoria = Categoria.DISENO.name,
                pago = 45_000L,
                publicadorId = u1,
                publicadorNombre = n1,
                completada = false,
                createdAt = now - 8 * day
            ),
            TareaEntity(
                titulo = "Análisis estadístico en SPSS",
                descripcion = "Tengo dataset de encuesta (220 respuestas, 18 variables). " +
                    "Necesito análisis descriptivo, prueba de hipótesis y gráficas. " +
                    "Entrega: informe en Word + archivo SPSS.",
                categoria = Categoria.INVESTIGACION.name,
                pago = 60_000L,
                publicadorId = u3,
                publicadorNombre = n3,
                completada = false,
                createdAt = now - 9 * day
            ),
            TareaEntity(
                titulo = "Tutoría de Programación en Python — nivel básico",
                descripcion = "Acompañamiento para curso introductorio. 1.5 horas, virtual. " +
                    "Temas: estructuras de control, funciones, listas y diccionarios.",
                categoria = Categoria.TUTORIA.name,
                pago = 35_000L,
                publicadorId = u2,
                publicadorNombre = n2,
                completada = false,
                createdAt = now - 10 * day
            ),
            TareaEntity(
                titulo = "Fotografía de producto (10 fotos)",
                descripcion = "Producto: accesorios artesanales. Necesito 10 fotos en fondo " +
                    "blanco editadas, listas para tienda online. Ciudad: Cúcuta.",
                categoria = Categoria.DISENO.name,
                pago = 70_000L,
                publicadorId = u4,
                publicadorNombre = n4,
                completada = true,
                createdAt = now - 12 * day
            ),
            TareaEntity(
                titulo = "Ensayo académico — 1500 palabras",
                descripcion = "Tema: impacto de la IA en la educación superior. " +
                    "Mínimo 5 referencias APA 7. Entrega en 4 días.",
                categoria = Categoria.REDACCION.name,
                pago = 50_000L,
                publicadorId = u1,
                publicadorNombre = n1,
                completada = true,
                createdAt = now - 15 * day
            )
        )
    }
}
