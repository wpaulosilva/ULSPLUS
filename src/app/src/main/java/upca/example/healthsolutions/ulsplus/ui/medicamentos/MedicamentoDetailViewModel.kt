package upca.example.healthsolutions.ulsplus.ui.medicamentos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.healthsolutions.ulsplus.models.Medicamento
import upca.example.healthsolutions.ulsplus.repositories.MedicamentoRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import javax.inject.Inject

data class MedicamentoDetailViewState (
    val medicamento : Medicamento? = null,
    val naoEncontrado : Boolean = false,
    val error : String? = null,
    val isLoading : Boolean = false
)

// ROADMAP M4.3: ficha do medicamento
@HiltViewModel
class MedicamentoDetailViewModel @Inject constructor(
    private val medicamentoRepository: MedicamentoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MedicamentoDetailViewState())
    val uiState : StateFlow<MedicamentoDetailViewState> = _uiState.asStateFlow()

    private var leitura : Job? = null

    fun fetchMedicamento(codigo : String){
        leitura?.cancel()
        leitura = medicamentoRepository.fetchMedicamento(codigo).onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(
                        medicamento = result.data,
                        naoEncontrado = result.data == null,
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
}
