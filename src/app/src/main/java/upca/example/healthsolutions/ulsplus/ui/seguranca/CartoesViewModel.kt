package upca.example.healthsolutions.ulsplus.ui.seguranca

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

data class CartoesViewState(
    val tema : TemaSeguranca = temasSeguranca.first(),
    val indice : Int = 0,
    val virado : Boolean = false
) {
    val cartao : CartaoSeguranca get() = tema.cartoes[indice]
    val temAnterior : Boolean get() = indice > 0
    val temSeguinte : Boolean get() = indice < tema.cartoes.size - 1
    // de um lado a pergunta, do outro a resposta
    val texto : String get() = if (virado) cartao.resposta else cartao.pergunta
}

@HiltViewModel
class CartoesViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(CartoesViewState())
    val uiState : StateFlow<CartoesViewState> = _uiState

    private var aberto = false

    // só na primeira vez (ao voltar ao ecrã mantém o cartão onde estava)
    fun abrir(temaId : String, cartao : Int){
        if (aberto) return
        aberto = true
        val tema = temaSeguranca(temaId)
        _uiState.value = CartoesViewState(
            tema = tema,
            indice = cartao.coerceIn(0, tema.cartoes.size - 1)
        )
    }

    fun virar(){
        _uiState.value = _uiState.value.copy(
            virado = !_uiState.value.virado
        )
    }

    fun anterior(){
        if (!_uiState.value.temAnterior) return
        _uiState.value = _uiState.value.copy(
            indice = _uiState.value.indice - 1,
            virado = false
        )
    }

    fun seguinte(){
        if (!_uiState.value.temSeguinte) return
        _uiState.value = _uiState.value.copy(
            indice = _uiState.value.indice + 1,
            virado = false
        )
    }
}
