package upca.example.healthsolutions.ulsplus.ui.licencas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.healthsolutions.ulsplus.models.Licenca
import upca.example.healthsolutions.ulsplus.repositories.LicencaRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import javax.inject.Inject

data class LicencaDetailViewState (
    val licenca : Licenca? = null,
    val error : String? = null,
    val isLoading : Boolean = false
)

@HiltViewModel
class LicencaDetailViewModel @Inject constructor(
    private val licencaRepository: LicencaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LicencaDetailViewState())
    val uiState : StateFlow<LicencaDetailViewState> = _uiState.asStateFlow()

    fun fetchLicenca(licencaId : String){
        licencaRepository.fetchLicenca(licencaId).onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(
                        licenca = result.data,
                        isLoading = false,
                        error = null
                    )
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = result.message)
                }
            }
        }.launchIn(viewModelScope)
    }
}
