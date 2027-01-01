package upca.example.healthsolutions.ulsplus.ui.medicacao

import android.content.Context
import java.io.File
import kotlinx.coroutines.CancellationException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import com.google.firebase.firestore.FirebaseFirestoreException
import upca.example.healthsolutions.ulsplus.models.Medicamento
import upca.example.healthsolutions.ulsplus.repositories.ConsultaCaixa
import upca.example.healthsolutions.ulsplus.ui.medicamentos.nomeComDosagem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import com.google.firebase.Timestamp
import upca.example.healthsolutions.ulsplus.models.Medicacao
import java.util.Calendar
import java.util.Date
import upca.example.healthsolutions.ulsplus.repositories.LoginRepository
import upca.example.healthsolutions.ulsplus.repositories.MedicacaoRepository
import upca.example.healthsolutions.ulsplus.repositories.MedicamentoRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import upca.example.healthsolutions.ulsplus.repositories.TomaRepository
import javax.inject.Inject

const val NOVA_MEDICACAO = "nova"
const val AVISO_CODIGO_INVALIDO = "Não reconhecemos o código. Tente ler o quadrado ou o código de barras da caixa ou escreva o nome."
const val AVISO_SEM_LEITOR = "Não foi possível abrir a câmara. Pode escrever o número de registo ou o nome do medicamento."

data class MedicamentoFormViewState(
    val id : String? = null,
    val nome : String = "",
    val dose : String = "",
    val seNecessario : Boolean = false,
    // como no Figma, começa com «2 vezes» por dia
    val horarios : List<String> = horasDaFrequencia(2),
    val dias : List<Boolean> = List(7) { true },
    // ROADMAP M5.1: último dia do tratamento (null = sempre) e pausa sem apagar
    val fim : Date? = null,
    val suspensa : Boolean = false,
    val isLoading : Boolean = false,
    val error : String? = null,
    val confirmarApagar : Boolean = false,
    val terminado : Boolean = false,
    // ROADMAP M4.4/M4.5: código lido na caixa e o que se encontrou no catálogo
    val codigo : String? = null,
    val caixa : CodigoCaixa? = null,
    val noCatalogo : Boolean? = null,
    val ficha : Medicamento? = null,
    val doInfomed : Boolean = false,
    val aConsultar : Boolean = false,
    val consultaPendente : Boolean = false,
    val avisoLeitura : String? = null,
    val textoFoto: TextoCaixa? = null,
    val candidatos: List<Medicamento> = emptyList(),
    // ROADMAP M5.2: substâncias ativas da ficha escolhida, para o aviso de repetido
    val substancias : List<String> = emptyList(),
    // ROADMAP M5.2: o medicamento da lista que parece ser o mesmo (pede confirmação antes de guardar)
    val avisoRepetido : String? = null,
    val mesmaSubstancia : Boolean = false,
    // campos do modelo que este ecrã não mostra (para não se perderem ao editar)
    val original : Medicacao? = null
) {
    val editar : Boolean
        get() = id != null

    // ROADMAP M5.2: sem as substâncias da ficha, o aviso de repetido só compara o nome
    val substanciaPorVerificar : Boolean
        get() = nome.isNotBlank() && substancias.isEmpty() && !aConsultar

    fun paraMedicacao() : Medicacao = (original ?: Medicacao()).copy(
        id = id,
        codigoMedicamento = codigo,
        nome = nome.trim(),
        dose = dose.trim(),
        horarios = if (seNecessario) emptyList() else ordenarHoras(horarios),
        diasSemana = diasParaTexto(dias),
        seNecessario = seNecessario,
        dataInicio = original?.dataInicio ?: Timestamp(Date()),
        dataFim = fim?.let { Timestamp(it) },
        suspensa = suspensa,
        substanciasAtivas = substancias
    )

    // ROADMAP M4.4: se já havia o código de outra caixa, o nome era o dessa e não pode ficar com o código novo
    fun comCaixa(nova : CodigoCaixa) : MedicamentoFormViewState = copy(
        caixa = nova,
        codigo = nova.codigos.first(),
        nome = if (codigo == null || codigo in nova.codigos || nova.gtin != null && nova.gtin == caixa?.gtin) nome else "",
        noCatalogo = null,
        ficha = null,
        doInfomed = false,
        aConsultar = true,
        consultaPendente = false,
        avisoLeitura = null,
        textoFoto = null,
        candidatos = emptyList(),
        substancias = emptyList(),
        error = null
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
    private var pesquisa : Job? = null
    // a lista do utente, para ver se o medicamento já lá está (ROADMAP M5.2)
    private var lista : List<Medicacao> = emptyList()

    fun abrir(medicacaoId : String){
        if (aberto) return
        aberto = true
        loginRepository.uidAtual()?.let { uid ->
            medicacaoRepository.fetchMedicacoes(uid).onEach { resultWrapper ->
                if (resultWrapper is ResultWrapper.Success) lista = resultWrapper.data ?: emptyList()
            }.launchIn(viewModelScope)
        }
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
                        fim = m.dataFim?.toDate(),
                        suspensa = m.suspensa,
                        codigo = m.codigoMedicamento,
                        substancias = m.substanciasAtivas,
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
            _uiState.value = _uiState.value.copy(avisoLeitura = AVISO_CODIGO_INVALIDO)
            return
        }
        consultarCaixa(caixa)
    }

    fun erroLeitura(){
        _uiState.value = _uiState.value.copy(avisoLeitura = AVISO_SEM_LEITOR)
    }

    fun pesquisarNumero(valor: String) {
        val numero = numeroRegisto(valor) ?: return
        consultarCaixa(CodigoCaixa(nacional = numero))
    }

    fun lerFoto(context: Context, foto: File, lerCodigo: Boolean) {
        pesquisa?.cancel()
        _uiState.value = _uiState.value.copy(aConsultar = true, avisoLeitura = null, candidatos = emptyList())
        pesquisa = viewModelScope.launch {
            val leitura = try {
                if (lerCodigo) {
                    val codigo = reconhecerCodigo(context, foto)
                    _uiState.value = _uiState.value.copy(aConsultar = false)
                    codigoLido(codigo)
                    return@launch
                }
                reconhecerCaixa(context, foto)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            _uiState.value = _uiState.value.copy(
                aConsultar = false,
                textoFoto = leitura?.takeIf { it.numero.isNotEmpty() || it.nome.isNotEmpty() },
                avisoLeitura = when {
                    lerCodigo -> AVISO_CODIGO_INVALIDO
                    leitura == null || leitura.numero.isEmpty() && leitura.nome.isEmpty() ->
                        "Não foi possível ler o texto. Fotografe a frente da caixa com boa luz ou escreva o nome."
                    else -> null
                }
            )
        }
    }

    fun pesquisarFoto(texto: TextoCaixa) {
        if (numeroRegisto(texto.numero) != null) {
            pesquisarNumero(texto.numero)
            return
        }
        pesquisa?.cancel()
        _uiState.value = _uiState.value.copy(aConsultar = true, textoFoto = texto, avisoLeitura = null)
        pesquisa = viewModelScope.launch {
            val fichas = try {
                medicamentoRepository.pesquisarPorNome(texto.nome, texto.forma)
            } catch (e: FirebaseFirestoreException) {
                null
            }
            _uiState.value = _uiState.value.copy(
                aConsultar = false,
                candidatos = ordenarCandidatos(texto, fichas.orEmpty()),
                avisoLeitura = when {
                    fichas == null -> "Não foi possível consultar os medicamentos. Verifique a ligação."
                    fichas.isEmpty() -> "Nenhum resultado. Corrija o nome ou indique o NN da caixa."
                    else -> null
                }
            )
        }
    }

    fun corrigirPesquisaFoto() {
        _uiState.value = _uiState.value.copy(candidatos = emptyList())
    }

    fun cancelarFoto() {
        _uiState.value = _uiState.value.copy(textoFoto = null, candidatos = emptyList(), avisoLeitura = null)
    }

    fun escolherFoto(ficha: Medicamento) {
        esquecerCodigo()
        _uiState.value = _uiState.value.copy(
            ficha = ficha,
            codigo = ficha.codigo,
            substancias = ficha.substanciasAtivas,
            nome = nomeComDosagem(ficha),
            noCatalogo = true,
            doInfomed = ficha.codigo == null,
            error = null
        )
    }

    fun repetirConsultaPendente() {
        val estado = _uiState.value
        if (estado.consultaPendente && !estado.aConsultar) estado.caixa?.let(::consultarCaixa)
    }

    private fun consultarCaixa(caixa: CodigoCaixa) {
        pesquisa?.cancel()
        _uiState.value = _uiState.value.comCaixa(caixa)
        pesquisa = viewModelScope.launch {
            val resultado = try {
                medicamentoRepository.identificarCaixa(caixa.nacional, caixa.gtin)
            } catch (e: FirebaseFirestoreException) {
                ConsultaCaixa(null, falhou = true)
            }
            val estado = _uiState.value
            val ficha = resultado.medicamento
            _uiState.value = estado.copy(
                aConsultar = false,
                consultaPendente = resultado.falhou,
                ficha = ficha,
                substancias = ficha?.substanciasAtivas.orEmpty(),
                doInfomed = resultado.doInfomed,
                noCatalogo = if (ficha == null && resultado.falhou) null else ficha != null,
                codigo = ficha?.codigo ?: estado.codigo,
                nome = ficha?.let(::nomeComDosagem)?.ifBlank { estado.nome } ?: estado.nome,
                avisoLeitura = if (ficha == null && resultado.falhou)
                    "Não foi possível concluir a pesquisa. Verifique a ligação ou escreva o nome da caixa."
                else null
            )
        }
    }

    // ROADMAP M4.3: escolhido em «Escolher da lista»
    fun escolhidoDaLista(codigo : String){
        esquecerCodigo()
        _uiState.value = _uiState.value.copy(codigo = codigo, aConsultar = true, error = null)
        pesquisa = viewModelScope.launch {
            val resultado = medicamentoRepository.fetchMedicamento(codigo).first { it !is ResultWrapper.Loading }
            val ficha = resultado.data
            _uiState.value = _uiState.value.copy(
                aConsultar = false,
                noCatalogo = ficha != null,
                substancias = ficha?.substanciasAtivas.orEmpty(),
                nome = ficha?.let(::nomeComDosagem) ?: _uiState.value.nome,
                avisoLeitura = if (resultado is ResultWrapper.Error) "Não foi possível consultar a lista." else null
            )
        }
    }

    fun esquecerCodigo(){
        pesquisa?.cancel()
        _uiState.value = _uiState.value.copy(
            codigo = null, caixa = null, noCatalogo = null, avisoLeitura = null,
            ficha = null, doInfomed = false, aConsultar = false, consultaPendente = false,
            textoFoto = null, candidatos = emptyList(), substancias = emptyList()
        )
    }

    fun updateNome(nome : String){
        // Um nome editado manualmente pode identificar outro medicamento.
        val estado = _uiState.value
        if (estado.ficha != null || estado.aConsultar || estado.codigo != null && (estado.noCatalogo != false || estado.consultaPendente)) {
            esquecerCodigo()
        }
        _uiState.value = _uiState.value.copy(nome = nome, error = null)
    }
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

    fun guardar(mesmoRepetido : Boolean = false){
        val uid = loginRepository.uidAtual()
        if (uid == null) {
            _uiState.value = _uiState.value.copy(error = ERRO_SEM_SESSAO)
            return
        }
        val medicacao = _uiState.value.paraMedicacao()
        // só se queixa da data se o utente a mudou (um tratamento antigo pode já ter terminado)
        val fimMudou = _uiState.value.fim != _uiState.value.original?.dataFim?.toDate()
        val erro = validarMedicacao(medicacao) ?: if (fimMudou) validarFim(_uiState.value.fim, Calendar.getInstance()) else null
        if (erro != null) {
            _uiState.value = _uiState.value.copy(error = erro)
            return
        }
        val repetido = medicamentoRepetido(medicacao, lista)
        if (repetido != null && !mesmoRepetido) {
            _uiState.value = _uiState.value.copy(
                avisoRepetido = textoAvisoRepetido(repetido, medicacao),
                mesmaSubstancia = repetidoPelaSubstancia(repetido, medicacao)
            )
            return
        }
        _uiState.value = _uiState.value.copy(avisoRepetido = null)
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
                    // o horário pode ter mudado: tira também o adiado
                    lembretes.cancelar(guardada.id!!)
                    lembretes.agendar(guardada)
                    tomaRepository.agendarTomas(uid, guardada.id!!, datasDasTomas(guardada)).launchIn(viewModelScope)
                    _uiState.value = _uiState.value.copy(isLoading = false, terminado = true)
                }
            }
        }.launchIn(viewModelScope)
    }

    fun escolherFim(fim : Date?){
        _uiState.value = _uiState.value.copy(fim = fim, error = null)
    }

    fun escolherPausa(pausa : Boolean){
        _uiState.value = _uiState.value.copy(suspensa = pausa, error = null)
    }

    fun fecharAvisoRepetido(){
        _uiState.value = _uiState.value.copy(avisoRepetido = null)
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
