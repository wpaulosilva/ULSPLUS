package upca.example.healthsolutions.ulsplus.ui.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.healthsolutions.ulsplus.isValidEmail
import upca.example.healthsolutions.ulsplus.models.Utente
import upca.example.healthsolutions.ulsplus.repositories.LoginRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import javax.inject.Inject

data class RegisterViewState(
    val email: String = "",
    val password: String = "",
    val passwordVisible : Boolean = false,
    val privacyAccepted : Boolean = false,
    val isLoading : Boolean = false,
    val error : String? = null
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val loginRepository: LoginRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterViewState())
    val uiState : StateFlow<RegisterViewState> = _uiState

    fun updateEmail(email : String){
        _uiState.value = _uiState.value.copy(
            email = email
        )
    }

    fun updatePassword(password : String){
        _uiState.value = _uiState.value.copy(
            password = password
        )
    }

    fun togglePasswordVisible(){
        _uiState.value = _uiState.value.copy(
            passwordVisible = !_uiState.value.passwordVisible
        )
    }

    fun updatePrivacyAccepted(accepted : Boolean){
        _uiState.value = _uiState.value.copy(
            privacyAccepted = accepted
        )
    }

    fun register(onSuccess : ()-> Unit){
        if (!_uiState.value.email.trim().isValidEmail()){
            _uiState.value = _uiState.value.copy(
                error = "Escreva um email válido"
            )
            return
        }
        if (_uiState.value.password.length < 6){
            _uiState.value = _uiState.value.copy(
                error = "A palavra-passe tem de ter pelo menos 6 caracteres"
            )
            return
        }
        if (!_uiState.value.privacyAccepted){
            _uiState.value = _uiState.value.copy(
                error = "Aceite a política de privacidade para continuar"
            )
            return
        }

        // o nome só é pedido ao indicar o primeiro cuidador
        val utente = Utente(
            consentimentoEm = Timestamp.now()
        )

        loginRepository.register(utente, _uiState.value.email.trim(), _uiState.value.password).onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = true,
                        error = null
                    )
                }
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null
                    )
                    onSuccess()
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message ?: "Não foi possível criar a conta."
                    )
                }
            }
        }.launchIn(viewModelScope)
    }
}
