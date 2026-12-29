package upca.example.healthsolutions.ulsplus.ui.components

import android.content.Context
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

// «Ouvir»: lê o texto em voz alta, em português de Portugal
class MySpeaker(private val context: Context) {

    private var pronto = false
    private val tts = TextToSpeech(context) { status ->
        pronto = status == TextToSpeech.SUCCESS
    }

    fun speak(text: String) {
        // sem motor de voz no telemóvel, avisa em vez de não fazer nada
        if (!pronto) {
            Toast.makeText(context, "A leitura em voz alta não está disponível neste telemóvel.", Toast.LENGTH_LONG).show()
            return
        }
        // sem voz portuguesa instalada, avisa em vez de ler noutra língua (ROADMAP M3.2)
        val lingua = tts.setLanguage(Locale.forLanguageTag("pt-PT"))
        if (lingua == TextToSpeech.LANG_MISSING_DATA || lingua == TextToSpeech.LANG_NOT_SUPPORTED) {
            Toast.makeText(context, "Falta instalar a voz em português nas definições do telemóvel.", Toast.LENGTH_LONG).show()
            return
        }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ulsplus")
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}

@Composable
fun rememberSpeaker() : MySpeaker {
    val context = LocalContext.current
    val speaker = remember { MySpeaker(context) }
    DisposableEffect(Unit) {
        onDispose { speaker.shutdown() }
    }
    return speaker
}
