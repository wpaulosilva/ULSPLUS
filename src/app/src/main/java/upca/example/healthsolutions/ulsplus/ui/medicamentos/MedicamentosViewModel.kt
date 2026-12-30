package upca.example.healthsolutions.ulsplus.ui.medicamentos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.healthsolutions.ulsplus.repositories.MedicamentoRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import javax.inject.Inject

data class MedicamentosViewState (
    val medicamentos : List<ResultadoPesquisa> = emptyList(),
    val pesquisa : String = "",
    val error : String? = null,
    val isLoading : Boolean = false
) {
    val resultados : List<ResultadoPesquisa> = pesquisarMedicamentos(medicamentos, pesquisa)
    // ainda não escreveu o suficiente para pesquisar
    val porEscrever : Boolean = !podePesquisar(pesquisa)
}

// ROADMAP M4.3: «Escolher da lista»
@HiltViewModel
class MedicamentosViewModel @Inject constructor(
    private val medicamentoRepository: MedicamentoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MedicamentosViewState())
    val uiState : StateFlow<MedicamentosViewState> = _uiState.asStateFlow()

    private var leitura : Job? = null

    // ao voltar da ficha a lista já está carregada
    fun abrir(){
        if (leitura == null && !_uiState.value.porEscrever) fetchMedicamentos()
    }

    // ROADMAP M4.3: pede ao Firestore só as fichas que começam pelo que se escreveu
    fun fetchMedicamentos(){
        leitura?.cancel()
        val pesquisa = _uiState.value.pesquisa
        if (!podePesquisar(pesquisa)) {
            leitura = null
            _uiState.value = _uiState.value.copy(medicamentos = emptyList(), isLoading = false, error = null)
            return
        }
        leitura = medicamentoRepository.pesquisarCatalogo(pesquisa).onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(
                        medicamentos = agruparMedicamentos(result.data ?: emptyList()),
                        isLoading = false,
                        error = null
                    )
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    private var espera : Job? = null

    // espera que o utente pare de escrever antes de pesquisar
    fun updatePesquisa(pesquisa : String){
        _uiState.value = _uiState.value.copy(pesquisa = pesquisa)
        espera?.cancel()
        espera = viewModelScope.launch {
            delay(350)
            fetchMedicamentos()
        }
    }
}
