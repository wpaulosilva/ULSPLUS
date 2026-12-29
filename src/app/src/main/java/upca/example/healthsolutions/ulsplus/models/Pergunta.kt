package upca.example.healthsolutions.ulsplus.models

// ROADMAP M3.3: pergunta que o utente guarda para mostrar na consulta (não é enviada a ninguém)
data class Pergunta (
    var id : String = "",
    var texto : String = "",
    var data : String = "",
    // ROADMAP M3.3: o utente já fez esta pergunta na consulta (fica guardada, mais abaixo)
    var jaPerguntei : Boolean = false
)
