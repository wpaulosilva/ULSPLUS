package upca.example.healthsolutions.ulsplus

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val TAG = "ULSPLUS"

// O Firebase Auth (email e palavra-passe) precisa de um email. Como o utente
// entra com o número de telemóvel (relatório, Figura 14), o número é
// convertido num email interno que o utente nunca vê.
const val AUTH_EMAIL_DOMAIN = "utente.ulsplus.app"

// Deixa só os dígitos: "912 345 678" -> "912345678"
fun String.onlyDigits(): String = filter { it.isDigit() }

// Número de telemóvel português: 9 dígitos a começar por 9
fun String.isValidPhone(): Boolean {
    val digits = onlyDigits()
    return digits.length == 9 && digits.startsWith("9")
}

fun String.phoneToAuthEmail(): String = "${onlyDigits()}@$AUTH_EMAIL_DOMAIN"

// "dd/MM/yyyy" -> Date, ou null se a data não existir (ex.: 31/02/2000)
fun String.toDateOrNull(): Date? {
    val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    format.isLenient = false
    return try {
        if (trim().length != 10) null else format.parse(trim())
    } catch (e: Exception) {
        null
    }
}

fun Date.toShortDate(): String =
    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(this)
