package upca.example.healthsolutions.ulsplus

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.ui.consultas.UlsCoralTexto
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsInicioBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsNavUnselected
import upca.example.healthsolutions.ulsplus.ui.theme.UlsOnYellow
import upca.example.healthsolutions.ulsplus.ui.theme.UlsPlaceholder
import upca.example.healthsolutions.ulsplus.ui.theme.UlsRed
import upca.example.healthsolutions.ulsplus.ui.theme.UlsSafetyBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsSafetyMuted
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary
import upca.example.healthsolutions.ulsplus.ui.theme.UlsYellow

// ROADMAP M1.4: os pares de cores usados em texto têm contraste de pelo menos 4,5:1 (WCAG AA)
class ContrasteTest {

    private fun contraste(a : Color, b : Color) : Double {
        val (claro, escuro) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (claro + 0.05) / (escuro + 0.05)
    }

    private val branco = Color.White

    @Test
    fun textosLegiveis() {
        val pares = mapOf(
            "barra de baixo por escolher" to (UlsNavUnselected to branco),
            "texto de ajuda nas caixas" to (UlsPlaceholder to branco),
            "texto secundário" to (UlsTextSecondary to branco),
            "texto da Segurança" to (UlsSafetyMuted to UlsSafetyBackground),
            "vermelho (Apagar, erros)" to (UlsRed to branco),
            "botão verde" to (branco to UlsGreen),
            "botão verde escuro" to (branco to UlsGreenDark),
            "botão vermelho" to (branco to UlsRed),
            "verde no fundo do Início" to (UlsGreen to UlsInicioBackground),
            "texto sobre amarelo" to (UlsOnYellow to UlsYellow),
            "laranja das Consultas" to (UlsCoralTexto to Color(0xFFFFF7F3))
        )
        val falhas = pares.filter { (_, p) -> contraste(p.first, p.second) < 4.5 }
            .map { (nome, p) -> "$nome: %.2f".format(contraste(p.first, p.second)) }
        assertTrue(falhas.joinToString("; "), falhas.isEmpty())
    }
}
