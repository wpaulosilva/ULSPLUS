package upca.example.healthsolutions.ulsplus.ui.medicacao

import upca.example.healthsolutions.ulsplus.models.EstadoToma
import upca.example.healthsolutions.ulsplus.models.Toma
import java.util.Calendar
import java.util.Date

// ROADMAP M5.3: regras do histórico de tomas (sem Android, para testar)

enum class EstadoVisivel { TOMADA, A_CONFIRMAR, POR_TOMAR, NAO_CONFIRMADA }

const val DIAS_HISTORICO = 7

private val porTomar = setOf(EstadoToma.agendada, EstadoToma.notificada, EstadoToma.adiada)

// passou a hora e o prazo (minutos do perfil, por defeito 30) sem «Tomei»
fun expirou(t : Toma, agora : Date, prazoMinutos : Long) : Boolean {
    val quando = t.dataHora?.toDate() ?: return false
    return t.estado in porTomar && quando.time + prazoMinutos * 60_000L < agora.time
}

fun tomasExpiradas(tomas : List<Toma>, agora : Date, prazoMinutos : Long) : List<Toma> =
    tomas.filter { expirou(it, agora, prazoMinutos) }

fun estadoVisivel(t : Toma, agora : Date, prazoMinutos : Long) : EstadoVisivel {
    val quando = t.dataHora?.toDate()
    return when {
        t.estado == EstadoToma.tomada -> EstadoVisivel.TOMADA
        t.estado == EstadoToma.naoConfirmada || expirou(t, agora, prazoMinutos) -> EstadoVisivel.NAO_CONFIRMADA
        quando != null && !quando.after(agora) -> EstadoVisivel.A_CONFIRMAR
        else -> EstadoVisivel.POR_TOMAR
    }
}

// só interessam as tomas até ao fim de hoje (as dos próximos dias ainda não são histórico)
fun fimDoDia(agora : Date) : Date = Calendar.getInstance().apply {
    time = agora
    set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59); set(Calendar.SECOND, 59); set(Calendar.MILLISECOND, 999)
}.time

fun inicioDoHistorico(agora : Date) : Date = Calendar.getInstance().apply {
    time = agora
    add(Calendar.DAY_OF_YEAR, -(DIAS_HISTORICO - 1))
    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.time

fun textoDia(dia : Date, agora : Date) : String {
    val c = Calendar.getInstance().apply { time = dia }
    val hoje = Calendar.getInstance().apply { time = agora }
    val ontem = Calendar.getInstance().apply { time = agora; add(Calendar.DAY_OF_YEAR, -1) }
    fun igual(a : Calendar, b : Calendar) =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    return when {
        igual(c, hoje) -> "Hoje"
        igual(c, ontem) -> "Ontem"
        else -> "%s, %02d/%02d".format(NOMES_DIAS[diaDaSemana(c)], c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) + 1)
    }
}

// dias do mais recente para o mais antigo; dentro do dia, por hora
fun agruparPorDia(tomas : List<Toma>, agora : Date) : List<Pair<String, List<Toma>>> =
    tomas.filter { it.dataHora != null && !it.dataHora!!.toDate().after(fimDoDia(agora)) }
        .sortedBy { it.dataHora!!.toDate().time }
        .groupBy { textoDia(it.dataHora!!.toDate(), agora) }
        .toList()
        .reversed()

// «Esta semana: X de Y tomas confirmadas» (só conta as que já passaram a hora)
fun resumoSemana(tomas : List<Toma>, agora : Date) : Pair<Int, Int> {
    val passadas = tomas.filter { val q = it.dataHora?.toDate(); q != null && !q.after(agora) }
    return passadas.count { it.estado == EstadoToma.tomada } to passadas.size
}

// ROADMAP M8.2 (partilha iniciada pelo utente): tomas de hoje que ficaram por confirmar
fun naoConfirmadasHoje(tomas : List<Toma>, agora : Date, prazoMinutos : Long) : Int {
    val inicio = Calendar.getInstance().apply {
        time = agora; set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.time
    return tomas.count {
        val q = it.dataHora?.toDate()
        q != null && !q.before(inicio) && !q.after(agora) &&
            estadoVisivel(it, agora, prazoMinutos) == EstadoVisivel.NAO_CONFIRMADA
    }
}

// mensagem que o utente envia pela sua aplicação de SMS; não diz o nome do medicamento
fun textoAvisoCuidador(nomeCuidador : String) : String {
    val nome = nomeCuidador.trim().split(" ").firstOrNull().orEmpty()
    return "Olá${if (nome.isBlank()) "" else " $nome"}. Hoje ficou uma toma da minha medicação por confirmar. Podes ligar-me quando puderes?"
}
