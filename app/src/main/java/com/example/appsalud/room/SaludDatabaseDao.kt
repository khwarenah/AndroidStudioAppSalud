package com.example.appsalud.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.appsalud.model.SaludRegistro
import kotlinx.coroutines.flow.Flow

@Dao
interface SaludDatabaseDao {

    @Query("SELECT * FROM salud_registros ORDER BY timestamp DESC")
    fun getRegistros(): Flow<List<SaludRegistro>>

    @Query("SELECT * FROM salud_registros WHERE id = :id")
    fun getRegistroById(id: Long): Flow<SaludRegistro?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(registro: SaludRegistro)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(registro: SaludRegistro)

    @Delete
    suspend fun delete(registro: SaludRegistro)
}
