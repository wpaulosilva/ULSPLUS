package upca.example.healthsolutions.ulsplus

import android.util.Patterns
import androidx.core.text.HtmlCompat
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun String.isValidEmail() : Boolean {
    return Patterns.EMAIL_ADDRESS.matcher(this).matches()
}

// «Ação» -> «acao», para comparar e pesquisar textos
fun String.semAcentos() : String {
    return Normalizer.normalize(lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")
}

fun Date.toHour() : String {
    val format = SimpleDateFormat("HH:mm", Locale.getDefault())
    return format.format(this)
}

// ROADMAP M2.5: datas e textos das notícias
fun String.toServerDate() : Date? {
    //2026-12-28T09:11:19
    val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ROOT)
    return format.parse(this)
}

// ex.: 28 de dezembro de 2026
fun Date.toLongDate() : String {
    val format = SimpleDateFormat("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("pt-PT"))
    return format.format(this)
}

// tira as etiquetas do HTML; o \uFFFC é o sinal que o Android deixa no lugar das imagens
fun String.htmlToText() : String {
    return HtmlCompat.fromHtml(this, HtmlCompat.FROM_HTML_MODE_LEGACY)
        .toString()
        .replace("\uFFFC", "")
        .replace(Regex("\\s*\\n\\s*\\n\\s*"), "\n\n")
        .trim()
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
