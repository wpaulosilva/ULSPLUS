package upca.example.healthsolutions.ulsplus.ui.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.healthsolutions.ulsplus.isValidPhone
import upca.example.healthsolutions.ulsplus.models.Utente
import upca.example.healthsolutions.ulsplus.onlyDigits
import upca.example.healthsolutions.ulsplus.repositories.LoginRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import upca.example.healthsolutions.ulsplus.toDate
import javax.inject.Inject

data class RegisterViewState(
    val name: String = "",
    val birthDate: String = "",
    val phoneNumber: String = "",
    val password: String = "",
    val passwordVisible : Boolean = false,
    val isLoading : Boolean = false,
    val error : String? = null
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val loginRepository: LoginRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterViewState())
    val uiState : StateFlow<RegisterViewState> = _uiState

    fun updateName(name : String){
        _uiState.value = _uiState.value.copy(
            name = name
        )
    }

    // mete as barras na data
    fun updateBirthDate(birthDate : String){
        val digits = birthDate.onlyDigits().take(8)
        var formatted = ""
        digits.forEachIndexed { index, c ->
            if (index == 2 || index == 4) formatted += "/"
            formatted += c
        }
        _uiState.value = _uiState.value.copy(
            birthDate = formatted
        )
    }

    fun updatePhoneNumber(phoneNumber : String){
        _uiState.value = _uiState.value.copy(
            phoneNumber = phoneNumber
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

    fun register(onSuccess : ()-> Unit){
        val birthDate = _uiState.value.birthDate.toDate()
        if (_uiState.value.name.isBlank()){
            _uiState.value = _uiState.value.copy(
                error = "Escreva o seu nome"
            )
            return
        }
        if (birthDate == null){
            _uiState.value = _uiState.value.copy(
                error = "Escreva a data de nascimento (dd/mm/aaaa)"
            )
            return
        }
        if (!_uiState.value.phoneNumber.isValidPhone()){
            _uiState.value = _uiState.value.copy(
                error = "Escreva um número de telemóvel válido"
            )
            return
        }
        if (_uiState.value.password.length < 6){
            _uiState.value = _uiState.value.copy(
                error = "A palavra-passe tem de ter pelo menos 6 caracteres"
            )
            return
        }

        val utente = Utente(
            nome = _uiState.value.name.trim(),
            dataNascimento = birthDate,
            telemovel = _uiState.value.phoneNumber.onlyDigits()
        )

        loginRepository.register(utente, _uiState.value.password).onEach { result ->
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
