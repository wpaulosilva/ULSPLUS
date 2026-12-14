package upca.example.healthsolutions.ulsplus.models

import com.google.firebase.Timestamp

data class Medicacao (
    var id : String? = null,
    var codigoMedicamento : String? = null,
    var dose : String? = null,
    var horarios : List<String> = emptyList(),
    var diasSemana : String? = null,
    var seNecessario : Boolean = false,
    var dataInicio : Timestamp? = null,
    var dataFim : Timestamp? = null,
    var suspensa : Boolean = false,
)
