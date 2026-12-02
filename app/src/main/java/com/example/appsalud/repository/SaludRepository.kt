package com.example.appsalud.repository

import com.example.appsalud.model.SaludRegistro
import com.example.appsalud.room.SaludDatabaseDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class SaludRepository @Inject constructor(
    private val saludDatabaseDao: SaludDatabaseDao
) {
    suspend fun addRegistro(registro: SaludRegistro) = saludDatabaseDao.insert(registro)
    suspend fun updateRegistro(registro: SaludRegistro) = saludDatabaseDao.update(registro)
    suspend fun deleteRegistro(registro: SaludRegistro) = saludDatabaseDao.delete(registro)

    fun getAllRegistros(): Flow<List<SaludRegistro>> =
        saludDatabaseDao.getRegistros().flowOn(Dispatchers.IO).conflate()

    fun getRegistroById(id: Long): Flow<SaludRegistro?> =
        saludDatabaseDao.getRegistroById(id).flowOn(Dispatchers.IO).conflate()
}
