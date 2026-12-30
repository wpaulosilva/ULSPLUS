package upca.example.healthsolutions.ulsplus.models

// ROADMAP M8.1: contacto de um cuidador, guardado na conta do utente (users/{uid}/cuidadores).
// concordou: já não se pergunta no ecrã (29/12/2026); fica a true, mantido para os contactos antigos.
data class Cuidador (
    var id : String = "",
    var nome : String = "",
    var telefone : String = "",
    var concordou : Boolean = false
)
