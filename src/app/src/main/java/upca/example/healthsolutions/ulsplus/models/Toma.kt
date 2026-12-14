package upca.example.healthsolutions.ulsplus.models

import com.google.firebase.Timestamp

data class Toma (
    var id : String? = null,
    var medicamento : String? = null,
    var indicacao : String? = null,
    var dataHora : Timestamp? = null,
    var estado : String? = null,
    var confirmadaEm : Timestamp? = null,
    var adiamentos : Long = 0,
)
