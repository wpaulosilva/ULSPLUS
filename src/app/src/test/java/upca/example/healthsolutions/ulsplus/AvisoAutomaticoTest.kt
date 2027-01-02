package upca.example.healthsolutions.ulsplus

import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.models.EstadoCuidador
import upca.example.healthsolutions.ulsplus.models.EstadoToma
import upca.example.healthsolutions.ulsplus.models.Toma
import upca.example.healthsolutions.ulsplus.repositories.PRAZO_MAXIMO
import upca.example.healthsolutions.ulsplus.ui.cuidadores.telemovelValido
import upca.example.healthsolutions.ulsplus.ui.cuidadores.textoEstado
import upca.example.healthsolutions.ulsplus.ui.cuidadores.textoPrivacidadeCuidadores
import upca.example.healthsolutions.ulsplus.ui.medicacao.deveAvisarCuidador
import upca.example.healthsolutions.ulsplus.ui.medicacao.proximaAExpirar
import upca.example.healthsolutions.ulsplus.ui.perfil.PRAZOS_CONFIRMACAO
import java.util.Date

// ROADMAP M8.1 / M8.2: fim do prazo, aviso ao cuidador e número de telemóvel (dados inventados)
class AvisoAutomaticoTest {

    private val agora = Date(1_798_880_400_000L)
    private fun toma(minutosAtras : Long, estado : EstadoToma = EstadoToma.agendada, id : String = "1") =
        Toma(id = id, idMedicacao = "m", dataHora = Timestamp(Date(agora.time - minutosAtras * 60_000L)), estado = estado)

    @Test
    fun aviso_soDeTomaNaoConfirmadaNasUltimas24Horas() {
        assertTrue(deveAvisarCuidador(toma(31, EstadoToma.naoConfirmada), agora))
        assertFalse(deveAvisarCuidador(toma(31, EstadoToma.tomada), agora))
        assertFalse(deveAvisarCuidador(toma(31, EstadoToma.adiada), agora))
        assertFalse(deveAvisarCuidador(toma(25 * 60, EstadoToma.naoConfirmada), agora))
    }

    @Test
    fun proximaAExpirar_eAMaisAntigaAindaDentroDoPrazo() {
        val tomas = listOf(toma(-10, id = "futura"), toma(5, id = "recente"), toma(20, id = "antiga"),
            toma(25, EstadoToma.tomada, "tomada"), toma(40, id = "expirada"))
        assertEquals("antiga", proximaAExpirar(tomas, agora, 30)?.id)
        assertNull(proximaAExpirar(listOf(toma(-10)), agora, 30))
    }

    @Test
    fun prazoDesconhecido_esperaPeloMaiorDoPerfil() {
        assertEquals(PRAZOS_CONFIRMACAO.maxOf { it.first }, PRAZO_MAXIMO)
    }

    @Test
    fun telemovel_naoAceitaTelefoneFixo() {
        assertTrue(telemovelValido("+351 912 345 678"))
        assertFalse(telemovelValido("258 000 000"))
        assertFalse(telemovelValido("91234567"))
    }

    @Test
    fun cartao_soDizOQueAconteceu() {
        assertNull(textoEstado(EstadoCuidador.porContactar))
        assertEquals("Pediu para não receber avisos", textoEstado(EstadoCuidador.parou))
        assertTrue(textoPrivacidadeCuidadores(false).contains("não envia mensagens"))
        assertFalse(textoPrivacidadeCuidadores(true).contains("não envia mensagens"))
        // enquanto não houver WhatsApp, a app não pede avisos
        assertFalse(BuildConfig.AVISOS_CUIDADOR)
    }
}
