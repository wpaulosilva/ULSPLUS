package upca.example.healthsolutions.ulsplus.ui.medicacao

// ROADMAP M4.4: o que vem no código DataMatrix da caixa (norma GS1).
// Ler o código NÃO prova que a embalagem é autêntica (isso é a verificação oficial, fora da app).
data class CodigoCaixa(
    val gtin : String? = null,       // (01) código do produto
    val validade : String? = null,   // (17) AAMMDD
    val lote : String? = null,       // (10)
    val serie : String? = null,      // (21)
    val nacional : String? = null    // (714) identificador nacional (Portugal), só se vier no código
) {
    val valido : Boolean get() = gtin != null || nacional != null

    // O NN é texto para preservar zeros à esquerda.
    val codigos : List<String> get() = listOfNotNull(nacional, gtin)
}

fun numeroRegisto(valor: String): String? =
    valor.trim().takeIf { it.length == 7 && it.all { c -> c in '0'..'9' } }

private const val GS = '\u001D'

// AIs de tamanho fixo (sem separador a seguir); os outros acabam no GS ou no fim
private val tamanhoFixo = mapOf(
    "00" to 18, "01" to 14, "02" to 14,
    "11" to 6, "12" to 6, "13" to 6, "15" to 6, "16" to 6, "17" to 6, "20" to 2
)
private val variaveis = listOf("714", "10", "21")

// EAN, UPC-A ou ITF-14. Normalizar para o mesmo GTIN usado no campo (01) do DataMatrix.
fun codigoBarras(valor: String?): String? {
    if (valor == null || valor.length !in listOf(8, 12, 13, 14) || !valor.all { it in '0'..'9' }) return null
    val gtin = valor.padStart(14, '0')
    val soma = gtin.mapIndexed { i, c -> c.digitToInt() * if (i % 2 == 0) 3 else 1 }.sum()
    return if (soma % 10 == 0) "(01)$gtin" else null
}

fun lerCodigoCaixa(lido : String?) : CodigoCaixa? {
    if (lido.isNullOrBlank()) return null
    val campos = if (lido.trimStart().startsWith('(')) lerComParenteses(lido) else lerSemParenteses(lido) ?: return null
    val c = CodigoCaixa(
        gtin = campos["01"]?.takeIf { it.length == 14 && it.all(Char::isDigit) },
        validade = campos["17"]?.takeIf { it.length == 6 && it.all(Char::isDigit) },
        lote = campos["10"],
        serie = campos["21"],
        nacional = campos["714"]?.let(::numeroRegisto)
    )
    return c.takeIf { it.valido }
}

// formato legível: (01)05601234567890(17)271231(10)AB12
private fun lerComParenteses(texto : String) : Map<String, String> =
    Regex("""\((\d{2,4})\)([^(]*)""").findAll(texto)
        .associate { it.groupValues[1] to it.groupValues[2].trim().trimEnd(GS) }

// formato da câmara: ]d2 + campos, com GS entre os de tamanho variável
private fun lerSemParenteses(bruto : String) : Map<String, String>? {
    var t = bruto.removePrefix("]d2").removePrefix("]C1").trimStart(GS)
    val campos = mutableMapOf<String, String>()
    while (t.isNotEmpty()) {
        val fixo = tamanhoFixo.entries.firstOrNull { t.startsWith(it.key) }
        if (fixo != null) {
            val fim = fixo.key.length + fixo.value
            if (t.length < fim) return campos.ifEmpty { null }
            campos[fixo.key] = t.substring(fixo.key.length, fim)
            t = t.substring(fim).trimStart(GS)
            continue
        }
        if (!t.take(2).all(Char::isDigit)) break   // não é GS1
        // um campo que não usamos (ex.: 240 ou o número nacional de outro país) salta-se até ao separador
        val ai = variaveis.firstOrNull { t.startsWith(it) }
        val resto = t.substring(ai?.length ?: 0)
        val fim = resto.indexOf(GS).let { if (it < 0) resto.length else it }
        if (ai != null && fim > 0) campos[ai] = resto.substring(0, fim)
        t = resto.substring(fim).trimStart(GS)
    }
    return campos.ifEmpty { null }
}

// «12/2027» (o dia 00 quer dizer fim do mês)
fun textoValidade(aammdd : String?) : String? {
    if (aammdd == null || aammdd.length != 6) return null
    val mes = aammdd.substring(2, 4).toIntOrNull() ?: return null
    if (mes !in 1..12) return null
    return "%02d/20%s".format(mes, aammdd.substring(0, 2))
}

// a validade já passou? (AAMMDD; dia 00 = até ao fim do mês)
fun validadePassou(aammdd : String?, agora : java.util.Date = java.util.Date()) : Boolean {
    if (aammdd == null || aammdd.length != 6 || !aammdd.all(Char::isDigit)) return false
    val c = java.util.Calendar.getInstance().apply { time = agora }
    val hoje = (c.get(java.util.Calendar.YEAR) % 100) * 10000 + (c.get(java.util.Calendar.MONTH) + 1) * 100 + c.get(java.util.Calendar.DAY_OF_MONTH)
    val v = aammdd.toInt()
    val ultimoDia = if (v % 100 == 0) v + 31 else v
    return ultimoDia < hoje
}
