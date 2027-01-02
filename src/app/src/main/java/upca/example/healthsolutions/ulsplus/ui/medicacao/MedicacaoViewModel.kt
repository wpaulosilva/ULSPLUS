package upca.example.healthsolutions.ulsplus.ui.medicacao

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.repositories.LoginRepository
import upca.example.healthsolutions.ulsplus.repositories.MedicacaoRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import upca.example.healthsolutions.ulsplus.repositories.TomaRepository
import java.util.Calendar
import java.util.Date
import javax.inject.Inject

data class MedicacaoViewState(
    val medicacoes : List<Medicacao> = emptyList(),
    val isLoading : Boolean = false,
    val error : String? = null,
    val podeNotificar : Boolean = true,
    // ROADMAP M6.1: o Android deixa tocar à hora certa?
    val horaExata : Boolean = true,
    // ROADMAP M5.3: «Só se precisar» — última toma registada e confirmação de «Tomei agora»
    val ultimas : Map<String, Date> = emptyMap(),
    val confirmarTomei : Medicacao? = null,
    val verSubstancias : Boolean = false
) {
    val repetidas : Map<String, List<String>> = substanciasRepetidas(medicacoes)
}

// ROADMAP M5.1: lista «A minha medicação»
@HiltViewModel
class MedicacaoViewModel @Inject constructor(
    private val loginRepository: LoginRepository,
    private val medicacaoRepository: MedicacaoRepository,
    private val tomaRepository: TomaRepository,
    private val lembretes: Lembretes
) : ViewModel() {

    private val _uiState = MutableStateFlow(MedicacaoViewState())
    val uiState : StateFlow<MedicacaoViewState> = _uiState

    private var aCarregar = false
    private var tomasEmDia = false

    fun fetchMedicacoes(){
        atualizarPermissao()
        if (aCarregar) return
        val uid = loginRepository.uidAtual()
        if (uid == null) {
            _uiState.value = _uiState.value.copy(error = ERRO_SEM_SESSAO)
            return
        }
        aCarregar = true
        medicacaoRepository.fetchMedicacoes(uid).onEach { resultWrapper ->
            when(resultWrapper){
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Não foi possível abrir a sua medicação. Verifique a ligação à internet."
                    )
                }
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true)
                }
                is ResultWrapper.Success -> {
                    val medicacoes = resultWrapper.data ?: emptyList()
                    _uiState.value = _uiState.value.copy(isLoading = false, error = null, medicacoes = medicacoes)
                    // uma vez por visita: põe em dia as tomas dos próximos 7 dias e os alarmes
                    if (!tomasEmDia) {
                        tomasEmDia = true
                        agendarLembretes(medicacoes)
                        tomaRepository.agendarTomasDeTodas(uid, datasDeTodas(medicacoes)).launchIn(viewModelScope)
                    }
                }
            }
        }.launchIn(viewModelScope)
        // ROADMAP M10.1: o histórico vem depois, porque a lista não precisa dele para aparecer
        val desde = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -DIAS_HISTORICO) }.time
        tomaRepository.fetchTomasDesde(uid, desde).onEach { resultWrapper ->
            if (resultWrapper is ResultWrapper.Success) {
                _uiState.value = _uiState.value.copy(ultimas = ultimasTomadas(resultWrapper.data ?: emptyList()))
            }
        }.launchIn(viewModelScope)
    }

    fun abrirSubstancias(abrir : Boolean){
        _uiState.value = _uiState.value.copy(verSubstancias = abrir)
    }

    fun pedirTomei(m : Medicacao?){
        _uiState.value = _uiState.value.copy(confirmarTomei = m)
    }

    fun tomeiAgora(){
        val uid = loginRepository.uidAtual() ?: return
        val id = _uiState.value.confirmarTomei?.id ?: return
        _uiState.value = _uiState.value.copy(confirmarTomei = null)
        tomaRepository.registarTomaAgora(uid, id).launchIn(viewModelScope)
    }

    fun atualizarPermissao(){
        val antes = _uiState.value.horaExata
        val agora = lembretes.horaExata()
        _uiState.value = _uiState.value.copy(podeNotificar = lembretes.podeNotificar(), horaExata = agora)
        // acabou de dar autorização: volta a marcar os alarmes à hora certa
        if (!antes && agora) agendarLembretes(_uiState.value.medicacoes)
    }

    // ROADMAP M10.1: fora da thread do ecrã, porque marcar muitos alarmes atrasava a lista
    private fun agendarLembretes(medicacoes : List<Medicacao>){
        viewModelScope.launch(Dispatchers.IO) {
            lembretes.agendarTodas(medicacoes)
        }
    }
}
