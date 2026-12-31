package upca.example.healthsolutions.ulsplus.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import upca.example.healthsolutions.ulsplus.ui.medicacao.Lembretes
import upca.example.healthsolutions.ulsplus.ui.medicacao.datasDasTomas
import upca.example.healthsolutions.ulsplus.currentGreeting
import upca.example.healthsolutions.ulsplus.saudacaoComNome
import upca.example.healthsolutions.ulsplus.ui.medicacao.proximaPorConfirmar
import java.util.Date
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.models.Medicamento
import upca.example.healthsolutions.ulsplus.models.Toma
import upca.example.healthsolutions.ulsplus.repositories.MedicacaoRepository
import upca.example.healthsolutions.ulsplus.repositories.LoginRepository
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
    private val medicamentoRepository: MedicamentoRepository,
    private val loginRepository: LoginRepository,
    private val lembretes: Lembretes
) : ViewModel() {

    private val _uiState = MutableStateFlow(InicioViewState())
    val uiState : StateFlow<InicioViewState> = _uiState

    private var medicacaoJob : Job? = null
    private var medicamentoJob : Job? = null

    private var prazoMinutos : Long = 30
    private var tomas : List<Toma> = emptyList()
    private var tomasEmDia = false

    fun fetchProximaToma(){
        val uid = loginRepository.uidAtual() ?: return
        renovarTomas(uid)
        // nome para a saudação e prazo para confirmar (ROADMAP M1.3 / M6.2)
        loginRepository.fetchUtente().onEach { resultWrapper ->
            if (resultWrapper is ResultWrapper.Success) {
                prazoMinutos = resultWrapper.data?.prazoConfirmacao ?: 30
                _uiState.value = _uiState.value.copy(
                    greeting = saudacaoComNome(currentGreeting(), resultWrapper.data?.nome))
                escolherProximaToma(uid)
            }
        }.launchIn(viewModelScope)
        tomaRepository.fetchTomasPorTomar(uid).onEach { resultWrapper ->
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
                    tomas = resultWrapper.data ?: emptyList()
                    _uiState.value = _uiState.value.copy(isLoading = false, error = null)
                    escolherProximaToma(uid)
                }
            }
        }.launchIn(viewModelScope)
    }

    // ROADMAP M5.3: as tomas são criadas para 7 dias; quem só usa o Início também as renova.
    // ROADMAP M5.4: e volta a marcar os alarmes (ao sair da conta foram cancelados)
    private fun renovarTomas(uid : String){
        if (tomasEmDia) return
        tomasEmDia = true
        viewModelScope.launch {
            val resultado = medicacaoRepository.fetchMedicacoes(uid).first { it !is ResultWrapper.Loading }
            resultado.data?.let { lembretes.agendarTodas(it) }
            resultado.data?.forEach { m ->
                m.id?.let { tomaRepository.agendarTomas(uid, it, datasDasTomas(m)).launchIn(viewModelScope) }
            }
        }
    }

    // ROADMAP M5.3: tomas antigas por confirmar não aparecem como «próxima toma»
    private fun escolherProximaToma(uid : String){
        val toma = proximaPorConfirmar(tomas, Date(), prazoMinutos)
        _uiState.value = _uiState.value.copy(proximaToma = toma)
        // a toma só guarda o id da medicação
        if (toma?.idMedicacao != _uiState.value.medicacao?.id) {
            fetchMedicacao(uid, toma?.idMedicacao)
        }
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
        val uid = loginRepository.uidAtual() ?: return
        val toma = _uiState.value.proximaToma ?: return
        val tomaId = toma.id ?: return
        lembretes.fecharNotificacao(toma)
        tomaRepository.confirmar(uid, tomaId).onEach { resultWrapper ->
            if (resultWrapper is ResultWrapper.Error) {
                _uiState.value = _uiState.value.copy(
                    error = resultWrapper.message
                )
            }
        }.launchIn(viewModelScope)
    }
}
