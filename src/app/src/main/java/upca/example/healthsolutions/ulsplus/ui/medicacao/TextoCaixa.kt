package upca.example.healthsolutions.ulsplus.ui.medicacao

import upca.example.healthsolutions.ulsplus.models.Medicamento
import upca.example.healthsolutions.ulsplus.semAcentos

data class TextoCaixa(
    val numero: String = "",
    val nome: String = "",
    val dosagem: String = "",
    val forma: String = ""
)

// Só reconhecer um NN identificado como tal. Um lote ou uma série também podem ter sete algarismos.
private val registo = Regex(
    """(?i)\b(?:NN|N[.º°o]*\s*(?:de\s+)?registo|n[uú]mero\s+de\s+registo)\s*[:.\-]?\s*([0-9]{7})(?![0-9])"""
)
private const val UNIDADE = """(?:mg|mcg|[µμ]g|g|ml|ui)(?:\s*/\s*(?:\d+\s*)?ml)?"""
internal val unidadeDose = Regex("(?i)$UNIDADE")
internal val numeroNoFim = Regex("""\b\d+(?:[,.]\d+)?[,.]?$""")
private val dose = Regex("""(?i)\b\d+(?:[,.]\d+)?\s*$UNIDADE\b""")
private val formas = Regex(
    """(?i)\b(comprimido|c[aá]psula|suposit[oó]rio|xarope|solu[cç][aã]o oral|suspens[aã]o oral|creme|pomada|gel|granulado)s?\b"""
)
private val rotulos = Regex(
    """(?i)\b(?:lote|lot|validade|val|exp|sn|nn|gtin|registo|laborat[oó]rio|unidades|via oral|oral|uso|adultos|crian[cç]as|medicamento|gen[eé]rico|mg|ml|c[aá]psulas?|comprimidos?)\b"""
)

fun lerTextoCaixa(texto: String): TextoCaixa {
    val numeros = registo.findAll(texto).map { it.groupValues[1] }.distinct().toList()
    val linhas = texto.lines().map { it.trim() }.filter { it.isNotBlank() }
    val dosagem = dose.find(texto)?.value.orEmpty()
    val forma = formas.find(texto)?.groupValues?.get(1).orEmpty()
    val posicaoDose = linhas.indexOfFirst { dose.containsMatchIn(it) }
    val nomes = linhas.mapIndexedNotNull { indice, linha ->
        val nome = linha.substringBeforeDose().trim(' ', '-', '®', '™', ':', ',', '.')
        if (nome.length !in 3..100 || nome.none { it.isLetter() } ||
            rotulos.containsMatchIn(nome) || formas.containsMatchIn(nome)) return@mapIndexedNotNull null
        indice to nome
    }
    // O nome costuma estar na mesma linha da dosagem ou imediatamente antes. A edição é sempre possível.
    val nome = nomes.firstOrNull { it.first == posicaoDose }
        ?: nomes.lastOrNull { it.first < posicaoDose }
        ?: nomes.firstOrNull()
    return TextoCaixa(numeros.singleOrNull().orEmpty(), nome?.second.orEmpty(), dosagem, forma)
}

private fun String.substringBeforeDose(): String = take(dose.find(this)?.range?.first ?: length)

private fun normalizar(valor: String) = valor.semAcentos().replace(Regex("""[\s-]+"""), "").replace(',', '.')

// Uma leitura incompleta pode omitir parte da dosagem. Ordenar as hipóteses sem esconder alternativas.
fun ordenarCandidatos(criterios: TextoCaixa, fichas: List<Medicamento>): List<Medicamento> {
    val nome = normalizar(criterios.nome)
    val dosagem = normalizar(criterios.dosagem)
    val forma = normalizar(criterios.forma)
    return fichas.sortedWith(
        compareByDescending<Medicamento> { normalizar(it.nome.orEmpty()) == nome }
            .thenByDescending { dosagem.isNotEmpty() && normalizar(it.dosagem.orEmpty()) == dosagem }
            .thenByDescending { forma.isNotEmpty() && normalizar(it.forma.orEmpty()) == forma }
    )
}
