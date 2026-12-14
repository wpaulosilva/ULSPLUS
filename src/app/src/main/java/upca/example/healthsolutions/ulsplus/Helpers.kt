package upca.example.healthsolutions.ulsplus

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// o login do firebase precisa de email, por isso usamos o telemovel
const val AUTH_EMAIL_DOMAIN = "utente.ulsplus.app"

fun String.onlyDigits() : String = filter { it.isDigit() }

fun String.phoneToEmail() : String = "${onlyDigits()}@$AUTH_EMAIL_DOMAIN"

fun String.isValidPhone() : Boolean {
    val digits = onlyDigits()
    return digits.length == 9 && digits.startsWith("9")
}

fun String.toDate() : Date? {
    val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    format.isLenient = false
    return try {
        if (length != 10) null else format.parse(this)
    } catch (e: Exception) {
        null
    }
}

fun Date.toHour() : String {
    val format = SimpleDateFormat("HH:mm", Locale.getDefault())
    return format.format(this)
}

fun currentGreeting() : String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 6..12 -> "Bom dia!"
        in 13..19 -> "Boa tarde!"
        else -> "Boa noite!"
    }
}
