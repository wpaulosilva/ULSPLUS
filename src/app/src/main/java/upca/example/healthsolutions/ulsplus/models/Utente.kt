package upca.example.healthsolutions.ulsplus.models

import java.util.Date

// Documento da coleção "users" no Firestore (classe Utente do diagrama de classes).
// A palavra-passe não é guardada aqui: fica só no Firebase Auth.
data class Utente(
    var id: String? = null,
    var nome: String? = null,
    var dataNascimento: Date? = null,
    var telemovel: String? = null,
    var pontos: Long = 0,
    var role: String = Role.UTENTE
) {
    companion object Role {
        const val UTENTE = "utente"
        const val ADMIN = "admin"
    }
}
