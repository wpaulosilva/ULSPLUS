package upca.example.healthsolutions.ulsplus.models

import com.google.firebase.Timestamp
import java.util.Date

// ROADMAP M7.3: parceiro com desconto. Só a ULS os cria, em parceiros/{id} (portal da ULS ou consola).
data class Parceiro(
    var id : String = "",
    var nome : String? = null,
    var descricao : String? = null,
    var localidade : String? = null,
    var pontos : Long = 0,
    var ativo : Boolean = false,
    // parceiro inventado para experimentar a troca (o portal marca-o)
    var teste : Boolean = false
)

data class Troca(
    val id : String,
    val parceiro : String,
    val pontos : Long,
    val em : Date? = null
)

// ROADMAP M7.2: os pontos estão no documento do utente (users/{uid}), protegidos pelas regras
data class PontosDoUtente(
    val acumulados : Long = 0,
    val gastos : Long = 0,
    val atividades : Map<String, Date?> = emptyMap(),
    val trocas : List<Troca> = emptyList()
) {
    val saldo : Long get() = (acumulados - gastos).coerceAtLeast(0)
}

private fun data(valor : Any?) : Date? = (valor as? Timestamp)?.toDate() ?: (valor as? Date)

// lê os campos do documento do utente (os que faltam ficam a zero)
fun lerPontos(dados : Map<String, Any?>?) : PontosDoUtente {
    if (dados == null) return PontosDoUtente()
    val atividades = (dados["atividades"] as? Map<*, *>).orEmpty()
        .mapNotNull { (k, v) -> (k as? String)?.let { it to data(v) } }.toMap()
    val trocas = (dados["trocas"] as? Map<*, *>).orEmpty().mapNotNull { (k, v) ->
        val t = v as? Map<*, *> ?: return@mapNotNull null
        Troca(
            id = k as? String ?: return@mapNotNull null,
            parceiro = t["parceiro"] as? String ?: "",
            pontos = (t["pontos"] as? Number)?.toLong() ?: 0,
            em = data(t["em"])
        )
    }.sortedByDescending { it.em ?: Date(Long.MAX_VALUE) }
    return PontosDoUtente(
        acumulados = (dados["pontosAcumulados"] as? Number)?.toLong() ?: 0,
        gastos = (dados["pontosGastos"] as? Number)?.toLong() ?: 0,
        atividades = atividades,
        trocas = trocas
    )
}
