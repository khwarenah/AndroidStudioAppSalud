package com.example.appsalud.di

import android.content.Context
import androidx.room.Room
import com.example.appsalud.room.SaludDatabase
import com.example.appsalud.room.SaludDatabaseDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Singleton
    @Provides
    fun providesSaludDao(saludDatabase: SaludDatabase): SaludDatabaseDao {
        return saludDatabase.saludDao()
    }

    @Singleton
    @Provides
    fun providesSaludDatabase(@ApplicationContext context: Context): SaludDatabase {
        return Room.databaseBuilder(
            context,
            SaludDatabase::class.java,
            "salud_db"
        ).fallbackToDestructiveMigration(true)
            .build()
    }
}
