package upca.example.healthsolutions.ulsplus.ui.entretenimento

import androidx.annotation.DrawableRes
import upca.example.healthsolutions.ulsplus.R
import kotlin.random.Random

// ROADMAP M3.4: jogo da memória com as ilustrações da app (sem textos de saúde)
enum class Figura(@DrawableRes val imagem : Int, val nome : String) {
    CASA(R.drawable.ill_home, "Casa"),
    SAPATOS(R.drawable.ill_shoes, "Sapatos"),
    NOITE(R.drawable.ill_night, "Noite"),
    BANHO(R.drawable.ill_bath, "Banho"),
    LEVANTAR(R.drawable.ill_rise, "Levantar"),
    MEDICAMENTOS(R.drawable.ill_medicine, "Medicamentos")
}

data class Carta(
    val figura : Figura,
    val virada : Boolean = false,
    val encontrada : Boolean = false
)

data class JogoMemoria(
    val cartas : List<Carta> = emptyList(),
    val jogadas : Int = 0
) {
    // as que estão viradas para cima mas ainda não fazem par
    val abertas : List<Int>
        get() = cartas.indices.filter { cartas[it].virada && !cartas[it].encontrada }

    val pares : Int get() = cartas.count { it.encontrada } / 2
    val totalPares : Int get() = cartas.size / 2
    val terminado : Boolean get() = cartas.isNotEmpty() && cartas.all { it.encontrada }
    // duas viradas que não são par: espera antes de as esconder
    val aEsperar : Boolean get() = abertas.size == 2
}

const val PARES_JOGO = 6

fun novoJogo(pares : Int = PARES_JOGO, random : Random = Random.Default) : JogoMemoria {
    val figuras = Figura.entries.take(pares.coerceIn(2, Figura.entries.size))
    return JogoMemoria(cartas = (figuras + figuras).shuffled(random).map { Carta(it) })
}

// vira uma carta; se forem duas iguais ficam encontradas
fun JogoMemoria.virar(indice : Int) : JogoMemoria {
    val carta = cartas.getOrNull(indice) ?: return this
    if (carta.virada || carta.encontrada || aEsperar) return this
    var novas = cartas.toMutableList().also { it[indice] = carta.copy(virada = true) }
    val abertasAgora = novas.indices.filter { novas[it].virada && !novas[it].encontrada }
    var contaJogada = 0
    if (abertasAgora.size == 2) {
        contaJogada = 1
        val (a, b) = abertasAgora
        if (novas[a].figura == novas[b].figura) {
            novas[a] = novas[a].copy(encontrada = true)
            novas[b] = novas[b].copy(encontrada = true)
        }
    }
    return copy(cartas = novas, jogadas = jogadas + contaJogada)
}

// volta a esconder as duas que não fazem par
fun JogoMemoria.esconderAbertas() : JogoMemoria =
    copy(cartas = cartas.map { if (it.virada && !it.encontrada) it.copy(virada = false) else it })

fun textoFimDoJogo(jogadas : Int) : String =
    if (jogadas == 1) "Encontrou todos os pares em 1 jogada." else "Encontrou todos os pares em $jogadas jogadas."
