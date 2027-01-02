package upca.example.healthsolutions.ulsplus.models

import com.google.firebase.Timestamp

data class Toma (
    var id : String? = null,
    var idMedicacao : String? = null,
    var dataHora : Timestamp? = null,
    var estado : EstadoToma = EstadoToma.agendada,
    var confirmadaEm : Timestamp? = null,
    var adiamentos : Long = 0,
    // ROADMAP M8.2: cuidadores já avisados desta toma (id -> hora); quem escreve é o servidor
    var avisados : Map<String, Timestamp> = emptyMap(),
)
