package com.nicolas.microinternships.di

import android.content.Context
import androidx.room.Room
import com.nicolas.microinternships.core.data.local.database.MicroInternshipsDatabase
import com.nicolas.microinternships.core.data.local.database.dao.TareaDao
import com.nicolas.microinternships.core.data.local.database.dao.UsuarioDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): MicroInternshipsDatabase = Room.databaseBuilder(
        context,
        MicroInternshipsDatabase::class.java,
        MicroInternshipsDatabase.NAME
    ).fallbackToDestructiveMigration().build()

    @Provides
    fun provideTareaDao(db: MicroInternshipsDatabase): TareaDao = db.tareaDao()

    @Provides
    fun provideUsuarioDao(db: MicroInternshipsDatabase): UsuarioDao = db.usuarioDao()
}
