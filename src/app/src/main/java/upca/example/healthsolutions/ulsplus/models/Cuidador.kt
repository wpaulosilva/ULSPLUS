package upca.example.healthsolutions.ulsplus.models

// ROADMAP M8.1: contacto de um cuidador, guardado só neste telemóvel.
// concordou = o utente disse que o cuidador sabe e aceita ser contactado.
data class Cuidador (
    var id : String = "",
    var nome : String = "",
    var telefone : String = "",
    var concordou : Boolean = false
)
