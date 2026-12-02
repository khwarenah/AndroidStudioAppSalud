package com.example.appsalud.room

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.appsalud.model.SaludRegistro

@Database(entities = [SaludRegistro::class], version = 1, exportSchema = false)
abstract class SaludDatabase : RoomDatabase() {
    abstract fun saludDao(): SaludDatabaseDao
}
