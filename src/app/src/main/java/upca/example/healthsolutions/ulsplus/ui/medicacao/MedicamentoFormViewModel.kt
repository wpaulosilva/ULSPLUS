package upca.example.healthsolutions.ulsplus.ui.medicacao

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.repositories.LoginRepository
import upca.example.healthsolutions.ulsplus.repositories.MedicacaoRepository
import upca.example.healthsolutions.ulsplus.repositories.MedicamentoRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import upca.example.healthsolutions.ulsplus.repositories.TomaRepository
import javax.inject.Inject

const val NOVA_MEDICACAO = "nova"
const val AVISO_CODIGO_INVALIDO = "Este código não parece ser o de um medicamento. Procure o quadrado pequeno na caixa ou escreva o nome."
const val AVISO_SEM_LEITOR = "Não foi possível abrir a câmara. Pode escrever o nome do medicamento."

data class MedicamentoFormViewState(
    val id : String? = null,
    val nome : String = "",
    val dose : String = "",
    val seNecessario : Boolean = false,
    // como no Figma, começa com «2 vezes» por dia
    val horarios : List<String> = horasDaFrequencia(2),
    val dias : List<Boolean> = List(7) { true },
    val isLoading : Boolean = false,
    val error : String? = null,
    val confirmarApagar : Boolean = false,
    val terminado : Boolean = false,
    // ROADMAP M4.4/M4.5: código lido na caixa e o que se encontrou no catálogo
    val codigo : String? = null,
    val caixa : CodigoCaixa? = null,
    val noCatalogo : Boolean? = null,
    val avisoLeitura : String? = null,
    // campos do modelo que este ecrã não mostra (para não se perderem ao editar)
    val original : Medicacao? = null
) {
    val editar : Boolean
        get() = id != null

    fun paraMedicacao() : Medicacao = (original ?: Medicacao()).copy(
        id = id,
        codigoMedicamento = codigo,
        nome = nome.trim(),
        dose = dose.trim(),
        horarios = if (seNecessario) emptyList() else ordenarHoras(horarios),
        diasSemana = diasParaTexto(dias),
        seNecessario = seNecessario
    )
}

// ROADMAP M5.1: adicionar, editar e apagar um medicamento
@HiltViewModel
class MedicamentoFormViewModel @Inject constructor(
    private val loginRepository: LoginRepository,
    private val medicacaoRepository: MedicacaoRepository,
    private val tomaRepository: TomaRepository,
    private val lembretes: Lembretes,
    private val medicamentoRepository: MedicamentoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MedicamentoFormViewState())
    val uiState : StateFlow<MedicamentoFormViewState> = _uiState

    private var aberto = false
    private var leitura : Job? = null

    fun abrir(medicacaoId : String){
        if (aberto) return
        aberto = true
        if (medicacaoId == NOVA_MEDICACAO) return
        val uid = loginRepository.uidAtual() ?: return
        leitura = medicacaoRepository.fetchMedicacao(uid, medicacaoId).onEach { resultWrapper ->
            when(resultWrapper){
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = "Não foi possível abrir este medicamento.")
                }
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true)
                }
                is ResultWrapper.Success -> {
                    val m = resultWrapper.data
                    _uiState.value = if (m == null) _uiState.value.copy(isLoading = false)
                    else MedicamentoFormViewState(
                        id = m.id,
                        nome = m.nome.orEmpty(),
                        dose = m.dose.orEmpty(),
                        seNecessario = m.seNecessario,
                        horarios = if (m.seNecessario) horasDaFrequencia(1) else m.horarios,
                        dias = textoParaDias(m.diasSemana),
                        codigo = m.codigoMedicamento,
                        original = m
                    )
                    leitura?.cancel()   // só precisamos de ler uma vez
                }
            }
        }.launchIn(viewModelScope)
    }

    // ROADMAP M4.4: texto lido pela câmara no código da caixa
    fun codigoLido(lido : String?){
        val caixa = lerCodigoCaixa(lido)
        if (caixa == null) {
            _uiState.value = _uiState.value.copy(avisoLeitura = AVISO_CODIGO_INVALIDO, caixa = null, noCatalogo = null)
            return
        }
        _uiState.value = _uiState.value.copy(caixa = caixa, codigo = caixa.codigos.first(),
            noCatalogo = null, avisoLeitura = null, error = null)
        procurarNoCatalogo(caixa.codigos)
    }

    fun erroLeitura(){
        _uiState.value = _uiState.value.copy(avisoLeitura = AVISO_SEM_LEITOR)
    }

    // ROADMAP M4.5: procura o código no catálogo (primeiro o nacional, depois o GTIN)
    private fun procurarNoCatalogo(codigos : List<String>){
        val codigo = codigos.firstOrNull() ?: return
        var job : Job? = null
        job = medicamentoRepository.fetchMedicamento(codigo).onEach { resultWrapper ->
            when(resultWrapper){
                is ResultWrapper.Loading -> {}
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(noCatalogo = false)
                    job?.cancel()
                }
                is ResultWrapper.Success -> {
                    val m = resultWrapper.data
                    if (m == null && codigos.size > 1) {
                        job?.cancel(); procurarNoCatalogo(codigos.drop(1)); return@onEach
                    }
                    val estado = _uiState.value
                    _uiState.value = if (m == null) estado.copy(noCatalogo = false)
                    else estado.copy(
                        noCatalogo = true,
                        codigo = codigo,
                        nome = listOfNotNull(m.nome, m.dosagem).joinToString(" ").ifBlank { estado.nome }
                    )
                    job?.cancel()
                }
            }
        }.launchIn(viewModelScope)
    }

    fun esquecerCodigo(){
        _uiState.value = _uiState.value.copy(codigo = null, caixa = null, noCatalogo = null, avisoLeitura = null)
    }

    fun updateNome(nome : String){ _uiState.value = _uiState.value.copy(nome = nome, error = null) }
    fun updateDose(dose : String){ _uiState.value = _uiState.value.copy(dose = dose, error = null) }

    // 1, 2 ou 3 vezes por dia; 0 = só se precisar
    fun escolherFrequencia(vezes : Int){
        _uiState.value = _uiState.value.copy(
            seNecessario = vezes == 0,
            horarios = if (vezes == 0) _uiState.value.horarios else horasDaFrequencia(vezes),
            error = null
        )
    }

    fun mudarHora(indice : Int, novaHora : String){
        val horas = _uiState.value.horarios.toMutableList()
        if (indice in horas.indices) horas[indice] = novaHora
        _uiState.value = _uiState.value.copy(horarios = horas, error = null)
    }

    fun juntarHora(novaHora : String){
        _uiState.value = _uiState.value.copy(horarios = _uiState.value.horarios + novaHora, seNecessario = false, error = null)
    }

    fun tirarHora(indice : Int){
        _uiState.value = _uiState.value.copy(horarios = _uiState.value.horarios.filterIndexed { i, _ -> i != indice })
    }

    fun trocarDia(dia : Int){
        _uiState.value = _uiState.value.copy(
            dias = _uiState.value.dias.mapIndexed { i, d -> if (i == dia) !d else d },
            error = null
        )
    }

    fun guardar(){
        val uid = loginRepository.uidAtual()
        if (uid == null) {
            _uiState.value = _uiState.value.copy(error = ERRO_SEM_SESSAO)
            return
        }
        val medicacao = _uiState.value.paraMedicacao()
        val erro = validarMedicacao(medicacao)
        if (erro != null) {
            _uiState.value = _uiState.value.copy(error = erro)
            return
        }
        medicacaoRepository.guardarMedicacao(uid, medicacao).onEach { resultWrapper ->
            when(resultWrapper){
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = "Não foi possível guardar. Tente outra vez.")
                }
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true)
                }
                is ResultWrapper.Success -> {
                    val guardada = resultWrapper.data ?: return@onEach
                    lembretes.agendar(guardada)
                    tomaRepository.agendarTomas(uid, guardada.id!!, datasDasTomas(guardada)).launchIn(viewModelScope)
                    _uiState.value = _uiState.value.copy(isLoading = false, terminado = true)
                }
            }
        }.launchIn(viewModelScope)
    }

    fun pedirApagar(confirmar : Boolean){
        _uiState.value = _uiState.value.copy(confirmarApagar = confirmar)
    }

    fun apagar(){
        val uid = loginRepository.uidAtual() ?: return
        val id = _uiState.value.id ?: return
        lembretes.cancelar(id)
        // apaga as tomas que ainda não aconteceram; as passadas ficam no histórico
        tomaRepository.agendarTomas(uid, id, emptyList()).launchIn(viewModelScope)
        medicacaoRepository.apagarMedicacao(uid, id).onEach { resultWrapper ->
            if (resultWrapper is ResultWrapper.Success) {
                _uiState.value = _uiState.value.copy(confirmarApagar = false, terminado = true)
            }
            if (resultWrapper is ResultWrapper.Error) {
                _uiState.value = _uiState.value.copy(confirmarApagar = false, error = "Não foi possível apagar. Tente outra vez.")
            }
        }.launchIn(viewModelScope)
    }
}
