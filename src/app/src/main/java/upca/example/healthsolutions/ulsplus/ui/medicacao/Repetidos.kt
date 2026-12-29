package upca.example.healthsolutions.ulsplus.ui.medicacao

import upca.example.healthsolutions.ulsplus.models.Medicacao
import java.text.Normalizer

// ROADMAP M5.2 (primeira parte): avisar quando o utente junta um medicamento que já tem na lista.
// Compara o código da caixa ou o nome sem a dosagem («Ben-u-ron 1 g» = «ben-u-ron 500 mg»).
// A comparação pela substância ativa precisa do catálogo (M4.1) e fica para depois.

private val UNIDADES = setOf("mg", "g", "mcg", "µg", "ml", "ui", "%", "comprimido", "comprimidos", "cápsula", "cápsulas")

fun nomeParaComparar(nome : String?) : String {
    if (nome.isNullOrBlank()) return ""
    val semAcentos = Normalizer.normalize(nome.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")
    return semAcentos.split(Regex("[\\s,;()/]+"))
        .filter { it.isNotBlank() && it.none { c -> c.isDigit() } && it !in UNIDADES }
        .joinToString(" ")
}

// devolve o medicamento da lista que parece ser o mesmo (ou null); ignora o próprio e os suspensos
fun medicamentoRepetido(nova : Medicacao, lista : List<Medicacao>) : Medicacao? {
    val nome = nomeParaComparar(nova.nome)
    return lista.firstOrNull { outra ->
        outra.id != nova.id && !outra.suspensa && (
            (!nova.codigoMedicamento.isNullOrBlank() && outra.codigoMedicamento == nova.codigoMedicamento) ||
            (nome.isNotEmpty() && nomeParaComparar(outra.nome) == nome)
        )
    }
}

fun textoAvisoRepetido(outra : Medicacao) : String =
    "Já tem «${outra.nome?.trim().orEmpty().ifBlank { "este medicamento" }}» na sua lista. " +
        "Tomar o mesmo medicamento duas vezes pode fazer mal. Antes de juntar, confirme com o médico ou o farmacêutico."
