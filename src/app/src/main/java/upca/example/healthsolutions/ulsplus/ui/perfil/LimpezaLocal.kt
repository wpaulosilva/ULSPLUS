package upca.example.healthsolutions.ulsplus.ui.perfil

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import upca.example.healthsolutions.ulsplus.ui.medicacao.AvisosCuidador
import upca.example.healthsolutions.ulsplus.ui.medicacao.PREFS_PONTUALIDADE
import java.io.File
import javax.inject.Inject

// pastas da cache com dados de saúde (as mesmas de res/xml/foto_caixa.xml)
val PASTAS_PRIVADAS = listOf("foto_caixa", "partilha")

// ROADMAP M10.2: ao sair ou apagar a conta, não fica no telemóvel nada da pessoa
// que outro utente possa ver: a foto da caixa, o PDF da lista e as notificações à vista.
fun limparDadosLocais(context: Context) {
    PASTAS_PRIVADAS.forEach { File(context.cacheDir, it).deleteRecursively() }
    NotificationManagerCompat.from(context).cancelAll()
    // ROADMAP M8.2: avisos desta conta que ainda esperavam pela rede
    AvisosCuidador.cancelarTodos(context)
    // as horas dos lembretes dizem quando a pessoa toma a medicação
    context.getSharedPreferences(PREFS_PONTUALIDADE, Context.MODE_PRIVATE).edit().clear().apply()
}

class LimpezaLocal @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun limpar() = limparDadosLocais(context)
}
