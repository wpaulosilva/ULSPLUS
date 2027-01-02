package upca.example.healthsolutions.ulsplus.models

// ROADMAP M8.1: contacto de um cuidador, guardado na conta do utente (users/{uid}/cuidadores).
// Os contactos antigos não têm estado: contam como «por contactar».
data class Cuidador (
    var id : String = "",
    var nome : String = "",
    var telefone : String = "",
    var estado : EstadoCuidador = EstadoCuidador.porContactar
)
