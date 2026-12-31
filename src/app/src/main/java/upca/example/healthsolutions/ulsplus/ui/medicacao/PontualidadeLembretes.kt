package upca.example.healthsolutions.ulsplus.ui.medicacao

import android.content.Context

// ROADMAP M6.3: medir se os lembretes tocam a horas, em cada telemóvel.
// Guarda só a hora prevista e o atraso (sem nome de medicamento), no próprio telemóvel.

const val PREFS_PONTUALIDADE = "pontualidade_lembretes"
private const val CHAVE_ATRASOS = "atrasos"
// o ROADMAP pede pelo menos 99% dos alertas até um minuto depois da hora
const val LIMITE_A_TEMPO_MS = 60_000L
private const val MAXIMO_REGISTOS = 2000

data class ResumoPontualidade(
    val total : Int = 0,
    val aTempo : Int = 0,
    val maiorAtrasoMs : Long = 0
) {
    // percentagem com uma casa decimal, arredondada para baixo (99,95% não conta como 100%)
    val percentagem : Double
        get() = if (total == 0) 0.0 else Math.floor(aTempo * 1000.0 / total) / 10.0
    val cumpre : Boolean
        get() = total > 0 && aTempo * 100 >= total * 99
}

// atraso de um lembrete; um alarme que toca antes da hora conta como 0
fun atrasoDoLembrete(previsto : Long, tocou : Long) : Long = (tocou - previsto).coerceAtLeast(0)

fun resumirPontualidade(atrasos : List<Long>, limite : Long = LIMITE_A_TEMPO_MS) : ResumoPontualidade =
    ResumoPontualidade(
        total = atrasos.size,
        aTempo = atrasos.count { it <= limite },
        maiorAtrasoMs = atrasos.maxOrNull() ?: 0
    )

fun textoPontualidade(r : ResumoPontualidade) : String =
    if (r.total == 0) "Ainda não tocou nenhum lembrete neste telemóvel."
    else {
        val pct = if (r.percentagem % 1.0 == 0.0) "%.0f".format(r.percentagem) else "%.1f".format(r.percentagem).replace('.', ',')
        val vezes = if (r.total == 1) "1 lembrete" else "${r.total} lembretes"
        "$vezes · $pct% tocaram até 1 minuto depois da hora."
    }

// registos "previsto:atraso", do mais antigo para o mais recente
fun registarPontualidade(context : Context, previsto : Long, tocou : Long) {
    if (previsto <= 0) return
    val prefs = context.getSharedPreferences(PREFS_PONTUALIDADE, Context.MODE_PRIVATE)
    val antes = prefs.getString(CHAVE_ATRASOS, "")!!.split(",").filter { it.isNotBlank() }
    val novos = (antes + "$previsto:${atrasoDoLembrete(previsto, tocou)}").takeLast(MAXIMO_REGISTOS)
    prefs.edit().putString(CHAVE_ATRASOS, novos.joinToString(",")).apply()
}

fun lerPontualidade(context : Context) : ResumoPontualidade =
    resumirPontualidade(
        context.getSharedPreferences(PREFS_PONTUALIDADE, Context.MODE_PRIVATE)
            .getString(CHAVE_ATRASOS, "")!!.split(",")
            .mapNotNull { it.substringAfter(":", "").toLongOrNull() }
    )
