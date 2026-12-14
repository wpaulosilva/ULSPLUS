package upca.example.healthsolutions.ulsplus.models

import java.util.Date

data class Utente (
    var id : String? = null,
    var nome : String? = null,
    var dataNascimento : Date? = null,
    var telemovel : String? = null,
    var pontos : Long = 0,
    var role : String = "utente",
)
