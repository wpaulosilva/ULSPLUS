package upca.example.healthsolutions.ulsplus.ui.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.healthsolutions.ulsplus.isValidPhone
import upca.example.healthsolutions.ulsplus.onlyDigits
import upca.example.healthsolutions.ulsplus.repositories.LoginRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import upca.example.healthsolutions.ulsplus.toDateOrNull
import java.util.Date
import javax.inject.Inject

data class RegisterViewState(
    val nome: String = "",
    val dataNascimento: String = "",
    val phone: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val loginRepository: LoginRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterViewState())
    val uiState: StateFlow<RegisterViewState> = _uiState

    fun updateNome(nome: String) {
        _uiState.value = _uiState.value.copy(nome = nome, error = null)
    }

    // Põe as barras sozinho enquanto o utente escreve: 01011950 -> 01/01/1950
    fun updateDataNascimento(text: String) {
        val digits = text.onlyDigits().take(8)
        val formatted = buildString {
            digits.forEachIndexed { index, c ->
                if (index == 2 || index == 4) append('/')
                append(c)
            }
        }
        _uiState.value = _uiState.value.copy(dataNascimento = formatted, error = null)
    }

    fun updatePhone(phone: String) {
        _uiState.value = _uiState.value.copy(phone = phone, error = null)
    }

    fun updatePassword(password: String) {
        _uiState.value = _uiState.value.copy(password = password, error = null)
    }

    fun register(onSuccess: () -> Unit) {
        val state = _uiState.value
        val dataNascimento = state.dataNascimento.toDateOrNull()

        val error = when {
            state.nome.trim().length < 3 -> "Escreva o seu nome completo."
            dataNascimento == null -> "Escreva a data de nascimento assim: dd/mm/aaaa."
            dataNascimento.after(Date()) -> "A data de nascimento não pode ser no futuro."
            !state.phone.isValidPhone() -> "Escreva o seu número de telemóvel (9 números)."
            state.password.length < 6 -> "A palavra-passe tem de ter pelo menos 6 caracteres."
            else -> null
        }
        if (error != null) {
            _uiState.value = state.copy(error = error)
            return
        }

        loginRepository.register(
            nome = state.nome.trim(),
            dataNascimento = dataNascimento!!,
            phone = state.phone.onlyDigits(),
            password = state.password
        ).onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = null)
                    onSuccess()
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }
}
