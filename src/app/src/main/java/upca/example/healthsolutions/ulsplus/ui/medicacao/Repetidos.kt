package upca.example.healthsolutions.ulsplus.ui.medicacao

import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.semAcentos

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

// substâncias que os dois têm (sem contar maiúsculas nem acentos)
fun substanciasEmComum(uma : List<String>, outra : List<String>) : List<String> {
    val daOutra = outra.map { it.semAcentos().trim() }.filter { it.isNotEmpty() }.toSet()
    return uma.filter { it.semAcentos().trim() in daOutra }.distinctBy { it.semAcentos().trim() }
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

fun textoAvisoRepetido(outra : Medicacao, nova : Medicacao? = null) : String {
    val nomeOutra = outra.nome?.trim().orEmpty().ifBlank { "este medicamento" }
    val comuns = nova?.let { substanciasEmComum(outra.substanciasAtivas, it.substanciasAtivas) }.orEmpty()
    val mesmoNome = nova != null && nomeParaComparar(nova.nome) == nomeParaComparar(outra.nome)
    val mesmoCodigo = nova != null && !nova.codigoMedicamento.isNullOrBlank() && nova.codigoMedicamento == outra.codigoMedicamento
    return if (comuns.isNotEmpty() && !mesmoNome && !mesmoCodigo) {
        "«$nomeOutra», que já está na sua lista, tem a mesma substância ativa: ${comuns.joinToString(" e ").lowercase()}. " +
            "Tomar os dois pode fazer mal. Antes de juntar, confirme com o médico ou o farmacêutico."
    } else {
        "Já tem «$nomeOutra» na sua lista. " +
            "Tomar o mesmo medicamento duas vezes pode fazer mal. Antes de juntar, confirme com o médico ou o farmacêutico."
    }
}
