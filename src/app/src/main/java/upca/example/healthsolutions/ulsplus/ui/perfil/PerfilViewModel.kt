package upca.example.healthsolutions.ulsplus.ui.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import upca.example.healthsolutions.ulsplus.repositories.MedicacaoRepository
import upca.example.healthsolutions.ulsplus.repositories.CopiaLocalRepository
import upca.example.healthsolutions.ulsplus.repositories.LoginRepository
import upca.example.healthsolutions.ulsplus.ui.medicacao.Lembretes
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import javax.inject.Inject

// ROADMAP M6.2 (proposta, a confirmar pela equipa): tempos que o utente pode escolher
val PRAZOS_CONFIRMACAO = listOf(30L to "30 minutos", 60L to "1 hora", 120L to "2 horas")

fun textoPrazo(minutos : Long) : String =
    PRAZOS_CONFIRMACAO.firstOrNull { it.first == minutos }?.second ?: "$minutos minutos"

const val TEXTO_APAGAR_CONTA = "Apaga a conta e tudo o que guardou: medicamentos, tomas, perguntas, " +
    "cuidadores e listas. Não é possível desfazer."
const val TEXTO_SAIR = "Para voltar a entrar vai precisar do seu email e da palavra-passe."

// ROADMAP M1.4: texto do «Ouvir»
fun textoOuvirPerfil(prazo : Long, pontualidade : String) : String =
    "Tem até ${textoPrazo(prazo)} para confirmar cada toma. " +
        "Depois deste tempo, uma toma sem «Tomei» fica «não confirmada» no histórico. " +
        "Os lembretes estão a tocar a horas? ${pontualidade.replace(" · ", ", ")} " +
        "Sair da conta. $TEXTO_SAIR " +
        "Apagar a minha conta. $TEXTO_APAGAR_CONTA"

fun validarNome(nome : String) : String? = when {
    nome.isBlank() -> "Escreva o seu nome."
    nome.trim().length > 60 -> "O nome é demasiado comprido."
    else -> null
}

data class PerfilViewState(
    val nome : String? = null,
    val prazoConfirmacao : Long = 30,
    // ROADMAP M1.3: «Editar os meus dados»
    val editar : Boolean = false,
    val nomeEditar : String = "",
    val prazoEditar : Long = 30,
    val erroEditar : String? = null,
    val isLoading : Boolean = false,
    val error : String? = null,
    val confirmarSair : Boolean = false,
    val saiu : Boolean = false,
    // UC27 / ROADMAP M10.2: apagar a conta
    val confirmarApagar : Boolean = false,
    val palavraPasse : String = "",
    val aApagar : Boolean = false,
    val erroApagar : String? = null
)

// ROADMAP M1.3: perfil do utilizador autenticado e sair da conta
@HiltViewModel
class PerfilViewModel @Inject constructor(
    private val loginRepository: LoginRepository,
    private val lembretes: Lembretes,
    private val medicacaoRepository: MedicacaoRepository,
    private val limpezaLocal: LimpezaLocal,
    private val copiaLocalRepository: CopiaLocalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PerfilViewState())
    val uiState : StateFlow<PerfilViewState> = _uiState

    fun fetchPerfil(){
        loginRepository.fetchUtente().onEach { resultWrapper ->
            when(resultWrapper){
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Não foi possível carregar o seu perfil. Confirme a internet."
                    )
                }
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = true,
                        error = null
                    )
                }
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        nome = resultWrapper.data?.nome,
                        prazoConfirmacao = resultWrapper.data?.prazoConfirmacao ?: 30
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    fun pedirSair(){
        _uiState.value = _uiState.value.copy(confirmarSair = true)
    }

    fun cancelarSair(){
        _uiState.value = _uiState.value.copy(confirmarSair = false)
    }

    fun abrirEditar(abrir : Boolean){
        val e = _uiState.value
        _uiState.value = e.copy(editar = abrir, nomeEditar = e.nome.orEmpty(),
            prazoEditar = e.prazoConfirmacao, erroEditar = null)
    }

    fun updateNomeEditar(nome : String){
        _uiState.value = _uiState.value.copy(nomeEditar = nome, erroEditar = null)
    }

    fun escolherPrazo(minutos : Long){
        _uiState.value = _uiState.value.copy(prazoEditar = minutos)
    }

    fun guardarPerfil(){
        val e = _uiState.value
        val erro = validarNome(e.nomeEditar)
        if (erro != null) {
            _uiState.value = e.copy(erroEditar = erro)
            return
        }
        val nome = e.nomeEditar.trim()
        loginRepository.atualizarPerfil(nome, e.prazoEditar).onEach { resultWrapper ->
            when(resultWrapper){
                is ResultWrapper.Loading -> {}
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(erroEditar = "Não foi possível guardar. Tente outra vez.")
                }
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(editar = false, nome = nome,
                        prazoConfirmacao = e.prazoEditar, erroEditar = null)
                }
            }
        }.launchIn(viewModelScope)
    }

    fun pedirApagar(abrir : Boolean){
        if (_uiState.value.aApagar) return
        _uiState.value = _uiState.value.copy(confirmarApagar = abrir, palavraPasse = "", erroApagar = null)
    }

    fun updatePalavraPasse(texto : String){
        _uiState.value = _uiState.value.copy(palavraPasse = texto, erroApagar = null)
    }

    fun apagarConta(){
        val estado = _uiState.value
        if (estado.aApagar) return
        if (estado.palavraPasse.isBlank()) {
            _uiState.value = estado.copy(erroApagar = "Escreva a sua palavra-passe.")
            return
        }
        val uid = loginRepository.uidAtual()
        loginRepository.apagarConta(estado.palavraPasse).onEach { resultWrapper ->
            when(resultWrapper){
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(aApagar = true, erroApagar = null)
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(aApagar = false, erroApagar = resultWrapper.message)
                }
                is ResultWrapper.Success -> {
                    resultWrapper.data?.forEach { lembretes.cancelar(it) }
                    limpezaLocal.limpar()
                    if (uid != null) apagarCopiaDaConta(uid)
                }
            }
        }.launchIn(viewModelScope)
    }

    // ROADMAP M10.2: a conta já não existe; falta a cópia dos dados neste telemóvel
    private fun apagarCopiaDaConta(uid : String){
        copiaLocalRepository.apagarDaConta(uid).onEach { resultWrapper ->
            when(resultWrapper){
                is ResultWrapper.Loading -> {}
                is ResultWrapper.Error, is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(aApagar = false, confirmarApagar = false,
                        palavraPasse = "", saiu = true)
                }
            }
        }.launchIn(viewModelScope)
    }

    // ROADMAP M5.4: ao sair, os alarmes desta conta deixam de tocar neste telemóvel
    // (voltam a ser marcados quando a pessoa entrar outra vez, no Início)
    fun sair(){
        val uid = loginRepository.uidAtual()
        viewModelScope.launch {
            if (uid != null) {
                val lista = withTimeoutOrNull(3_000) {
                    medicacaoRepository.fetchMedicacoes(uid).first { it !is ResultWrapper.Loading }
                }
                lista?.data?.forEach { m -> m.id?.let { lembretes.cancelar(it) } }
            }
            limpezaLocal.limpar()
            if (uid != null) apagarCopiaESair(uid) else terminarSessao()
        }
    }

    // ROADMAP M10.2: a cópia local dos dados também sai do telemóvel; se falhar, a pessoa sai na mesma
    private fun apagarCopiaESair(uid : String){
        copiaLocalRepository.apagarAoSair(uid).onEach { resultWrapper ->
            when(resultWrapper){
                is ResultWrapper.Loading -> {}
                is ResultWrapper.Error, is ResultWrapper.Success -> terminarSessao()
            }
        }.launchIn(viewModelScope)
    }

    private fun terminarSessao(){
        loginRepository.logout()
        _uiState.value = _uiState.value.copy(confirmarSair = false, saiu = true)
    }
}
