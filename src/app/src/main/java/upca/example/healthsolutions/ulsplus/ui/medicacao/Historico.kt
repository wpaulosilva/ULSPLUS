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

// ROADMAP M5.3: a próxima toma por confirmar que ainda está dentro do prazo (as antigas não contam)
fun proximaPorConfirmar(tomas : List<Toma>, agora : Date, prazoMinutos : Long) : Toma? =
    tomas.filter { it.estado in porTomar && it.dataHora != null && !expirou(it, agora, prazoMinutos) }
        .minByOrNull { it.dataHora!!.toDate().time }

// ROADMAP M5.3: medicamentos «Só se precisar» — a última vez que o utente registou que tomou
fun ultimasTomadas(tomas : List<Toma>) : Map<String, Date> =
    tomas.filter { it.estado == EstadoToma.tomada && it.idMedicacao != null }
        .groupBy { it.idMedicacao!! }
        .mapValues { (_, lista) -> lista.mapNotNull { (it.confirmadaEm ?: it.dataHora)?.toDate() }.maxOrNull() }
        .filterValues { it != null }
        .mapValues { it.value!! }

fun textoUltimaVez(quando : Date, agora : Date) : String {
    val c = Calendar.getInstance().apply { time = quando }
    val hoje = Calendar.getInstance().apply { time = agora }
    val ontem = (hoje.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
    fun mesmoDia(a : Calendar, b : Calendar) =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    val h = hora(c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE))
    return when {
        mesmoDia(c, hoje) -> "Última vez: hoje às $h"
        mesmoDia(c, ontem) -> "Última vez: ontem às $h"
        else -> "Última vez: %02d/%02d às %s".format(c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) + 1, h)
    }
}

// ROADMAP M6.2 (proposta, a equipa confirma): «Tomei» só a partir de 1 hora antes da toma,
// para não se confirmar sem querer uma toma de amanhã
const val MINUTOS_ANTES_TOMEI = 60L

fun podeConfirmarJa(t : Toma, agora : Date) : Boolean {
    val quando = t.dataHora?.toDate() ?: return false
    return quando.time - MINUTOS_ANTES_TOMEI * 60_000L <= agora.time
}

// RF07: até dois adiamentos de 10 minutos. O prazo conta desde a primeira notificação.
const val MAX_ADIAMENTOS = 2

fun podeAdiar(adiamentos : Int) : Boolean = adiamentos < MAX_ADIAMENTOS

fun textoLembrete(nome : String, dose : String, adiamentos : Int) : String {
    val base = listOf(nome, dose).filter { it.isNotBlank() }.joinToString(" · ")
    return when {
        adiamentos <= 0 -> base
        podeAdiar(adiamentos) -> "$base · adiado ${if (adiamentos == 1) "1 vez" else "$adiamentos vezes"}"
        else -> "$base · último aviso: carregue em «Tomei» quando tomar"
    }
}

// ROADMAP M6.2: a primeira toma cuja hora já passou mas que ainda se pode confirmar
fun proximaAExpirar(tomas : List<Toma>, agora : Date, prazoMinutos : Long) : Toma? =
    tomas.filter { it.estado in porTomar && it.dataHora?.toDate()?.after(agora) == false && !expirou(it, agora, prazoMinutos) }
        .minByOrNull { it.dataHora!!.toDate().time }

// ROADMAP M8.2: o aviso só interessa no próprio dia; se o telemóvel ficou sem rede mais tempo, já não sai
const val HORAS_MAX_AVISO = 24L

fun deveAvisarCuidador(t : Toma, agora : Date) : Boolean {
    val quando = t.dataHora?.toDate() ?: return false
    return t.estado == EstadoToma.naoConfirmada && !quando.after(agora) &&
        agora.time - quando.time < HORAS_MAX_AVISO * 3_600_000L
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

// ROADMAP M5.3: texto do histórico para o utente partilhar (ex.: mostrar ao médico).
// Só as tomas cuja hora já passou; é o utente que escolhe a aplicação e a pessoa.
fun textoPartilhaHistorico(tomas : List<Toma>, nomeDe : (Toma) -> String, agora : Date, prazoMinutos : Long) : String {
    val passadas = tomas.filter { val q = it.dataHora?.toDate(); q != null && !q.after(agora) }
    val (feitas, total) = resumoSemana(passadas, agora)
    val dias = agruparPorDia(passadas, agora).joinToString("\n\n") { (dia, doDia) ->
        dia + "\n" + doDia.joinToString("\n") { t ->
            val c = Calendar.getInstance().apply { time = t.dataHora!!.toDate() }
            val estado = when (estadoVisivel(t, agora, prazoMinutos)) {
                EstadoVisivel.TOMADA -> "tomada"
                EstadoVisivel.NAO_CONFIRMADA -> "não confirmada"
                else -> "por confirmar"
            }
            "• ${hora(c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE))} ${nomeDe(t)} — $estado"
        }
    }
    return "Histórico das tomas (últimos $DIAS_HISTORICO dias)\n$feitas de $total tomas confirmadas\n\n$dias\n\n" +
        "Registado pelo utente na aplicação ULS+."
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
