package upca.example.healthsolutions.ulsplus.ui.seguranca

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.healthsolutions.ulsplus.repositories.textoDoErro
import upca.example.healthsolutions.ulsplus.repositories.ChecklistRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import javax.inject.Inject

// pontos da lista do protótipo do Figma («A minha casa é segura?») — conteúdo a validar pela ULSBE
val pontosCasaSegura = listOf(
    "Tapetes bem fixos",
    "Luz acesa à noite",
    "Corrimão nas escadas",
    "Chão livre de fios",
    "Sapatos fechados",
    "Tapete antiderrapante no duche"
)

const val LISTA_CASA = "casa-segura"

data class ChecklistViewState(
    val pontos : List<String> = pontosCasaSegura,
    val verificados : Set<Int> = emptySet(),
    val isLoading : Boolean = false,
    val error : String? = null
) {
    val feitos : Int
        get() = verificados.count { it in pontos.indices }
}

@HiltViewModel
class ChecklistViewModel @Inject constructor(
    private val checklistRepository: ChecklistRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChecklistViewState())
    val uiState : StateFlow<ChecklistViewState> = _uiState

    fun fetchVerificados(){
        checklistRepository.fetchVerificados(LISTA_CASA).onEach { tratar(it) }.launchIn(viewModelScope)
    }

    fun trocar(indice : Int){
        val atuais = _uiState.value.verificados
        val novos = if (indice in atuais) atuais - indice else atuais + indice
        _uiState.value = _uiState.value.copy(verificados = novos)
        checklistRepository.guardarVerificados(LISTA_CASA, novos).onEach { tratar(it) }.launchIn(viewModelScope)
    }

    fun recomecar(){
        _uiState.value = _uiState.value.copy(verificados = emptySet())
        checklistRepository.guardarVerificados(LISTA_CASA, emptySet()).onEach { tratar(it) }.launchIn(viewModelScope)
    }

    private fun tratar(resultWrapper : ResultWrapper<Set<Int>>){
        when(resultWrapper){
            is ResultWrapper.Error -> {
                _uiState.value = _uiState.value.copy(isLoading = false, error = textoDoErro(resultWrapper.message, "a verificação da casa"))
            }
            is ResultWrapper.Loading -> {
                _uiState.value = _uiState.value.copy(isLoading = true)
            }
            is ResultWrapper.Success -> {
                _uiState.value = _uiState.value.copy(isLoading = false, error = null,
                    verificados = resultWrapper.data ?: emptySet())
            }
        }
    }
}
