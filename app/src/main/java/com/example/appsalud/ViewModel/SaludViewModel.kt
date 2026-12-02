package com.example.appsalud.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appsalud.model.SaludRegistro
import com.example.appsalud.repository.SaludRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SaludPromedios(
    val promedioAzucar: Float = 0f,
    val promedioSistolica: Int = 0,
    val promedioDiastolica: Int = 0,
    val promedioOxigenacion: Int = 0,
    val totalRegistros: Int = 0
)

@HiltViewModel
class SaludViewModel @Inject constructor(
    private val repository: SaludRepository
) : ViewModel() {

    private val _registrosList = MutableStateFlow<List<SaludRegistro>>(emptyList())
    val registrosList = _registrosList.asStateFlow()

    val promedios: StateFlow<SaludPromedios> = _registrosList
        .map { lista ->
            if (lista.isEmpty()) {
                SaludPromedios()
            } else {
                SaludPromedios(
                    promedioAzucar = lista.map { it.azucarSangre }.average().toFloat(),
                    promedioSistolica = lista.map { it.presionSistolica }.average().toInt(),
                    promedioDiastolica = lista.map { it.presionDiastolica }.average().toInt(),
                    promedioOxigenacion = lista.map { it.oxigenacion }.average().toInt(),
                    totalRegistros = lista.size
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SaludPromedios()
        )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.getAllRegistros().collect { item ->
                _registrosList.value = item
            }
        }
    }

    fun addRegistro(registro: SaludRegistro) = viewModelScope.launch {
        repository.addRegistro(registro)
    }

    fun updateRegistro(registro: SaludRegistro) = viewModelScope.launch {
        repository.updateRegistro(registro)
    }

    fun deleteRegistro(registro: SaludRegistro) = viewModelScope.launch {
        repository.deleteRegistro(registro)
    }

    fun getRegistroById(id: Long): Flow<SaludRegistro?> = repository.getRegistroById(id)
}
