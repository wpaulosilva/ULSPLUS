package upca.example.healthsolutions.ulsplus.ui.ajuda

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

data class AjudaViewState(
    val categoria : String = categoriasAjuda.first(),
    val pesquisa : String = "",
    val aberto : String? = topicosAjuda.first().id
) {
    val aPesquisar : Boolean get() = pesquisa.isNotBlank()

    // com texto na pesquisa procura em todos os temas; sem texto mostra o tema escolhido
    val topicos : List<TopicoAjuda>
        get() {
            val texto = pesquisa.trim().semAcentos()
            return if (texto.isEmpty()) {
                topicosAjuda.filter { it.categoria == categoria }
            } else {
                topicosAjuda.filter {
                    it.titulo.semAcentos().contains(texto) || it.resposta.semAcentos().contains(texto)
                }
            }
        }
}

@HiltViewModel
class AjudaViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(AjudaViewState())
    val uiState : StateFlow<AjudaViewState> = _uiState

    fun updatePesquisa(pesquisa : String){
        _uiState.value = _uiState.value.copy(
            pesquisa = pesquisa
        )
    }

    fun updateCategoria(categoria : String){
        _uiState.value = _uiState.value.copy(
            categoria = categoria,
            pesquisa = "",
            aberto = null
        )
    }

    fun toggleTopico(id : String){
        _uiState.value = _uiState.value.copy(
            aberto = if (_uiState.value.aberto == id) null else id
        )
    }
}
