package upca.example.healthsolutions.ulsplus.models

import com.google.firebase.Timestamp

data class Toma (
    var id : String? = null,
    var idMedicacao : String? = null,
    var dataHora : Timestamp? = null,
    var estado : EstadoToma = EstadoToma.agendada,
    var confirmadaEm : Timestamp? = null,
    var adiamentos : Long = 0,
)
