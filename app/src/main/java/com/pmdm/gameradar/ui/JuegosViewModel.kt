package com.pmdm.gameradar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.pmdm.gameradar.data.AppContainer
import com.pmdm.gameradar.data.JuegosRepository
import com.pmdm.gameradar.domain.Juego
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface JuegosState {
    data object Loading : JuegosState
    data class Success(val juegos: List<Juego>) : JuegosState
    data class Error(val mensaje: String) : JuegosState
}

class JuegosViewModel(private val repo: JuegosRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<JuegosState>(JuegosState.Loading)
    val uiState: StateFlow<JuegosState> = _uiState.asStateFlow()

    init { cargar() }

    fun cargar(categoria: String? = null) {
        viewModelScope.launch {
            _uiState.value = JuegosState.Loading
            try {
                _uiState.value = JuegosState.Success(repo.getJuegos(categoria))
            } catch (e: IOException) {
                _uiState.value = JuegosState.Error("Sin conexión. Revisa tu red.")
            } catch (e: HttpException) {
                val msg = "El servidor respondió ${e.code()}"
                _uiState.value = JuegosState.Error(msg)
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { JuegosViewModel(AppContainer.repository) }
        }
    }
}
