package upca.example.healthsolutions.ulsplus.ui.medicacao

import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.semAcentos
import java.util.Calendar

// ROADMAP M5.2 (primeira parte): avisar quando o utente junta um medicamento que já tem na lista.
// Compara o código da caixa ou o nome sem a dosagem («Ben-u-ron 1 g» = «ben-u-ron 500 mg»).
// Com a ficha do catálogo compara também as substâncias ativas: marcas diferentes com a mesma
// substância, ou uma associação que a inclui, também contam.

private val UNIDADES = setOf("mg", "g", "mcg", "µg", "ml", "ui", "%", "comprimido", "comprimidos", "cápsula", "cápsulas")

fun nomeParaComparar(nome : String?) : String {
    if (nome.isNullOrBlank()) return ""
    return nome.semAcentos().split(Regex("[\\s,;()/]+"))
        .filter { it.isNotBlank() && it.none { c -> c.isDigit() } && it !in UNIDADES }
        .joinToString(" ")
}

private val SAIS = setOf("cloridrato", "dicloridrato", "bromidrato", "besilato", "mesilato", "maleato", "tartarato", "succinato", "fumarato", "hemifumarato")

// tira o sal do nome, «Cloridrato de metformina» fica «metformina»
fun substanciaParaComparar(substancia : String) : String {
    val palavras = substancia.semAcentos().trim().split(Regex("\\s+"))
    return if (palavras.size > 2 && palavras[0] in SAIS && palavras[1] == "de") palavras.drop(2).joinToString(" ")
    else palavras.joinToString(" ")
}

// substâncias que os dois têm (sem contar maiúsculas, acentos nem o sal)
fun substanciasEmComum(uma : List<String>, outra : List<String>) : List<String> {
    val daOutra = outra.map { substanciaParaComparar(it) }.filter { it.isNotEmpty() }.toSet()
    return uma.filter { substanciaParaComparar(it) in daOutra }.distinctBy { substanciaParaComparar(it) }
}

// devolve o medicamento da lista que parece ser o mesmo (ou null); ignora o próprio e os suspensos
fun medicamentoRepetido(nova : Medicacao, lista : List<Medicacao>) : Medicacao? {
    val nome = nomeParaComparar(nova.nome)
    return lista.firstOrNull { outra ->
        outra.id != nova.id && !outra.suspensa && (
            (!nova.codigoMedicamento.isNullOrBlank() && outra.codigoMedicamento == nova.codigoMedicamento) ||
            (nome.isNotEmpty() && nomeParaComparar(outra.nome) == nome) ||
            substanciasEmComum(nova.substanciasAtivas, outra.substanciasAtivas).isNotEmpty()
        )
    }
}

const val AVISO_SUBSTANCIA_POR_VERIFICAR = "Substância ativa ainda não verificada. " +
    "Escolha da lista ou leia a caixa para sabermos se já toma outro com a mesma substância."

const val CONSELHO_SUBSTANCIA = "Fale com um profissional de saúde ou com o farmacêutico antes de tomar."

private fun juntarNomes(nomes : List<String>) : String =
    if (nomes.size < 2) nomes.joinToString() else nomes.dropLast(1).joinToString(", ") + " e " + nomes.last()

// ex.: "Ben-u-ron 1 g e Paracetamol 500 mg têm a mesma substância ativa: paracetamol."
fun textoMesmaSubstancia(nomes : List<String?>, substancias : List<String>) : String {
    val medicamentos = juntarNomes(nomes.map { it?.trim().orEmpty().ifBlank { "Um medicamento" } })
    val texto = juntarNomes(substancias.map { it.lowercase() })
    return if (substancias.size == 1) "$medicamentos têm a mesma substância ativa: $texto."
    else "$medicamentos têm as mesmas substâncias ativas: $texto."
}

// medicamentos diferentes mas com a mesma substância
fun repetidoPelaSubstancia(outra : Medicacao, nova : Medicacao) : Boolean {
    val mesmoNome = nomeParaComparar(nova.nome) == nomeParaComparar(outra.nome)
    val mesmoCodigo = !nova.codigoMedicamento.isNullOrBlank() && nova.codigoMedicamento == outra.codigoMedicamento
    return substanciasEmComum(outra.substanciasAtivas, nova.substanciasAtivas).isNotEmpty() && !mesmoNome && !mesmoCodigo
}

// substâncias repetidas de cada medicamento da lista (id -> substâncias)
fun substanciasRepetidas(lista : List<Medicacao>, agora : Calendar = Calendar.getInstance()) : Map<String, List<String>> {
    val ativas = lista.filter { it.id != null && !estaInativa(it, agora) }
    return ativas.associate { m ->
        m.id!! to substanciasEmComum(m.substanciasAtivas, ativas.filter { it.id != m.id }.flatMap { it.substanciasAtivas })
    }.filterValues { it.isNotEmpty() }
}

private fun substanciasDiferentes(repetidas : Map<String, List<String>>) : List<String> =
    repetidas.values.flatten().distinctBy { substanciaParaComparar(it) }

fun tituloSubstancias(repetidas : Map<String, List<String>>) : String =
    if (substanciasDiferentes(repetidas).size == 1) "Atenção: ${repetidas.size} medicamentos têm a mesma substância"
    else "Atenção: ${repetidas.size} medicamentos têm substâncias repetidas"

fun textoSubstanciasDaLista(lista : List<Medicacao>, repetidas : Map<String, List<String>>) : String =
    substanciasDiferentes(repetidas).joinToString(" ") { substancia ->
        val nomes = lista.filter { substanciasEmComum(repetidas[it.id].orEmpty(), listOf(substancia)).isNotEmpty() }.map { it.nome }
        textoMesmaSubstancia(nomes, listOf(substancia))
    }

fun textoAvisoRepetido(outra : Medicacao, nova : Medicacao? = null) : String {
    val nomeOutra = outra.nome?.trim().orEmpty().ifBlank { "este medicamento" }
    return if (nova != null && repetidoPelaSubstancia(outra, nova)) {
        textoMesmaSubstancia(listOf(nova.nome, outra.nome), substanciasEmComum(outra.substanciasAtivas, nova.substanciasAtivas))
    } else {
        "Já tem «$nomeOutra» na sua lista. " +
            "Tomar o mesmo medicamento duas vezes pode fazer mal. Antes de juntar, confirme com o médico ou o farmacêutico."
    }
}
