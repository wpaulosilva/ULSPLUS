package upca.example.healthsolutions.ulsplus.ui.entretenimento

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class JogoMemoriaViewState(
    val jogo : JogoMemoria = novoJogo()
)

@HiltViewModel
class JogoMemoriaViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(JogoMemoriaViewState())
    val uiState : StateFlow<JogoMemoriaViewState> = _uiState.asStateFlow()

    fun virar(indice : Int) {
        val jogo = _uiState.value.jogo.virar(indice)
        _uiState.value = _uiState.value.copy(jogo = jogo)
        if (jogo.aEsperar) {
            // tempo para ver as duas cartas antes de se esconderem
            viewModelScope.launch {
                delay(TEMPO_PARA_VER_MS)
                _uiState.value = _uiState.value.copy(jogo = _uiState.value.jogo.esconderAbertas())
            }
        }
    }

    fun recomecar() {
        _uiState.value = JogoMemoriaViewState(jogo = novoJogo())
    }

    companion object {
        const val TEMPO_PARA_VER_MS = 1_500L
    }
}
