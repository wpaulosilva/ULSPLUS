package upca.example.healthsolutions.ulsplus.models

import com.google.firebase.Timestamp

data class Utente (
    var id : String? = null,
    var nome : String? = null,
    var prazoConfirmacao : Long = 30,
    var pontosAcumulados : Long = 0,
    var consentimentoEm : Timestamp? = null,
)
