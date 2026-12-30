package upca.example.healthsolutions.ulsplus.ui.medicamentos

import upca.example.healthsolutions.ulsplus.models.Medicamento
import upca.example.healthsolutions.ulsplus.semAcentos
import upca.example.healthsolutions.ulsplus.toLongDate
import java.util.Calendar
import java.util.Date

// ROADMAP M4.3: pesquisa de medicamentos pelo nome, substância ativa, dosagem ou forma

// uma linha da lista; o laboratório só aparece quando é preciso para distinguir dois iguais
data class ResultadoPesquisa(
    val medicamento : Medicamento,
    val mostrarLaboratorio : Boolean = false
)

fun nomeComDosagem(m : Medicamento) : String =
    listOfNotNull(m.nome, m.dosagem).joinToString(" ")

// «Eliquis 2.5mg» -> [eliquis, 2,5, mg]
fun palavrasParaPesquisar(texto : String) : List<String> =
    texto.semAcentos()
        .replace("-", "")
        .replace(Regex("(\\d)\\.(\\d)"), "$1,$2")
        .replace(Regex("(\\d)([a-z])"), "$1 $2")
        .split(Regex("[\\s/;()+]+|,(?!\\d)"))
        .filter { it.isNotBlank() }

// ROADMAP M4.3: o catálogo é grande; só se pesquisa no Firestore a partir de 2 letras
const val LETRAS_PARA_PESQUISAR = 2

// o mesmo texto que o importador guarda em nomePesquisa e substanciaPesquisa
fun textoParaPesquisar(texto : String) : String = palavrasParaPesquisar(texto).joinToString(" ")

fun podePesquisar(pesquisa : String) : Boolean =
    (palavrasParaPesquisar(pesquisa).firstOrNull()?.length ?: 0) >= LETRAS_PARA_PESQUISAR

// O catálogo tem uma ficha por tamanho de caixa; na lista só interessa o nome, a dosagem e a forma.
// Fica a ficha de uma caixa portuguesa, se houver.
fun agruparMedicamentos(lista : List<Medicamento>) : List<ResultadoPesquisa> {
    val unicos = lista
        .filter { !it.nome.isNullOrBlank() }
        .groupBy { listOf(it.nome, it.dosagem, it.forma, it.substanciasAtivas, it.laboratorio) }
        .map { (_, caixas) -> caixas.sortedWith(compareBy({ !it.apresentacaoPt }, { it.codigo })).first() }
    val iguais = unicos.groupingBy { listOf(it.nome, it.dosagem, it.forma) }.eachCount()
    return unicos
        .sortedWith(compareBy({ it.nome?.semAcentos() }, { dosagemEmNumero(it.dosagem) }, { it.forma }, { it.laboratorio }))
        .map { ResultadoPesquisa(it, mostrarLaboratorio = iguais.getValue(listOf(it.nome, it.dosagem, it.forma)) > 1) }
}

// todas as palavras escritas têm de ser o início de uma palavra do medicamento
fun pesquisarMedicamentos(lista : List<ResultadoPesquisa>, pesquisa : String) : List<ResultadoPesquisa> {
    val palavras = palavrasParaPesquisar(pesquisa)
    if (palavras.isEmpty()) return lista
    return lista.filter { resultado ->
        val m = resultado.medicamento
        val texto = palavrasParaPesquisar(
            (listOfNotNull(m.nome, m.dosagem, m.forma, m.laboratorio) + m.substanciasAtivas).joinToString(" ")
        )
        palavras.all { palavra -> texto.any { it.startsWith(palavra) } }
    }
}

// para «5 mg» ficar antes de «10 mg»
private fun dosagemEmNumero(dosagem : String?) : Double =
    Regex("\\d+(?:[.,]\\d+)?").find(dosagem.orEmpty())?.value?.replace(",", ".")?.toDoubleOrNull() ?: 0.0

const val ANOS_INFORMACAO_ANTIGA = 5

// informação com mais de 5 anos (ou sem data) leva um aviso na ficha
fun informacaoAntiga(data : Date?, agora : Date = Date()) : Boolean {
    if (data == null) return true
    val limite = Calendar.getInstance().apply {
        time = agora
        add(Calendar.YEAR, -ANOS_INFORMACAO_ANTIGA)
    }
    return data.before(limite.time)
}

// a explicação simples só se mostra depois de um profissional a rever
fun paraQueServe(m : Medicamento) : String? =
    m.explicacaoSimples?.takeIf { m.verificado && it.isNotBlank() } ?: m.indicacoes?.takeIf { it.isNotBlank() }

fun avisoInformacaoAntiga(data : Date?, agora : Date = Date()) : String? = when {
    !informacaoAntiga(data, agora) -> null
    data == null -> "Não sabemos de quando é esta informação. Confirme com o seu farmacêutico."
    else -> "Esta informação é de ${data.toLongDate()} e pode ter mudado. Confirme com o seu farmacêutico."
}

// os avisos vêm antes dos textos longos, porque o Android corta a leitura a partir de certo tamanho
fun textoOuvirMedicamento(m : Medicamento, agora : Date = Date()) : String = listOfNotNull(
    nomeComDosagem(m),
    m.substanciasAtivas.takeIf { it.isNotEmpty() }?.let { "Substância ativa: ${it.joinToString(" e ")}" },
    avisoInformacaoAntiga(m.atualizadoEm?.toDate(), agora),
    AVISO_DOSE,
    paraQueServe(m)?.let { "Para que serve. $it" },
    m.precaucoes?.takeIf { it.isNotBlank() }?.let { "Cuidados a ter. $it" }
).joinToString(". ") { it.trim().removeSuffix(".") }

const val AVISO_DOSE = "Tome sempre a dose que o seu médico ou farmacêutico indicou."
