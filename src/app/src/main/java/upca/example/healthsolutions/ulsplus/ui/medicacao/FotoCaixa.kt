package upca.example.healthsolutions.ulsplus.ui.medicacao

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.Text as TextoML
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import upca.example.healthsolutions.ulsplus.models.Medicamento
import upca.example.healthsolutions.ulsplus.ui.medicamentos.nomeComDosagem
import java.io.File

private fun fotoTemporaria(context: Context) = File(context.cacheDir, "foto_caixa/caixa.jpg")

@Composable
fun rememberFotografarCaixa(onFoto: (Context, File, Boolean) -> Unit, onErro: () -> Unit): (Boolean) -> Unit {
    val context = LocalContext.current
    val foto = fotoTemporaria(context)
    var lerCodigo by rememberSaveable { mutableStateOf(false) }
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { capturada ->
        if (capturada) onFoto(context.applicationContext, foto, lerCodigo) else foto.delete()
    }
    return { codigo ->
        try {
            lerCodigo = codigo
            foto.parentFile?.mkdirs()
            foto.delete()
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fotocaixa", foto)
            camara.launch(uri)
        } catch (e: android.content.ActivityNotFoundException) {
            foto.delete()
            onErro()
        } catch (e: SecurityException) {
            foto.delete()
            onErro()
        }
    }
}

// O ML Kit lê o ficheiro no telemóvel. A fotografia não é guardada na ficha nem enviada à função.
private suspend fun <T> lerImagem(context: Context, foto: File, ler: suspend (InputImage) -> T): T = withContext(Dispatchers.IO) {
    try {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fotocaixa", foto)
        ler(InputImage.fromFilePath(context, uri))
    } finally {
        foto.delete()
    }
}

suspend fun reconhecerCaixa(context: Context, foto: File): TextoCaixa = lerImagem(context, foto) { imagem ->
    TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).use { leitor ->
        lerTextoCaixa(linhasDaCaixa(leitor.process(imagem).await()))
    }
}

private fun codigoDoLeitor(codigo: Barcode): String? =
    if (codigo.format == Barcode.FORMAT_DATA_MATRIX) codigo.rawValue else codigoBarras(codigo.rawValue)

internal fun criarLeitorCodigos() = BarcodeScanning.getClient(
    BarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_DATA_MATRIX, Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8,
            Barcode.FORMAT_UPC_A, Barcode.FORMAT_ITF)
        .build()
)

// Uma caixa pode ter um DataMatrix e um EAN. Preferir o DataMatrix e evitar escolher entre caixas.
internal fun escolherCodigo(codigos: List<Barcode>): String? {
    val valores = codigos.mapNotNull(::codigoDoLeitor).distinct()
    val nacionais = valores.filter { lerCodigoCaixa(it)?.nacional != null }
    return if (nacionais.isNotEmpty()) nacionais.singleOrNull() else valores.singleOrNull()
}

suspend fun reconhecerCodigo(context: Context, foto: File): String? = lerImagem(context, foto) { imagem ->
    criarLeitorCodigos().use { leitor ->
        escolherCodigo(leitor.process(imagem).await())
    }
}

// A unidade em letra pequena pode ficar num bloco separado do número, mesmo na mesma linha da caixa.
private fun linhasDaCaixa(texto: TextoML): String {
    val linhas = texto.textBlocks.flatMap { it.lines }
    val unidades = linhas.filter { unidadeDose.matches(it.text.trim()) }
    return linhas.joinToString("\n") { linha ->
        val zona = linha.boundingBox
        if (zona == null || !numeroNoFim.containsMatchIn(linha.text)) return@joinToString linha.text
        val unidade = unidades.singleOrNull { candidata ->
            val caixa = candidata.boundingBox ?: return@singleOrNull false
            caixa.centerX() > zona.centerX() && caixa.left in (zona.right - zona.height())..(zona.right + zona.height()) &&
                caixa.centerY() in zona.top..(zona.bottom + zona.height() / 2)
        }
        if (unidade == null) linha.text else "${linha.text.trimEnd('.', ',')} ${unidade.text.trim()}"
    }
}

@Composable
fun ReverTextoCaixa(
    leitura: TextoCaixa,
    aviso: String?,
    onPesquisar: (TextoCaixa) -> Unit,
    onCancelar: () -> Unit
) {
    var numero by rememberSaveable(leitura.numero) { mutableStateOf(leitura.numero) }
    var nome by rememberSaveable(leitura.nome) { mutableStateOf(leitura.nome) }
    var dosagem by rememberSaveable(leitura.dosagem) { mutableStateOf(leitura.dosagem) }
    var forma by rememberSaveable(leitura.forma) { mutableStateOf(leitura.forma) }
    val numeroValido = numeroRegisto(numero) != null
    val nomeValido = nome.trim().length >= 3 && nome.any { it.isLetter() }
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Rever o texto da caixa") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Compare com a embalagem e corrija a leitura. Se indicar o NN, a pesquisa usa esse número.")
                aviso?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Campo("Número de registo (NN)", numero, "7 algarismos", numero.isNotEmpty() && !numeroValido,
                    KeyboardType.Number) { if (it.length <= 7 && it.all { c -> c in '0'..'9' }) numero = it }
                Campo("Nome do medicamento", nome, "Nome na caixa", false) { nome = it.take(100) }
                Campo("Dosagem", dosagem, "Dosagem na caixa", false) { dosagem = it.take(60) }
                Campo("Forma farmacêutica", forma, "Forma na caixa", false) { forma = it.take(80) }
            }
        },
        confirmButton = {
            TextButton(
                modifier = Modifier.heightIn(min = 48.dp),
                enabled = numeroValido || (numero.isEmpty() && nomeValido),
                onClick = { onPesquisar(TextoCaixa(numero, nome.trim(), dosagem.trim(), forma.trim())) }
            ) { Text("Pesquisar") }
        },
        dismissButton = {
            TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = onCancelar) { Text("Cancelar") }
        }
    )
}

@Composable
fun EscolherResultadoFoto(
    fichas: List<Medicamento>,
    onEscolher: (Medicamento) -> Unit,
    onVoltar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onVoltar,
        title = { Text("Escolher o medicamento") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Confirme o nome, a dosagem e a forma na caixa. Se tiver dúvidas, volte e indique o NN.")
                fichas.forEach { ficha ->
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        onClick = { onEscolher(ficha) }
                    ) {
                        Column(Modifier.fillMaxWidth()) {
                            Text(nomeComDosagem(ficha), style = MaterialTheme.typography.titleMedium)
                            listOfNotNull(ficha.forma, ficha.apresentacao, ficha.laboratorio)
                                .filter { it.isNotBlank() }.forEach { Text(it) }
                            Text(ficha.fonte ?: "Catálogo ULS+")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = onVoltar) { Text("Corrigir pesquisa") }
        }
    )
}
