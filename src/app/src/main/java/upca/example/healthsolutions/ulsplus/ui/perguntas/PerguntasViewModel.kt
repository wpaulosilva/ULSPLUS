package upca.example.healthsolutions.ulsplus.ui.perguntas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.healthsolutions.ulsplus.models.Pergunta
import upca.example.healthsolutions.ulsplus.repositories.textoDoErro
import upca.example.healthsolutions.ulsplus.repositories.PerguntasRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class PerguntasViewState(
    val texto : String = "",
    val perguntas : List<Pergunta> = emptyList(),
    val aMostrar : Boolean = false,
    val isLoading : Boolean = false,
    val error : String? = null
)

const val ERRO_PERGUNTA_VAZIA = "Escreva ou dite uma pergunta antes de guardar."
const val ERRO_SEM_DITADO = "O ditado não está disponível neste telemóvel. Pode escrever a pergunta."

// junta a pergunta nova no início da lista (como no Figma); devolve null se o texto estiver vazio
fun juntarPergunta(perguntas: List<Pergunta>, texto: String, agora: Date = Date()): List<Pergunta>? {
    val limpo = texto.trim()
    if (limpo.isEmpty()) return null
    val data = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-PT")).format(agora)
    return listOf(Pergunta(id = agora.time.toString(), texto = limpo, data = data)) + perguntas
}

// as que faltam perguntar primeiro; dentro de cada grupo fica a ordem que já tinham
fun ordenarPerguntas(perguntas : List<Pergunta>) : List<Pergunta> = perguntas.sortedBy { it.jaPerguntei }

fun porPerguntar(perguntas : List<Pergunta>) : List<Pergunta> = perguntas.filter { !it.jaPerguntei }

@HiltViewModel
class PerguntasViewModel @Inject constructor(
    private val perguntasRepository: PerguntasRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PerguntasViewState())
    val uiState : StateFlow<PerguntasViewState> = _uiState

    fun fetchPerguntas(){
        perguntasRepository.fetchPerguntas().onEach { tratar(it) }.launchIn(viewModelScope)
    }

    fun updateTexto(texto : String){
        _uiState.value = _uiState.value.copy(texto = texto, error = null)
    }

    // o ditado junta o que foi ouvido ao texto que já estava escrito
    fun juntarDitado(ouvido : String){
        val atual = _uiState.value.texto
        updateTexto("$atual${if (atual.isBlank()) "" else " "}$ouvido".trim())
    }

    fun erroDitado(){
        _uiState.value = _uiState.value.copy(error = ERRO_SEM_DITADO)
    }

    fun guardar(){
        val nova = juntarPergunta(_uiState.value.perguntas, _uiState.value.texto)
        if (nova == null) {
            _uiState.value = _uiState.value.copy(error = ERRO_PERGUNTA_VAZIA)
            return
        }
        _uiState.value = _uiState.value.copy(texto = "")
        perguntasRepository.guardarPerguntas(nova).onEach { tratar(it) }.launchIn(viewModelScope)
    }

    fun apagar(id : String){
        val nova = _uiState.value.perguntas.filter { it.id != id }
        perguntasRepository.guardarPerguntas(nova).onEach { tratar(it) }.launchIn(viewModelScope)
    }

    fun trocarPerguntei(id : String){
        val nova = _uiState.value.perguntas.map { if (it.id == id) it.copy(jaPerguntei = !it.jaPerguntei) else it }
        perguntasRepository.guardarPerguntas(nova).onEach { tratar(it) }.launchIn(viewModelScope)
    }

    fun mostrar(aMostrar : Boolean){
        _uiState.value = _uiState.value.copy(aMostrar = aMostrar)
    }

    private fun tratar(resultWrapper : ResultWrapper<List<Pergunta>>){
        when(resultWrapper){
            is ResultWrapper.Error -> {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = textoDoErro(resultWrapper.message, "as perguntas")
                )
            }
            is ResultWrapper.Loading -> {
                _uiState.value = _uiState.value.copy(isLoading = true)
            }
            is ResultWrapper.Success -> {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    perguntas = resultWrapper.data ?: emptyList()
                )
            }
        }
    }
}
