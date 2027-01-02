package upca.example.healthsolutions.ulsplus.ui.medicacao

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.healthsolutions.ulsplus.models.Cuidador
import upca.example.healthsolutions.ulsplus.models.EstadoToma
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.models.Toma
import upca.example.healthsolutions.ulsplus.repositories.CuidadoresRepository
import upca.example.healthsolutions.ulsplus.repositories.LoginRepository
import upca.example.healthsolutions.ulsplus.repositories.MedicacaoRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import upca.example.healthsolutions.ulsplus.repositories.TomaRepository
import java.util.Date
import javax.inject.Inject

data class HistoricoViewState(
    val tomas : List<Toma> = emptyList(),
    val medicacoes : Map<String, Medicacao> = emptyMap(),
    val prazoMinutos : Long = 30,
    val isLoading : Boolean = false,
    val error : String? = null,
    val cuidadores : List<Cuidador> = emptyList()
) {
    fun nomeDe(t : Toma) : String {
        val m = medicacoes[t.idMedicacao] ?: return "Medicamento apagado"
        return listOfNotNull(m.nome, m.dose?.takeIf { it.isNotBlank() }).joinToString(" · ")
    }
}

// ROADMAP M5.3: histórico das tomas dos últimos 7 dias
@HiltViewModel
class HistoricoViewModel @Inject constructor(
    private val loginRepository: LoginRepository,
    private val medicacaoRepository: MedicacaoRepository,
    private val tomaRepository: TomaRepository,
    private val cuidadoresRepository: CuidadoresRepository,
    private val lembretes: Lembretes,
    private val avisosCuidador: AvisosCuidador
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoricoViewState())
    val uiState : StateFlow<HistoricoViewState> = _uiState

    private var aberto = false

    fun abrir(){
        if (aberto) return
        val uid = loginRepository.uidAtual()
        if (uid == null) {
            _uiState.value = _uiState.value.copy(error = ERRO_SEM_SESSAO)
            return
        }
        aberto = true

        // prazo para confirmar (do perfil do utente)
        loginRepository.fetchUtente().onEach { resultWrapper ->
            if (resultWrapper is ResultWrapper.Success) {
                _uiState.value = _uiState.value.copy(prazoMinutos = resultWrapper.data?.prazoConfirmacao ?: 30)
            }
        }.launchIn(viewModelScope)

        cuidadoresRepository.fetchCuidadores().onEach { resultWrapper ->
            if (resultWrapper is ResultWrapper.Success) {
                _uiState.value = _uiState.value.copy(cuidadores = resultWrapper.data ?: emptyList())
            }
        }.launchIn(viewModelScope)

        // nomes dos medicamentos
        medicacaoRepository.fetchMedicacoes(uid).onEach { resultWrapper ->
            if (resultWrapper is ResultWrapper.Success) {
                _uiState.value = _uiState.value.copy(
                    medicacoes = (resultWrapper.data ?: emptyList()).filter { it.id != null }.associateBy { it.id!! }
                )
            }
        }.launchIn(viewModelScope)

        tomaRepository.fetchTomasDesde(uid, inicioDoHistorico(Date())).onEach { resultWrapper ->
            when(resultWrapper){
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Não foi possível abrir o histórico. Verifique a ligação à internet."
                    )
                }
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true)
                }
                is ResultWrapper.Success -> {
                    val tomas = resultWrapper.data ?: emptyList()
                    _uiState.value = _uiState.value.copy(isLoading = false, error = null, tomas = tomas)
                    // as que passaram o prazo ficam «não confirmadas» no Firestore
                    val expiradas = tomasExpiradas(tomas, Date(), _uiState.value.prazoMinutos)
                    if (expiradas.isNotEmpty()) {
                        tomaRepository.marcarNaoConfirmadas(uid, expiradas.mapNotNull { it.id }).launchIn(viewModelScope)
                        // ROADMAP M8.2: o histórico pode dar pelo fim do prazo antes do alarme
                        avisosCuidador.pedir(uid, expiradas.map { it.copy(estado = EstadoToma.naoConfirmada) })
                    }
                }
            }
        }.launchIn(viewModelScope)
    }

    fun confirmar(toma : Toma){
        val uid = loginRepository.uidAtual() ?: return
        val id = toma.id ?: return
        lembretes.fecharNotificacao(toma)
        tomaRepository.confirmar(uid, id).launchIn(viewModelScope)
    }
}
