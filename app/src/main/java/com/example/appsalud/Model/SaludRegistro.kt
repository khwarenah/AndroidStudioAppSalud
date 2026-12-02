package com.example.appsalud.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "salud_registros")
data class SaludRegistro(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "fecha")
    val fecha: String,

    @ColumnInfo(name = "presion_sistolica")
    val presionSistolica: Int,

    @ColumnInfo(name = "presion_diastolica")
    val presionDiastolica: Int,

    @ColumnInfo(name = "azucar_sangre")
    val azucarSangre: Float,

    @ColumnInfo(name = "oxigenacion")
    val oxigenacion: Int,

    @ColumnInfo(name = "notas")
    val notas: String = "",

    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis()
)
