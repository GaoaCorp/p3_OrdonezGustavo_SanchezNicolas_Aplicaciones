package com.nicolas.microinternships.core.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nicolas.microinternships.core.data.local.database.dao.TareaDao
import com.nicolas.microinternships.core.data.local.database.dao.UsuarioDao
import com.nicolas.microinternships.core.data.local.database.entity.TareaEntity
import com.nicolas.microinternships.core.data.local.database.entity.UsuarioEntity

@Database(
    entities = [TareaEntity::class, UsuarioEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MicroInternshipsDatabase : RoomDatabase() {
    abstract fun tareaDao(): TareaDao
    abstract fun usuarioDao(): UsuarioDao

    companion object {
        const val NAME = "microinternships.db"
    }
}
