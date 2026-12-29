package upca.example.healthsolutions.ulsplus

import android.util.Patterns
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun String.isValidEmail() : Boolean {
    return Patterns.EMAIL_ADDRESS.matcher(this).matches()
}

fun Date.toHour() : String {
    val format = SimpleDateFormat("HH:mm", Locale.getDefault())
    return format.format(this)
}

// «Boa tarde, Maria!» quando o utente tem nome (só o primeiro nome)
fun saudacaoComNome(saudacao : String, nome : String?) : String {
    val primeiro = nome?.trim()?.split(Regex("\\s+"))?.firstOrNull()?.takeIf { it.isNotBlank() } ?: return saudacao
    return "${saudacao.removeSuffix("!")}, $primeiro!"
}

fun currentGreeting() : String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 6..12 -> "Bom dia!"
        in 13..19 -> "Boa tarde!"
        else -> "Boa noite!"
    }
}
