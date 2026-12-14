package upca.example.healthsolutions.ulsplus.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.healthsolutions.ulsplus.currentGreeting
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.models.Medicamento
import upca.example.healthsolutions.ulsplus.models.Toma
import upca.example.healthsolutions.ulsplus.repositories.MedicacaoRepository
import upca.example.healthsolutions.ulsplus.repositories.MedicamentoRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import upca.example.healthsolutions.ulsplus.repositories.TomaRepository
import javax.inject.Inject

data class InicioViewState(
    val greeting: String = currentGreeting(),
    val proximaToma: Toma? = null,
    val medicacao: Medicacao? = null,
    val medicamento: Medicamento? = null,
    val isLoading : Boolean = false,
    val error : String? = null
)

@HiltViewModel
class InicioViewModel @Inject constructor(
    private val tomaRepository: TomaRepository,
    private val medicacaoRepository: MedicacaoRepository,
    private val medicamentoRepository: MedicamentoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InicioViewState())
    val uiState : StateFlow<InicioViewState> = _uiState

    private var medicacaoJob : Job? = null
    private var medicamentoJob : Job? = null

    fun fetchProximaToma(){
        val currentUser = Firebase.auth.currentUser
        val uid = currentUser?.uid ?: return
        tomaRepository.fetchProximaToma(uid).onEach { resultWrapper ->
            when(resultWrapper){
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = resultWrapper.message
                    )
                }
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = true
                    )
                }
                is ResultWrapper.Success -> {
                    val toma = resultWrapper.data
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null,
                        proximaToma = toma
                    )
                    // a toma só guarda o id da medicação
                    if (toma?.idMedicacao != _uiState.value.medicacao?.id) {
                        fetchMedicacao(uid, toma?.idMedicacao)
                    }
                }
            }
        }.launchIn(viewModelScope)
    }

    private fun fetchMedicacao(uid : String, medicacaoId : String?){
        medicacaoJob?.cancel()
        if (medicacaoId == null) {
            _uiState.value = _uiState.value.copy(medicacao = null, medicamento = null)
            return
        }
        medicacaoJob = medicacaoRepository.fetchMedicacao(uid, medicacaoId).onEach { resultWrapper ->
            if (resultWrapper is ResultWrapper.Success) {
                val medicacao = resultWrapper.data
                _uiState.value = _uiState.value.copy(medicacao = medicacao)
                fetchMedicamento(medicacao?.codigoMedicamento)
            }
        }.launchIn(viewModelScope)
    }

    private fun fetchMedicamento(codigo : String?){
        medicamentoJob?.cancel()
        if (codigo == null) {
            _uiState.value = _uiState.value.copy(medicamento = null)
            return
        }
        medicamentoJob = medicamentoRepository.fetchMedicamento(codigo).onEach { resultWrapper ->
            if (resultWrapper is ResultWrapper.Success) {
                _uiState.value = _uiState.value.copy(medicamento = resultWrapper.data)
            }
        }.launchIn(viewModelScope)
    }

    fun confirmarToma(){
        val currentUser = Firebase.auth.currentUser
        val uid = currentUser?.uid ?: return
        val tomaId = _uiState.value.proximaToma?.id ?: return
        tomaRepository.confirmar(uid, tomaId).onEach { resultWrapper ->
            if (resultWrapper is ResultWrapper.Error) {
                _uiState.value = _uiState.value.copy(
                    error = resultWrapper.message
                )
            }
        }.launchIn(viewModelScope)
    }
}
