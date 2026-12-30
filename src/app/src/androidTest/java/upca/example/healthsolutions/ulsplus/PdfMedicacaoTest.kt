package upca.example.healthsolutions.ulsplus

import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.core.content.FileProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.ui.medicacao.criarPdfMedicacao

// ROADMAP M5.5: o PDF da lista abre e passa para uma segunda página quando a lista é grande (dados inventados)
@RunWith(AndroidJUnit4::class)
class PdfMedicacaoTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun paginas(medicacoes : List<Medicacao>) : Int {
        val ficheiro = criarPdfMedicacao(context, medicacoes)
        assertTrue(ficheiro.length() > 0)
        assertEquals("%PDF", ficheiro.readBytes().copyOf(4).decodeToString())
        return PdfRenderer(ParcelFileDescriptor.open(ficheiro, ParcelFileDescriptor.MODE_READ_ONLY)).use { it.pageCount }
    }

    @Test
    fun listaCurta_umaPagina() {
        assertEquals(1, paginas(listOf(Medicacao(nome = "Medicamento A", dose = "1 comprimido", horarios = listOf("08:00")))))
    }

    @Test
    fun listaGrande_continuaNaPaginaSeguinte() {
        val muitos = (1..40).map { Medicacao(nome = "Medicamento $it", dose = "1 comprimido com a refeição", horarios = listOf("08:00", "20:00")) }
        assertTrue(paginas(muitos) > 1)
    }

    @Test
    fun ficheiro_podeSerPartilhado() {
        val ficheiro = criarPdfMedicacao(context, listOf(Medicacao(nome = "Medicamento A")))
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fotocaixa", ficheiro)
        assertTrue(uri.toString().startsWith("content://"))
    }
}
