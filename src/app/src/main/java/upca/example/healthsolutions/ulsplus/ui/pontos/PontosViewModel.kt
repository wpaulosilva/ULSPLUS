package upca.example.healthsolutions.ulsplus.ui.pontos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import upca.example.healthsolutions.ulsplus.models.Parceiro
import upca.example.healthsolutions.ulsplus.models.PontosDoUtente
import upca.example.healthsolutions.ulsplus.models.Troca
import upca.example.healthsolutions.ulsplus.repositories.ERRO_SEM_PERMISSAO
import upca.example.healthsolutions.ulsplus.repositories.ERRO_TROCA_SEM_REDE
import upca.example.healthsolutions.ulsplus.repositories.PontosRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import javax.inject.Inject

data class PontosViewState(
    val pontos : PontosDoUtente = PontosDoUtente(),
    val parceiros : List<Parceiro> = emptyList(),
    val isLoading : Boolean = false,
    val error : String? = null,
    val aCarregarParceiros : Boolean = false,
    val erroParceiros : String? = null,
    // troca: pedir confirmação, a trocar, feita ou erro
    val aTrocar : Parceiro? = null,
    val trocando : Boolean = false,
    val trocaFeita : Troca? = null,
    val erroTroca : String? = null,
    // pontos ganhos agora, para mostrar no fim de uma atividade
    val ganhos : Long = 0,
    val ultimaGanha : String? = null,
    val ganhosSessao : Long = 0
)

fun textoErroTroca(mensagem : String?) : String = when (mensagem) {
    ERRO_TROCA_SEM_REDE -> "Sem internet. A troca só fica confirmada quando a ligação voltar."
    ERRO_SEM_PERMISSAO -> "A troca não foi aceite. Veja se ainda tem pontos suficientes e tente outra vez."
    else -> "Não foi possível trocar os pontos. Tente outra vez."
}

@HiltViewModel
class PontosViewModel @Inject constructor(
    private val pontosRepository: PontosRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PontosViewState())
    val uiState : StateFlow<PontosViewState> = _uiState

    private val pedidas = mutableSetOf<String>()

    fun fetchPontos() {
        pontosRepository.fetchPontos().onEach { result ->
            _uiState.value = when (result) {
                is ResultWrapper.Loading -> _uiState.value.copy(isLoading = true, error = null)
                is ResultWrapper.Success -> _uiState.value.copy(isLoading = false, error = null,
                    pontos = result.data ?: PontosDoUtente())
                is ResultWrapper.Error -> _uiState.value.copy(isLoading = false,
                    error = "Não foi possível ver os seus pontos. Tente outra vez.")
            }
        }.launchIn(viewModelScope)
    }

    fun fetchParceiros() {
        pontosRepository.fetchParceiros().onEach { result ->
            _uiState.value = when (result) {
                is ResultWrapper.Loading -> _uiState.value.copy(aCarregarParceiros = true, erroParceiros = null)
                is ResultWrapper.Success -> _uiState.value.copy(aCarregarParceiros = false, erroParceiros = null,
                    parceiros = result.data.orEmpty())
                is ResultWrapper.Error -> _uiState.value.copy(aCarregarParceiros = false,
                    erroParceiros = "Não foi possível ver os parceiros. Veja se tem internet e tente outra vez.")
            }
        }.launchIn(viewModelScope)
    }

    // no fim de uma atividade; cada atividade só conta uma vez
    fun ganhar(atividade : String) {
        if (!pedidas.add(atividade)) {
            _uiState.value = _uiState.value.copy(ganhos = 0, ultimaGanha = null)
            return
        }
        viewModelScope.launch {
            val ganhos = pontosRepository.ganhar(atividade)
            val e = _uiState.value
            _uiState.value = e.copy(ganhos = ganhos, ultimaGanha = atividade.takeIf { ganhos > 0 },
                ganhosSessao = e.ganhosSessao + ganhos)
        }
    }

    // ao repetir um quiz, o total volta a zero (as perguntas já certas não contam outra vez)
    fun recomecarSessao() {
        _uiState.value = _uiState.value.copy(ganhos = 0, ultimaGanha = null, ganhosSessao = 0)
    }

    fun pedirTroca(parceiro : Parceiro?) {
        _uiState.value = _uiState.value.copy(aTrocar = parceiro, erroTroca = null, trocaFeita = null)
    }

    fun confirmarTroca() {
        val parceiro = _uiState.value.aTrocar ?: return
        if (_uiState.value.trocando) return
        pontosRepository.trocar(parceiro).onEach { result ->
            _uiState.value = when (result) {
                is ResultWrapper.Loading -> _uiState.value.copy(trocando = true, erroTroca = null)
                is ResultWrapper.Success -> _uiState.value.copy(trocando = false, aTrocar = null, trocaFeita = result.data)
                is ResultWrapper.Error -> _uiState.value.copy(trocando = false, aTrocar = null,
                    erroTroca = textoErroTroca(result.message))
            }
        }.launchIn(viewModelScope)
    }

    fun fecharAviso() {
        _uiState.value = _uiState.value.copy(trocaFeita = null, erroTroca = null)
    }
}
