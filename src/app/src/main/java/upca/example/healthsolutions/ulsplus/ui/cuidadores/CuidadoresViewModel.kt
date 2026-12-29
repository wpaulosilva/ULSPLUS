package upca.example.healthsolutions.ulsplus.ui.cuidadores

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.healthsolutions.ulsplus.models.Cuidador
import upca.example.healthsolutions.ulsplus.repositories.CuidadoresRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import javax.inject.Inject

// mensagens de erro do formulário (as mesmas do Figma)
const val ERRO_CUIDADOR_NOME = "Escreva o nome do cuidador."
const val ERRO_CUIDADOR_TELEFONE = "Escreva um número de telemóvel válido."
const val ERRO_CUIDADOR_ACORDO = "Escolha uma das opções."

data class ErrosCuidador(
    val nome : String? = null,
    val telefone : String? = null,
    val acordo : String? = null
) {
    val algum : Boolean
        get() = nome != null || telefone != null || acordo != null
}

// número português: 9 algarismos (pode ter +351 ou 00351 e espaços)
fun limparTelefone(telefone : String) : String {
    val digitos = telefone.filter { it.isDigit() }
    return when {
        digitos.startsWith("00351") -> digitos.drop(5)
        digitos.startsWith("351") && digitos.length == 12 -> digitos.drop(3)
        else -> digitos
    }
}

fun validarCuidador(nome : String, telefone : String, concordou : Boolean?) : ErrosCuidador = ErrosCuidador(
    nome = if (nome.isBlank()) ERRO_CUIDADOR_NOME else null,
    telefone = if (limparTelefone(telefone).length != 9) ERRO_CUIDADOR_TELEFONE else null,
    acordo = if (concordou == null) ERRO_CUIDADOR_ACORDO else null
)

// 912 345 678
fun formatarTelefone(telefone : String) : String {
    val d = limparTelefone(telefone)
    return if (d.length == 9) "${d.take(3)} ${d.substring(3, 6)} ${d.drop(6)}" else telefone.trim()
}

data class CuidadoresViewState(
    val cuidadores : List<Cuidador> = emptyList(),
    val aAdicionar : Boolean = false,
    val nome : String = "",
    val telefone : String = "",
    val concordou : Boolean? = null,
    val erros : ErrosCuidador = ErrosCuidador(),
    val aApagar : Cuidador? = null,
    val isLoading : Boolean = false,
    val error : String? = null
)

// ROADMAP M8.1: lista «Os meus cuidadores» e o formulário «Adicionar cuidador»
@HiltViewModel
class CuidadoresViewModel @Inject constructor(
    private val cuidadoresRepository: CuidadoresRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CuidadoresViewState())
    val uiState : StateFlow<CuidadoresViewState> = _uiState

    fun fetchCuidadores(){
        cuidadoresRepository.fetchCuidadores().onEach { tratar(it) }.launchIn(viewModelScope)
    }

    fun abrirFormulario(abrir : Boolean){
        _uiState.value = _uiState.value.copy(aAdicionar = abrir, nome = "", telefone = "",
            concordou = null, erros = ErrosCuidador())
    }

    fun updateNome(nome : String){
        _uiState.value = _uiState.value.copy(nome = nome, erros = _uiState.value.erros.copy(nome = null))
    }

    fun updateTelefone(telefone : String){
        _uiState.value = _uiState.value.copy(telefone = telefone, erros = _uiState.value.erros.copy(telefone = null))
    }

    fun updateConcordou(concordou : Boolean){
        _uiState.value = _uiState.value.copy(concordou = concordou, erros = _uiState.value.erros.copy(acordo = null))
    }

    fun guardar(){
        val estado = _uiState.value
        val erros = validarCuidador(estado.nome, estado.telefone, estado.concordou)
        if (erros.algum) {
            _uiState.value = estado.copy(erros = erros)
            return
        }
        val novo = Cuidador(
            id = System.currentTimeMillis().toString(),
            nome = estado.nome.trim(),
            telefone = formatarTelefone(estado.telefone),
            concordou = estado.concordou == true
        )
        _uiState.value = estado.copy(aAdicionar = false)
        cuidadoresRepository.guardarCuidadores(estado.cuidadores + novo).onEach { tratar(it) }.launchIn(viewModelScope)
    }

    fun pedirApagar(cuidador : Cuidador?){
        _uiState.value = _uiState.value.copy(aApagar = cuidador)
    }

    fun apagar(){
        val id = _uiState.value.aApagar?.id ?: return
        val novos = _uiState.value.cuidadores.filter { it.id != id }
        _uiState.value = _uiState.value.copy(aApagar = null)
        cuidadoresRepository.guardarCuidadores(novos).onEach { tratar(it) }.launchIn(viewModelScope)
    }

    private fun tratar(resultWrapper : ResultWrapper<List<Cuidador>>){
        when(resultWrapper){
            is ResultWrapper.Error -> {
                _uiState.value = _uiState.value.copy(isLoading = false,
                    error = "Não foi possível guardar os cuidadores neste telemóvel.")
            }
            is ResultWrapper.Loading -> {
                _uiState.value = _uiState.value.copy(isLoading = true)
            }
            is ResultWrapper.Success -> {
                _uiState.value = _uiState.value.copy(isLoading = false, error = null,
                    cuidadores = resultWrapper.data ?: emptyList())
            }
        }
    }
}
