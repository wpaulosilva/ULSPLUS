package upca.example.healthsolutions.ulsplus.ui.medicacao

import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.FlowRow
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import com.google.mlkit.common.MlKitException
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import upca.example.healthsolutions.ulsplus.ui.components.rememberTemInternet
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.ui.components.MyLinkRow
import upca.example.healthsolutions.ulsplus.ui.components.rememberSpeaker
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsInputBorder
import upca.example.healthsolutions.ulsplus.ui.theme.UlsPlaceholder
import upca.example.healthsolutions.ulsplus.ui.theme.UlsRed
import upca.example.healthsolutions.ulsplus.ui.theme.UlsSafetyBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsText
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

private val Linha = Color(0xFFD7E7DF)
private val VerdeClaro = Color(0xFFDFF3E6)
private val BordaChip = Color(0xFFC7DDD1)

@Composable
fun MedicamentoFormView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    medicacaoId : String,
    medicamentoEscolhido : String? = null,
    onMedicamentoRecebido : () -> Unit = {}
){
    val viewModel : MedicamentoFormViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val speaker = rememberSpeaker()
    val fotografar = rememberFotografarCaixa(viewModel::lerFoto) { viewModel.erroLeitura() }
    val ligado = rememberTemInternet()
    LaunchedEffect(ligado) {
        if (ligado) viewModel.repetirConsultaPendente()
    }

    LaunchedEffect(medicacaoId) {
        viewModel.abrir(medicacaoId)
    }
    // ROADMAP M4.3: veio de «Escolher da lista»
    LaunchedEffect(medicamentoEscolhido) {
        medicamentoEscolhido?.let {
            viewModel.escolhidoDaLista(it)
            onMedicamentoRecebido()
        }
    }
    LaunchedEffect(uiState.terminado) {
        if (uiState.terminado) navController.popBackStack()
    }

    // relógio do Android, em formato de 24 horas
    fun escolherHora(atual : String, depois : (String) -> Unit){
        val (h, m) = atual.split(":").map { it.toInt() }
        TimePickerDialog(context, { _, hh, mm -> depois(hora(hh, mm)) }, h, m, true).show()
    }

    // ROADMAP M5.1: calendário do Android para o último dia do tratamento (a partir de hoje)
    fun escolherFim(){
        val c = java.util.Calendar.getInstance().apply { uiState.fim?.let { time = it } }
        DatePickerDialog(context, { _, a, m, d ->
            viewModel.escolherFim(java.util.Calendar.getInstance().apply { set(a, m, d, 12, 0, 0) }.time)
        }, c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH), c.get(java.util.Calendar.DAY_OF_MONTH)).apply {
            datePicker.minDate = System.currentTimeMillis() - 1000
        }.show()
    }

    // ROADMAP M4.4: o leitor da Google abre a câmara e devolve o texto do código DataMatrix
    fun lerCaixa(){
        val opcoes = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_DATA_MATRIX, Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A, Barcode.FORMAT_ITF)
            .enableAutoZoom()   // o quadrado da caixa é muito pequeno
            .build()
        GmsBarcodeScanning.getClient(context, opcoes).startScan()
            .addOnSuccessListener {
                val codigo = if (it.format == Barcode.FORMAT_DATA_MATRIX) it.rawValue else codigoBarras(it.rawValue)
                viewModel.codigoLido(codigo)
            }
            // fechar o leitor sem ler nada não é erro (no X dá «cancelado»; com o botão Voltar dá INTERNAL)
            .addOnFailureListener { e ->
                val codigo = (e as? MlKitException)?.errorCode
                when (codigo) {
                    MlKitException.CANCELLED, MlKitException.CODE_SCANNER_CANCELLED, MlKitException.INTERNAL,
                    MlKitException.CODE_SCANNER_TASK_IN_PROGRESS -> {}   // o último: tocou duas vezes no botão
                    MlKitException.CODE_SCANNER_CAMERA_PERMISSION_NOT_GRANTED -> viewModel.erroLeitura(semAutorizacao = true)
                    else -> viewModel.erroLeitura()
                }
            }
    }

    if (uiState.candidatos.isNotEmpty()) {
        EscolherResultadoFoto(uiState.candidatos, viewModel::escolherFoto, viewModel::corrigirPesquisaFoto)
    } else if (!uiState.aConsultar) {
        uiState.textoFoto?.let {
            ReverTextoCaixa(it, uiState.avisoLeitura, viewModel::pesquisarFoto, viewModel::cancelarFoto)
        }
    }

    MedicamentoFormContent(
        modifier = modifier,
        uiState = uiState,
        onLerCaixa = { lerCaixa() },
        onFotografar = fotografar,
        onPesquisarNumero = viewModel::pesquisarNumero,
        onTirarCodigo = { viewModel.esquecerCodigo() },
        onEscolherDaLista = { navController.navigate(Screen.Medicamentos.route) },
        onVerFicha = { navController.navigate(Screen.MedicamentoDetail.route.replace("{codigo}", Uri.encode(it))) },
        onNome = { viewModel.updateNome(it) },
        onDose = { viewModel.updateDose(it) },
        onFrequencia = { viewModel.escolherFrequencia(it) },
        onMudarHora = { i -> escolherHora(uiState.horarios[i]) { viewModel.mudarHora(i, it) } },
        onJuntarHora = { escolherHora("22:00") { viewModel.juntarHora(it) } },
        onTirarHora = { viewModel.tirarHora(it) },
        onDia = { viewModel.trocarDia(it) },
        onSempre = { viewModel.escolherFim(null) },
        onEscolherFim = { escolherFim() },
        onPausa = { viewModel.escolherPausa(it) },
        onGuardar = { viewModel.guardar() },
        onGuardarRepetido = { viewModel.guardar(mesmoRepetido = true) },
        onFecharRepetido = { viewModel.fecharAvisoRepetido() },
        onOuvirAviso = { speaker.speak(it) },
        onPedirApagar = { viewModel.pedirApagar(it) },
        onApagar = { viewModel.apagar() }
    )
}

@Composable
fun MedicamentoFormContent(
    modifier: Modifier = Modifier,
    uiState : MedicamentoFormViewState = MedicamentoFormViewState(),
    onLerCaixa: () -> Unit = {},
    onFotografar: () -> Unit = {},
    onPesquisarNumero: (String) -> Unit = {},
    onTirarCodigo: () -> Unit = {},
    onEscolherDaLista: () -> Unit = {},
    onVerFicha: (String) -> Unit = {},
    onNome: (String) -> Unit = {},
    onDose: (String) -> Unit = {},
    onFrequencia: (Int) -> Unit = {},
    onMudarHora: (Int) -> Unit = {},
    onJuntarHora: () -> Unit = {},
    onTirarHora: (Int) -> Unit = {},
    onDia: (Int) -> Unit = {},
    onSempre: () -> Unit = {},
    onEscolherFim: () -> Unit = {},
    onPausa: (Boolean) -> Unit = {},
    onGuardar: () -> Unit = {},
    onGuardarRepetido: () -> Unit = {},
    onFecharRepetido: () -> Unit = {},
    onOuvirAviso: (String) -> Unit = {},
    onPedirApagar: (Boolean) -> Unit = {},
    onApagar: () -> Unit = {}
){
    var confirmarCaixa by remember(uiState.ficha) { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UlsSafetyBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 28.dp)
    ) {
        LerCaixa(uiState = uiState, onLer = onLerCaixa, onTirar = onTirarCodigo, onVerFicha = onVerFicha,
            onPesquisarNumero = onPesquisarNumero, onFotografar = onFotografar)
        if (uiState.codigo == null && uiState.ficha == null) {
            MyLinkRow(
                modifier = Modifier.padding(top = 14.dp),
                titulo = "Escolher da lista",
                subtitulo = "Procurar pelo nome",
                icon = R.drawable.ic_search,
                onClick = onEscolherDaLista
            )
        }
        Spacer(modifier = Modifier.size(18.dp))
        Campo(
            rotulo = "Nome do medicamento",
            valor = uiState.nome,
            exemplo = "Ex.: Ben-u-ron 1 g",
            erro = uiState.error == ERRO_SEM_NOME,
            onValor = onNome
        )
        if (uiState.substanciaPorVerificar) {
            Text(AVISO_SUBSTANCIA_POR_VERIFICAR,
                style = MaterialTheme.typography.bodyLarge,
                color = UlsTextSecondary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        Spacer(modifier = Modifier.size(14.dp))
        Campo(
            rotulo = "Dose",
            valor = uiState.dose,
            exemplo = "Ex.: 1 comprimido com a refeição",
            erro = false,
            onValor = onDose
        )

        // «Quando toma?» (no Figma: med-schedule-card)
        Column(
            modifier = Modifier
                .padding(top = 18.dp)
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(23.dp))
                .padding(18.dp)
        ) {
            Text("Quando toma?", style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp))
            Spacer(modifier = Modifier.size(14.dp))

            val escolhida = if (uiState.seNecessario) 0 else uiState.horarios.size
            listOf(listOf(1 to "1 vez", 2 to "2 vezes"), listOf(3 to "3 vezes", 0 to "Só se precisar")).forEach { linha ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                    linha.forEach { (vezes, texto) ->
                        Chip(texto = texto, ativo = escolhida == vezes, modifier = Modifier.weight(1f)) { onFrequencia(vezes) }
                    }
                }
            }

            if (!uiState.seNecessario) {
                uiState.horarios.forEachIndexed { i, h ->
                    HorizontalDivider(color = Linha)
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 68.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(40.dp).background(VerdeClaro, CircleShape), contentAlignment = Alignment.Center) {
                            Icon(painter = painterResource(R.drawable.ic_clock), contentDescription = null,
                                tint = UlsGreen, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(h,
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
                            color = UlsGreenDark,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            modifier = Modifier.heightIn(min = 48.dp),
                            shape = RoundedCornerShape(13.dp),
                            border = BorderStroke(2.dp, UlsGreen),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = UlsGreenDark),
                            onClick = { onMudarHora(i) }
                        ) {
                            Text("Mudar hora", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark,
                                modifier = Modifier.semantics { contentDescription = "Mudar a hora das $h" })
                        }
                        if (uiState.horarios.size > 1) {
                            Box(
                                modifier = Modifier
                                    .padding(start = 4.dp)
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button) { onTirarHora(i) }
                                    .semantics { contentDescription = "Tirar a hora das $h" },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(painter = painterResource(R.drawable.ic_close), contentDescription = null,
                                    tint = UlsTextSecondary, modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                }
                HorizontalDivider(color = Linha)
                TextButton(
                    modifier = Modifier.heightIn(min = 52.dp),
                    onClick = onJuntarHora
                ) {
                    Icon(painter = painterResource(R.drawable.ic_plus), contentDescription = null,
                        tint = UlsGreenDark, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Adicionar hora", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
                }

                HorizontalDivider(color = Linha)
                Text("Em que dias?",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 12.dp, bottom = 10.dp)
                )
                // botões de pelo menos 72x52 dp: 4 numa linha e 3 na seguinte
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ABREV_DIAS.forEachIndexed { i, letra ->
                        val ativo = uiState.dias[i]
                        Box(
                            modifier = Modifier
                                .widthIn(min = 72.dp)
                                .heightIn(min = 52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (ativo) VerdeClaro else Color.White)
                                .border(2.dp, if (ativo) UlsGreen else BordaChip, RoundedCornerShape(16.dp))
                                .clickable(role = Role.Checkbox) { onDia(i) }
                                .semantics(mergeDescendants = true) {
                                    contentDescription = NOMES_DIAS[i]
                                    stateDescription = if (ativo) "selecionado" else "não selecionado"
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(letra,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = if (ativo) UlsGreenDark else UlsTextSecondary
                            )
                        }
                    }
                }
                Text(textoDias(uiState.dias),
                    style = MaterialTheme.typography.bodyMedium,
                    color = UlsTextSecondary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            } else {
                Text("Não marcamos lembretes. Tome só quando precisar e respeite o intervalo indicado pelo médico ou farmacêutico.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = UlsTextSecondary,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }

        // ROADMAP M5.1: «Durante quanto tempo?» (início/fim do tratamento) e pausa
        Column(
            modifier = Modifier
                .padding(top = 18.dp)
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(23.dp))
                .padding(18.dp)
        ) {
            Text("Durante quanto tempo?", style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp))
            Spacer(modifier = Modifier.size(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip(texto = "Sempre", ativo = uiState.fim == null, modifier = Modifier.weight(1f), onClick = onSempre)
                Chip(texto = "Até um dia", ativo = uiState.fim != null, modifier = Modifier.weight(1f), onClick = onEscolherFim)
            }
            Text(uiState.fim?.let { "Último dia: ${textoData(it)}" } ?: "Sem data para acabar",
                style = MaterialTheme.typography.bodyMedium,
                color = if (uiState.error == ERRO_FIM_PASSOU) UlsRed else UlsTextSecondary,
                modifier = Modifier.padding(top = 8.dp)
            )
            if (uiState.fim != null) {
                TextButton(onClick = onEscolherFim) {
                    Text("Mudar a data", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
                }
            }

            if (uiState.editar) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = BordaChip)
                Text("Está a tomar?", style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip(texto = "Sim", ativo = !uiState.suspensa, modifier = Modifier.weight(1f)) { onPausa(false) }
                    Chip(texto = "Em pausa", ativo = uiState.suspensa, modifier = Modifier.weight(1f)) { onPausa(true) }
                }
                if (uiState.suspensa) {
                    Text("Fica na lista, mas sem lembretes. Só pare um medicamento se o médico ou o farmacêutico disser.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = UlsTextSecondary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        if (uiState.error != null) {
            Text(uiState.error,
                style = MaterialTheme.typography.titleMedium,
                color = UlsRed,
                modifier = Modifier
                    .padding(top = 14.dp)
                    .fillMaxWidth()
                    .background(Color(0xFFFBE5E1), RoundedCornerShape(15.dp))
                    .padding(14.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
        }

        Button(
            modifier = Modifier
                .padding(top = 18.dp)
                .fillMaxWidth()
                .heightIn(min = 62.dp),
            enabled = !uiState.isLoading && !uiState.aConsultar,
            shape = RoundedCornerShape(19.dp),
            colors = ButtonDefaults.buttonColors(containerColor = UlsGreen, contentColor = Color.White),
            onClick = {
                if (uiState.ficha != null) confirmarCaixa = true else onGuardar()
            }
        ) {
            Icon(painter = painterResource(R.drawable.ic_check), contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text("Guardar", style = MaterialTheme.typography.titleLarge, color = Color.White)
        }

        if (uiState.editar) {
            OutlinedButton(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth()
                    .heightIn(min = 60.dp),
                shape = RoundedCornerShape(19.dp),
                border = BorderStroke(2.dp, UlsRed),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = UlsRed),
                onClick = { onPedirApagar(true) }
            ) {
                Text("Apagar medicamento", style = MaterialTheme.typography.titleLarge, color = UlsRed)
            }
        }

        Text("Siga sempre as indicações do seu médico ou farmacêutico.",
            style = MaterialTheme.typography.bodyMedium,
            color = UlsTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp).fillMaxWidth()
        )
    }

    if (confirmarCaixa) {
        AlertDialog(
            onDismissRequest = { confirmarCaixa = false },
            title = { Text("É este o medicamento da caixa?") },
            text = {
                Text(listOfNotNull(uiState.nome, uiState.ficha?.forma, uiState.caixa?.nacional?.let { "NN $it" })
                    .filter { it.isNotBlank() }.joinToString("\n"), style = MaterialTheme.typography.bodyLarge)
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmarCaixa = false
                    onGuardar()
                }) { Text("Confirmar", style = MaterialTheme.typography.titleMedium) }
            },
            dismissButton = {
                TextButton(onClick = { confirmarCaixa = false }) { Text("Voltar", style = MaterialTheme.typography.titleMedium) }
            }
        )
    }

    if (uiState.mesmaSubstancia && uiState.avisoRepetido != null) {
        AvisoSubstanciaDialog(
            texto = uiState.avisoRepetido,
            onOuvir = onOuvirAviso,
            onCancelar = onFecharRepetido,
            onContinuar = onGuardarRepetido
        )
    } else uiState.avisoRepetido?.let { aviso ->
        AlertDialog(
            onDismissRequest = onFecharRepetido,
            title = { Text("Este medicamento já está na lista", style = MaterialTheme.typography.titleLarge) },
            text = { Text(aviso, style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(onClick = onFecharRepetido) {
                    Text("Voltar", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
                }
            },
            dismissButton = {
                TextButton(onClick = onGuardarRepetido) {
                    Text("Guardar mesmo assim", style = MaterialTheme.typography.titleMedium, color = UlsRed)
                }
            }
        )
    }

    if (uiState.confirmarApagar) {
        AlertDialog(
            onDismissRequest = { onPedirApagar(false) },
            title = { Text("Apagar este medicamento?", style = MaterialTheme.typography.titleLarge) },
            text = { Text("Deixa de receber lembretes de ${uiState.nome.ifBlank { "este medicamento" }}. As tomas já registadas ficam no histórico.",
                style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(onClick = onApagar) {
                    Text("Apagar", style = MaterialTheme.typography.titleMedium, color = UlsRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { onPedirApagar(false) }) {
                    Text("Cancelar", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
                }
            }
        )
    }
}

@Composable
fun Campo(
    rotulo : String,
    valor : String,
    exemplo : String,
    erro : Boolean,
    teclado : KeyboardType = KeyboardType.Text,
    onValor : (String) -> Unit
){
    Text(rotulo, style = MaterialTheme.typography.titleMedium)
    BasicTextField(
        value = valor,
        onValueChange = onValor,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = UlsText, fontSize = 19.sp),
        cursorBrush = SolidColor(UlsGreen),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, keyboardType = teclado),
        modifier = Modifier
            .padding(top = 8.dp)
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .background(Color.White, RoundedCornerShape(18.dp))
            .border(3.dp, if (erro) UlsRed else UlsInputBorder, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .semantics { contentDescription = rotulo },
        decorationBox = { inner ->
            if (valor.isEmpty()) {
                Text(exemplo, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 19.sp), color = UlsPlaceholder)
            }
            inner()
        }
    )
}

@Composable
fun Chip(
    texto : String,
    ativo : Boolean,
    modifier : Modifier = Modifier,
    onClick : () -> Unit
){
    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (ativo) UlsGreen else Color.White)
            .border(2.dp, if (ativo) UlsGreen else BordaChip, RoundedCornerShape(999.dp))
            .clickable(role = Role.RadioButton) { onClick() }
            .semantics { selected = ativo }
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(texto,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            color = if (ativo) Color.White else Color(0xFF304B43),
            textAlign = TextAlign.Center
        )
    }
}

// ROADMAP M4.4/M4.5: «Ler o código da caixa» e o resultado da leitura
@Composable
fun LerCaixa(
    uiState : MedicamentoFormViewState,
    onLer : () -> Unit,
    onTirar : () -> Unit,
    onVerFicha : (String) -> Unit = {},
    onPesquisarNumero : (String) -> Unit = {},
    onFotografar : () -> Unit = {}
){
    val caixa = uiState.caixa
    var pedirNumero by rememberSaveable { mutableStateOf(false) }
    if (pedirNumero) {
        var numero by rememberSaveable { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { pedirNumero = false },
            title = { Text("Número de registo (NN)") },
            text = {
                Column {
                    Campo("Número de registo", numero, "7 algarismos", false, KeyboardType.Number) {
                        if (it.length <= 7 && it.all { c -> c in '0'..'9' }) numero = it
                    }
                }
            },
            confirmButton = {
                TextButton(
                    modifier = Modifier.heightIn(min = 48.dp),
                    enabled = numeroRegisto(numero) != null,
                    onClick = {
                        pedirNumero = false
                        onPesquisarNumero(numero)
                    }
                ) { Text("Pesquisar") }
            },
            dismissButton = {
                TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = { pedirNumero = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
    if (!uiState.aConsultar && (uiState.codigo == null || caixa != null && uiState.noCatalogo != true)) {
        TextButton(modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), onClick = { pedirNumero = true }) {
            Text("Escrever o número de registo (NN)", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
        }
    }
    if (caixa == null && uiState.codigo == null && uiState.ficha == null) {
        OutlinedButton(
            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(2.dp, UlsGreen),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = UlsGreenDark),
            enabled = !uiState.aConsultar,
            onClick = onLer
        ) {
            Icon(painter = painterResource(R.drawable.ic_scan), contentDescription = null, modifier = Modifier.size(26.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text("Ler o código da caixa", style = MaterialTheme.typography.titleLarge, color = UlsGreenDark)
        }
        OutlinedButton(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).heightIn(min = 60.dp),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(2.dp, UlsGreen),
            enabled = !uiState.aConsultar,
            onClick = onFotografar
        ) {
            Text("Fotografar a caixa", style = MaterialTheme.typography.titleLarge, color = UlsGreenDark)
        }
        val instrucao = when {
            uiState.aConsultar && uiState.textoFoto != null -> "A procurar no Infomed…"
            uiState.aConsultar -> "A ler o texto da caixa…"
            else -> "Fotografe a frente da caixa com o nome e a dosagem bem visíveis."
        }
        Text(instrucao,
            style = MaterialTheme.typography.bodyMedium,
            color = UlsTextSecondary,
            modifier = Modifier.padding(top = 8.dp).semantics { liveRegion = LiveRegionMode.Polite }
        )
        uiState.avisoLeitura?.let { AvisoLeitura(it) }
        return
    }
    val daLista = caixa == null && uiState.noCatalogo == true && uiState.ficha == null
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(20.dp))
            .padding(16.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(painter = painterResource(if (daLista) R.drawable.ic_pill else R.drawable.ic_scan), contentDescription = null,
                tint = UlsGreenDark, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            val titulo = when {
                daLista -> "Escolhido da lista"
                caixa == null && uiState.ficha != null -> "Texto da caixa"
                else -> "Código da caixa"
            }
            Text(titulo, style = MaterialTheme.typography.titleLarge)
        }
        caixa?.nacional?.let { Text("NN $it", style = MaterialTheme.typography.bodyLarge) }
        val estado = when (uiState.noCatalogo) {
            null -> when {
                uiState.avisoLeitura != null -> "Ainda não verificado"
                uiState.aConsultar && caixa?.nacional != null -> "A consultar o Infomed…"
                uiState.aConsultar -> "A procurar na lista de medicamentos…"
                caixa == null -> "Guardado com este medicamento."
                else -> "A procurar na lista de medicamentos…"
            }
            true -> "Confirme o medicamento na caixa antes de guardar."
            false -> "Ainda não está na lista de medicamentos da ULS+. Escreva o nome que vem na caixa."
        }
        Text(estado, style = MaterialTheme.typography.bodyLarge)
        uiState.ficha?.let { ficha ->
            Text(uiState.nome, style = MaterialTheme.typography.titleMedium)
            ficha.forma?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
            if (ficha.substanciasAtivas.isNotEmpty()) {
                Text(ficha.substanciasAtivas.joinToString(" + "), style = MaterialTheme.typography.bodyLarge)
            }
            Text(ficha.fonte ?: "Catálogo ULS+", style = MaterialTheme.typography.bodyMedium, color = UlsTextSecondary)
        }
        caixa?.lote?.let { Text("Lote: $it", style = MaterialTheme.typography.bodyMedium, color = UlsTextSecondary) }
        textoValidade(caixa?.validade)?.let {
            Text("Validade: $it", style = MaterialTheme.typography.bodyMedium, color = UlsTextSecondary)
        }
        if (validadePassou(caixa?.validade)) {
            Text("Atenção: a validade desta caixa já passou. Fale com o seu farmacêutico antes de a tomar.",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFB83932),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFBE5E1), RoundedCornerShape(12.dp))
                    .padding(10.dp)
            )
        }
        uiState.avisoLeitura?.let { AvisoLeitura(it) }
        // ROADMAP M4.3: a ficha com «para que serve» e os cuidados
        if (uiState.codigo != null && !uiState.aConsultar && !uiState.doInfomed &&
            uiState.avisoLeitura == null && uiState.noCatalogo != false &&
            (caixa == null || uiState.noCatalogo == true)) {
            TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = { onVerFicha(uiState.codigo) }) {
                Text("Ver para que serve", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
            }
        }
        if (caixa != null && uiState.noCatalogo != true && !uiState.aConsultar) {
            TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = onFotografar) {
                Text("Fotografar a caixa", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = onLer) {
                Text(if (daLista) "Ler a caixa" else "Ler outra vez", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
            }
            TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = onTirar) {
                Text(if (caixa == null) "Tirar" else "Tirar o código", style = MaterialTheme.typography.titleMedium, color = UlsTextSecondary)
            }
        }
    }
}

@Composable
private fun AvisoLeitura(
    texto : String
){
    Text(texto,
        style = MaterialTheme.typography.bodyLarge,
        color = Color(0xFFB83932),
        modifier = Modifier
            .padding(top = 10.dp)
            .fillMaxWidth()
            .background(Color(0xFFFBE5E1), RoundedCornerShape(14.dp))
            .padding(12.dp)
            .semantics { liveRegion = LiveRegionMode.Polite }
    )
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun MedicamentoFormViewPreview(){
    ULSPLUSTheme {
        MedicamentoFormContent(uiState = MedicamentoFormViewState(id = "1", nome = "Medicamento A"))
    }
}
