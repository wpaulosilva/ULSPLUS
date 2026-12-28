package upca.example.healthsolutions.ulsplus.ui.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.healthsolutions.ulsplus.repositories.LoginRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import javax.inject.Inject

data class PerfilViewState(
    val nome : String? = null,
    val email : String? = null,
    val isLoading : Boolean = false,
    val error : String? = null,
    val confirmarSair : Boolean = false,
    val saiu : Boolean = false
)

// ROADMAP M1.3: perfil do utilizador autenticado e sair da conta
@HiltViewModel
class PerfilViewModel @Inject constructor(
    private val loginRepository: LoginRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PerfilViewState())
    val uiState : StateFlow<PerfilViewState> = _uiState

    fun fetchPerfil(){
        _uiState.value = _uiState.value.copy(email = loginRepository.emailAtual())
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
                        nome = resultWrapper.data?.nome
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

    fun sair(){
        loginRepository.logout()
        _uiState.value = _uiState.value.copy(confirmarSair = false, saiu = true)
    }
}
