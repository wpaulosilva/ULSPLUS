package upca.example.healthsolutions.ulsplus.ui.cuidadores

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.healthsolutions.ulsplus.models.Cuidador
import upca.example.healthsolutions.ulsplus.models.EstadoCuidador
import upca.example.healthsolutions.ulsplus.repositories.textoDoErro
import upca.example.healthsolutions.ulsplus.repositories.CuidadoresRepository
import upca.example.healthsolutions.ulsplus.repositories.LoginRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import javax.inject.Inject

// mensagens de erro do formulário (as mesmas do Figma)
const val ERRO_CUIDADOR_NOME = "Escreva o nome do cuidador."
const val ERRO_CUIDADOR_TELEFONE = "Escreva um número de telemóvel válido."
// ROADMAP M8.1: o cuidador tem de saber de quem é o aviso
const val ERRO_NOME_UTENTE = "Escreva o seu nome, para o cuidador saber de quem é o aviso."

data class ErrosCuidador(
    val nome : String? = null,
    val telefone : String? = null,
    val nomeUtente : String? = null
) {
    val algum : Boolean
        get() = nome != null || telefone != null || nomeUtente != null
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

// ROADMAP M8.1: o aviso vai por WhatsApp, por isso só telemóveis (começam por 9), não telefones fixos
fun telemovelValido(telefone : String) : Boolean = limparTelefone(telefone).matches(Regex("9[0-9]{8}"))

// nomeUtente: só se pede ao juntar o primeiro cuidador, se o utente ainda não tem nome (null = não se pede)
fun validarCuidador(nome : String, telefone : String, nomeUtente : String? = null) : ErrosCuidador = ErrosCuidador(
    nome = if (nome.isBlank()) ERRO_CUIDADOR_NOME else null,
    telefone = if (!telemovelValido(telefone)) ERRO_CUIDADOR_TELEFONE else null,
    nomeUtente = if (nomeUtente != null && nomeUtente.isBlank()) ERRO_NOME_UTENTE else null,
)

// ROADMAP M8.1: ao indicar o primeiro cuidador, o utente sem nome tem de o escrever
fun pedirNomeDoUtente(cuidadores : List<Cuidador>, aEditar : Cuidador?, nomeGuardado : String?) : Boolean =
    cuidadores.isEmpty() && aEditar == null && nomeGuardado.isNullOrBlank()

// 912 345 678
fun formatarTelefone(telefone : String) : String {
    val d = limparTelefone(telefone)
    return if (d.length == 9) "${d.take(3)} ${d.substring(3, 6)} ${d.drop(6)}" else telefone.trim()
}

// ROADMAP M8.1: guardar um cuidador novo ou trocar o que se está a editar (mantém o id e a ordem)
fun juntarOuTrocar(lista : List<Cuidador>, cuidador : Cuidador) : List<Cuidador> =
    if (lista.any { it.id == cuidador.id }) lista.map { if (it.id == cuidador.id) cuidador else it }
    else lista + cuidador

// ROADMAP M8.1: o que o utente lê no cartão (por contactar: nada, ainda não há avisos)
fun textoEstado(estado : EstadoCuidador) : String? = when (estado) {
    EstadoCuidador.porContactar -> null
    EstadoCuidador.ativo -> "Recebe avisos"
    EstadoCuidador.parou -> "Pediu para não receber avisos"
}

fun textoPrivacidadeCuidadores(avisos : Boolean) : String =
    "Os contactos ficam guardados na sua conta e só você os vê. " +
        if (avisos) "Se não confirmar uma toma a tempo, o cuidador recebe o seu nome e a hora, sem o nome do medicamento."
        else "A ULS+ não envia mensagens aos seus cuidadores."

const val TEXTO_CUIDADORES = "Guarde aqui as pessoas que o ajudam com a saúde, para lhes ligar depressa."

// ROADMAP M1.4: texto do «Ouvir» (sem números de telefone)
fun textoOuvirCuidadores(cuidadores : List<Cuidador>, avisos : Boolean) : String {
    val lista = if (cuidadores.isEmpty()) "Ainda não adicionou nenhum cuidador."
        else "Os seus cuidadores: " + cuidadores.joinToString(", ") { it.nome } + "."
    return "$TEXTO_CUIDADORES $lista ${textoPrivacidadeCuidadores(avisos)}"
}

data class CuidadoresViewState(
    val cuidadores : List<Cuidador> = emptyList(),
    val aAdicionar : Boolean = false,
    val nome : String = "",
    val telefone : String = "",
    val erros : ErrosCuidador = ErrosCuidador(),
    val aApagar : Cuidador? = null,
    // cuidador que se está a editar (null = novo)
    val aEditar : Cuidador? = null,
    // ROADMAP M8.1: nome do utente, pedido no primeiro cuidador
    val pedirNomeUtente : Boolean = false,
    val nomeUtente : String = "",
    val isLoading : Boolean = false,
    val error : String? = null
)

// ROADMAP M8.1: lista «Os meus cuidadores» e o formulário «Adicionar cuidador»
@HiltViewModel
class CuidadoresViewModel @Inject constructor(
    private val cuidadoresRepository: CuidadoresRepository,
    private val loginRepository: LoginRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CuidadoresViewState())
    val uiState : StateFlow<CuidadoresViewState> = _uiState

    // nome e prazo do perfil (o prazo vai junto quando se guarda o nome)
    private var nomeGuardado : String? = null
    private var prazo : Long = 30

    fun fetchCuidadores(){
        cuidadoresRepository.fetchCuidadores().onEach { tratar(it) }.launchIn(viewModelScope)
        loginRepository.fetchUtente().onEach { resultWrapper ->
            if (resultWrapper is ResultWrapper.Success) {
                nomeGuardado = resultWrapper.data?.nome
                prazo = resultWrapper.data?.prazoConfirmacao ?: 30
            }
        }.launchIn(viewModelScope)
    }

    fun abrirFormulario(abrir : Boolean){
        _uiState.value = _uiState.value.copy(aAdicionar = abrir, nome = "", telefone = "",
            erros = ErrosCuidador(), aEditar = null, nomeUtente = "",
            pedirNomeUtente = abrir && pedirNomeDoUtente(_uiState.value.cuidadores, null, nomeGuardado))
    }

    fun updateNomeUtente(nome : String){
        _uiState.value = _uiState.value.copy(nomeUtente = nome, erros = _uiState.value.erros.copy(nomeUtente = null))
    }

    fun abrirEditar(cuidador : Cuidador){
        _uiState.value = _uiState.value.copy(aAdicionar = true, nome = cuidador.nome,
            telefone = cuidador.telefone, erros = ErrosCuidador(), aEditar = cuidador, pedirNomeUtente = false)
    }

    fun updateNome(nome : String){
        _uiState.value = _uiState.value.copy(nome = nome, erros = _uiState.value.erros.copy(nome = null))
    }

    fun updateTelefone(telefone : String){
        _uiState.value = _uiState.value.copy(telefone = telefone, erros = _uiState.value.erros.copy(telefone = null))
    }

    fun guardar(){
        val estado = _uiState.value
        val erros = validarCuidador(estado.nome, estado.telefone, estado.nomeUtente.takeIf { estado.pedirNomeUtente })
        if (erros.algum) {
            _uiState.value = estado.copy(erros = erros)
            return
        }
        if (estado.pedirNomeUtente) {
            nomeGuardado = estado.nomeUtente.trim()
            loginRepository.atualizarPerfil(estado.nomeUtente.trim(), prazo).launchIn(viewModelScope)
        }
        val novo = Cuidador(
            id = estado.aEditar?.id ?: System.currentTimeMillis().toString(),
            nome = estado.nome.trim(),
            telefone = formatarTelefone(estado.telefone),
            estado = estado.aEditar?.estado ?: EstadoCuidador.porContactar
        )
        _uiState.value = estado.copy(aAdicionar = false, aEditar = null, pedirNomeUtente = false)
        cuidadoresRepository.guardarCuidadores(juntarOuTrocar(estado.cuidadores, novo)).onEach { tratar(it) }.launchIn(viewModelScope)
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
                    error = textoDoErro(resultWrapper.message, "os cuidadores"))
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
