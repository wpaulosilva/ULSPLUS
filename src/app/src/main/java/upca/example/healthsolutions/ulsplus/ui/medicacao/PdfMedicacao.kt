package upca.example.healthsolutions.ulsplus.ui.medicacao

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import upca.example.healthsolutions.ulsplus.models.Medicacao
import java.io.File

// ROADMAP M5.5: a lista da medicação em PDF, para o utente mostrar ao médico ou à farmácia.
// O ficheiro fica só na cache da app e é o utente que escolhe com quem o partilha.

// A4 em pontos
private const val LARGURA = 595
private const val ALTURA = 842
private const val MARGEM = 48f

// uma linha do PDF: o texto e se é título
data class LinhaPdf(val texto : String, val titulo : Boolean = false)

fun linhasPdfMedicacao(medicacoes : List<Medicacao>, nome : String? = null) : List<LinhaPdf> {
    val titulo = if (nome.isNullOrBlank()) "A minha medicação" else "Medicação de $nome"
    val linhas = mutableListOf(LinhaPdf(titulo, titulo = true))
    medicacoes.forEach { m ->
        linhas += LinhaPdf(m.nome?.trim().orEmpty().ifBlank { "Medicamento sem nome" } +
            if (m.suspensa) " (em pausa)" else "", titulo = true)
        m.dose?.takeIf { it.isNotBlank() }?.let { linhas += LinhaPdf("Dose: ${it.trim()}") }
        linhas += LinhaPdf("Quando: ${textoHorario(m)}")
        m.substanciasAtivas.takeIf { it.isNotEmpty() }?.let { linhas += LinhaPdf("Substância ativa: ${it.joinToString(" e ")}") }
    }
    linhas += LinhaPdf("Lista escrita pelo utente na aplicação ULS+. Confirme sempre com o médico ou farmacêutico.")
    return linhas
}

// parte o texto em linhas que cabem na largura
private fun partir(texto : String, paint : Paint, largura : Float) : List<String> {
    val resultado = mutableListOf<String>()
    var atual = ""
    texto.split(" ").forEach { palavra ->
        val tentativa = if (atual.isEmpty()) palavra else "$atual $palavra"
        if (paint.measureText(tentativa) <= largura || atual.isEmpty()) atual = tentativa
        else { resultado += atual; atual = palavra }
    }
    if (atual.isNotEmpty()) resultado += atual
    return resultado
}

fun criarPdfMedicacao(context : Context, medicacoes : List<Medicacao>, nome : String? = null) : File {
    val normal = Paint().apply { color = Color.BLACK; textSize = 14f; isAntiAlias = true }
    val forte = Paint(normal).apply { textSize = 17f; typeface = Typeface.DEFAULT_BOLD; color = Color.rgb(0x1B, 0x5E, 0x3B) }
    val documento = PdfDocument()
    var numero = 1
    var pagina = documento.startPage(PdfDocument.PageInfo.Builder(LARGURA, ALTURA, numero).create())
    var y = MARGEM + 10f
    linhasPdfMedicacao(medicacoes, nome).forEachIndexed { i, linha ->
        val paint = if (linha.titulo) forte else normal
        if (linha.titulo && i > 0) y += 14f
        partir(linha.texto, paint, LARGURA - 2 * MARGEM).forEach { pedaco ->
            if (y > ALTURA - MARGEM) {
                documento.finishPage(pagina)
                numero++
                pagina = documento.startPage(PdfDocument.PageInfo.Builder(LARGURA, ALTURA, numero).create())
                y = MARGEM + 10f
            }
            pagina.canvas.drawText(pedaco, MARGEM, y, paint)
            y += paint.textSize * 1.45f
        }
    }
    documento.finishPage(pagina)
    val ficheiro = File(context.cacheDir, "partilha/a-minha-medicacao.pdf")
    ficheiro.parentFile?.mkdirs()
    ficheiro.outputStream().use { documento.writeTo(it) }
    documento.close()
    return ficheiro
}

// o utente escolhe a aplicação; se o PDF falhar, partilha o texto
fun partilharMedicacao(context : Context, medicacoes : List<Medicacao>) {
    val envio = Intent(Intent.ACTION_SEND)
        .putExtra(Intent.EXTRA_SUBJECT, "A minha medicação")
        .putExtra(Intent.EXTRA_TEXT, textoPartilha(medicacoes))
    try {
        val ficheiro = criarPdfMedicacao(context, medicacoes)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fotocaixa", ficheiro)
        envio.setType("application/pdf")
            .putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    } catch (e : Exception) {
        envio.setType("text/plain")
    }
    context.startActivity(Intent.createChooser(envio, "Partilhar a minha medicação"))
}
