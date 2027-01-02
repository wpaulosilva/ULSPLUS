package upca.example.healthsolutions.ulsplus.ui.medicacao

import upca.example.healthsolutions.ulsplus.models.Medicacao
import java.util.Calendar
import java.util.Date

// Regras simples do horário (ROADMAP M5.1, M5.3 e M6.1). Sem Android, para se poderem testar.
// Medicacao.diasSemana: 7 caracteres de segunda a domingo, "1" = toma nesse dia (ex.: "1111100").

const val ERRO_SEM_NOME = "Escreva o nome do medicamento."
const val ERRO_SEM_HORAS = "Escolha pelo menos uma hora."
const val ERRO_SEM_DIAS = "Escolha pelo menos um dia da semana."
const val ERRO_FIM_PASSOU = "A data do fim já passou. Escolha outra ou «Sempre»."
const val ERRO_SEM_SESSAO = "Entre na sua conta para ver a sua medicação."

val NOMES_DIAS = listOf("Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado", "Domingo")
val LETRAS_DIAS = listOf("S", "T", "Q", "Q", "S", "S", "D")
// ROADMAP M1.4: nos botões dos dias, «S»/«Q» repetidos confundiam; usa-se a abreviatura
val ABREV_DIAS = listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")
val NOMES_MESES = listOf("janeiro", "fevereiro", "março", "abril", "maio", "junho", "julho",
    "agosto", "setembro", "outubro", "novembro", "dezembro")

// horas sugeridas para cada frequência (as mesmas do protótipo do Figma); o utente pode mudar
fun horasDaFrequencia(vezes : Int) : List<String> = when (vezes) {
    1 -> listOf("13:00")
    2 -> listOf("13:00", "20:00")
    3 -> listOf("08:00", "13:00", "20:00")
    else -> emptyList()
}

fun hora(h : Int, m : Int) : String = "%02d:%02d".format(h, m)

fun ordenarHoras(horas : List<String>) : List<String> = horas.distinct().sorted()

fun diasParaTexto(dias : List<Boolean>) : String = dias.joinToString("") { if (it) "1" else "0" }

fun textoParaDias(texto : String?) : List<Boolean> =
    if (texto == null || texto.length != 7) List(7) { true } else texto.map { it == '1' }

fun validarMedicacao(m : Medicacao) : String? = when {
    m.nome.isNullOrBlank() -> ERRO_SEM_NOME
    m.seNecessario -> null
    m.horarios.isEmpty() -> ERRO_SEM_HORAS
    textoParaDias(m.diasSemana).none { it } -> ERRO_SEM_DIAS
    else -> null
}

// ROADMAP M5.1: a data do fim conta o dia todo (toma-se ainda nesse dia)
fun ultimoMomento(fim : Date) : Calendar = Calendar.getInstance().apply {
    time = fim
    set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59); set(Calendar.SECOND, 59); set(Calendar.MILLISECOND, 999)
}

fun tratamentoTerminou(m : Medicacao, agora : Calendar) : Boolean =
    m.dataFim?.let { ultimoMomento(it.toDate()).before(agora) } ?: false

// em pausa ou com o tratamento terminado: vai para o fim da lista, mais apagado
fun estaInativa(m : Medicacao, agora : Calendar) : Boolean = m.suspensa || tratamentoTerminou(m, agora)

fun ordenarParaLista(medicacoes : List<Medicacao>, agora : Calendar) : List<Medicacao> =
    medicacoes.sortedBy { estaInativa(it, agora) }

// novo medicamento: o fim não pode ser antes de hoje
fun validarFim(fim : Date?, agora : Calendar) : String? =
    if (fim != null && ultimoMomento(fim).before(agora)) ERRO_FIM_PASSOU else null

fun textoData(d : Date) : String {
    val c = Calendar.getInstance().apply { time = d }
    return "${c.get(Calendar.DAY_OF_MONTH)} de ${NOMES_MESES[c.get(Calendar.MONTH)]} de ${c.get(Calendar.YEAR)}"
}

// segunda = 0 ... domingo = 6
fun diaDaSemana(c : Calendar) : Int = (c.get(Calendar.DAY_OF_WEEK) + 5) % 7

// todas as tomas entre «agora» (exclusive) e daqui a «dias» dias, por ordem
fun proximasTomas(m : Medicacao, agora : Calendar, dias : Int = 7) : List<Calendar> {
    val semana = textoParaDias(m.diasSemana)
    if (m.suspensa || m.seNecessario || m.horarios.isEmpty() || semana.none { it }) return emptyList()
    val inicio = m.dataInicio?.toDate()
    val fim = m.dataFim?.let { ultimoMomento(it.toDate()) }
    val tomas = ArrayList<Calendar>()
    for (d in 0..dias) {
        val dia = (agora.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, d) }
        if (!semana[diaDaSemana(dia)]) continue
        for (h in ordenarHoras(m.horarios)) {
            val (hh, mm) = h.split(":").map { it.toInt() }
            val c = (dia.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, hh); set(Calendar.MINUTE, mm)
                set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }
            if (c.after(agora) && (inicio == null || !c.time.before(inicio)) && (fim == null || !c.after(fim))) tomas.add(c)
        }
    }
    return tomas
}

fun proximaToma(m : Medicacao, agora : Calendar) : Calendar? = proximasTomas(m, agora).firstOrNull()

fun datasDasTomas(m : Medicacao, agora : Calendar = Calendar.getInstance()) : List<Date> =
    proximasTomas(m, agora).map { it.time }

// id da medicação -> datas das tomas, para as criar todas
fun datasDeTodas(medicacoes : List<Medicacao>) : Map<String, List<Date>> =
    medicacoes.filter { it.id != null }.associate { it.id!! to datasDasTomas(it) }

fun textoProximaToma(m : Medicacao, agora : Calendar) : String {
    if (m.suspensa) return "Em pausa · sem lembretes"
    if (tratamentoTerminou(m, agora)) return "Tratamento terminado"
    if (m.seNecessario) return "Só se precisar"
    val c = proximaToma(m, agora) ?: return "Sem hora marcada"
    val h = hora(c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE))
    val amanha = (agora.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
    return when {
        mesmoDia(c, agora) -> "Próxima toma hoje às $h"
        mesmoDia(c, amanha) -> "Próxima toma amanhã às $h"
        else -> "Próxima toma ${NOMES_DIAS[diaDaSemana(c)].lowercase()} às $h"
    }
}

fun textoDias(dias : List<Boolean>) : String = when {
    dias.all { it } -> "Todos os dias"
    dias.take(5).all { it } && dias.drop(5).none { it } -> "Dias úteis"
    else -> dias.withIndex().filter { it.value }.joinToString(", ") { NOMES_DIAS[it.index] }
}

fun textoHorario(m : Medicacao) : String {
    val horario = if (m.seNecessario) "Só se precisar"
        else "${textoDias(textoParaDias(m.diasSemana))} · ${ordenarHoras(m.horarios).joinToString(", ")}"
    return m.dataFim?.let { "$horario · até ${textoData(it.toDate())}" } ?: horario
}

private fun mesmoDia(a : Calendar, b : Calendar) =
    a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

// ROADMAP M5.1 (Figma «Partilhar PDF»): texto da lista para o utente partilhar onde quiser.
// É o próprio utente que escolhe a aplicação e a pessoa; a ULS+ não envia nada sozinha.
fun textoPartilha(medicacoes : List<Medicacao>, nome : String? = null) : String {
    val titulo = if (nome.isNullOrBlank()) "A minha medicação" else "Medicação de $nome"
    val linhas = medicacoes.joinToString("\n") { m ->
        val nomeDose = listOfNotNull(m.nome, m.dose?.takeIf { it.isNotBlank() }).joinToString(" · ")
        "• $nomeDose — ${textoHorario(m)}${if (m.suspensa) " (em pausa)" else ""}"
    }
    return "$titulo\n\n$linhas\n\nLista escrita pelo utente na aplicação ULS+. Confirme sempre com o médico ou farmacêutico."
}
