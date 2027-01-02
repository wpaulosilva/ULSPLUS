package upca.example.healthsolutions.ulsplus.ui.cuidadores

import upca.example.healthsolutions.ulsplus.ui.components.letraGrande
import androidx.compose.foundation.layout.FlowRow
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.BuildConfig
import upca.example.healthsolutions.ulsplus.models.Cuidador
import upca.example.healthsolutions.ulsplus.models.EstadoCuidador
import upca.example.healthsolutions.ulsplus.ui.components.ligar
import upca.example.healthsolutions.ulsplus.ui.medicacao.Campo
import upca.example.healthsolutions.ulsplus.ui.medicacao.Chip
import upca.example.healthsolutions.ulsplus.ui.components.rememberSpeaker
import upca.example.healthsolutions.ulsplus.ui.seguranca.OuvirButton
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsRed
import upca.example.healthsolutions.ulsplus.ui.theme.UlsSafetyBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

@Composable
fun CuidadoresView(
    modifier: Modifier = Modifier
){
    val viewModel : CuidadoresViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    // ROADMAP M1.4: «Ouvir»
    val speaker = rememberSpeaker()

    LaunchedEffect(Unit) {
        viewModel.fetchCuidadores()
    }
    // «voltar» com o formulário aberto fecha só o formulário
    BackHandler(enabled = uiState.aAdicionar) {
        viewModel.abrirFormulario(false)
    }

    CuidadoresContent(
        modifier = modifier,
        uiState = uiState,
        onAdicionar = { viewModel.abrirFormulario(true) },
        onCancelar = { viewModel.abrirFormulario(false) },
        onNome = { viewModel.updateNome(it) },
        onNomeUtente = { viewModel.updateNomeUtente(it) },
        onTelefone = { viewModel.updateTelefone(it) },
        onGuardar = { viewModel.guardar() },
        onLigar = { ligar(context, it.telefone) },
        onOuvir = { speaker.speak(textoOuvirCuidadores(uiState.cuidadores, BuildConfig.AVISOS_CUIDADOR)) },
        onPedirApagar = { viewModel.pedirApagar(it) },
        onEditar = { viewModel.abrirEditar(it) },
        onApagar = { viewModel.apagar() }
    )
}

@Composable
fun CuidadoresContent(
    modifier: Modifier = Modifier,
    uiState : CuidadoresViewState = CuidadoresViewState(),
    onAdicionar: () -> Unit = {},
    onCancelar: () -> Unit = {},
    onNome: (String) -> Unit = {},
    onNomeUtente: (String) -> Unit = {},
    onTelefone: (String) -> Unit = {},
    onGuardar: () -> Unit = {},
    onLigar: (Cuidador) -> Unit = {},
    onOuvir: () -> Unit = {},
    onPedirApagar: (Cuidador?) -> Unit = {},
    onEditar: (Cuidador) -> Unit = {},
    onApagar: () -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UlsSafetyBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 7.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (uiState.aAdicionar) {
            Formulario(uiState, onNome, onTelefone, onGuardar, onCancelar, onNomeUtente)
            return@Column
        }

        Text(TEXTO_CUIDADORES,
            style = MaterialTheme.typography.bodyLarge,
            color = UlsTextSecondary
        )
        OuvirButton(onClick = onOuvir)

        if (uiState.cuidadores.isEmpty()) {
            Text("Ainda não adicionou nenhum cuidador.",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(20.dp))
                    .padding(20.dp)
            )
        }
        uiState.cuidadores.forEach { c ->
            CuidadorCard(cuidador = c, onLigar = { onLigar(c) }, onEditar = { onEditar(c) }, onApagar = { onPedirApagar(c) })
        }
        if (uiState.error != null) {
            Text(uiState.error, style = MaterialTheme.typography.bodyLarge, color = UlsRed)
        }

        Button(
            modifier = Modifier.fillMaxWidth().heightIn(min = 62.dp),
            shape = RoundedCornerShape(19.dp),
            colors = ButtonDefaults.buttonColors(containerColor = UlsGreen, contentColor = Color.White),
            onClick = onAdicionar
        ) {
            Icon(painter = painterResource(R.drawable.ic_heart), contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text("Adicionar cuidador", style = MaterialTheme.typography.titleLarge, color = Color.White)
        }

        Row(modifier = Modifier.padding(top = 4.dp)) {
            Icon(painter = painterResource(R.drawable.ic_shield_check), contentDescription = null,
                tint = UlsGreenDark, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(textoPrivacidadeCuidadores(BuildConfig.AVISOS_CUIDADOR),
                style = MaterialTheme.typography.bodyMedium,
                color = UlsTextSecondary
            )
        }
    }

    uiState.aApagar?.let { c ->
        AlertDialog(
            onDismissRequest = { onPedirApagar(null) },
            title = { Text("Apagar ${c.nome}?", style = MaterialTheme.typography.titleLarge) },
            text = { Text("O contacto sai da sua lista de cuidadores.", style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(onClick = onApagar) {
                    Text("Apagar", style = MaterialTheme.typography.titleMedium, color = UlsRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { onPedirApagar(null) }) {
                    Text("Cancelar", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
                }
            }
        )
    }
}

@Composable
fun CuidadorCard(
    cuidador : Cuidador,
    onLigar : () -> Unit,
    onEditar : () -> Unit = {},
    onApagar : () -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(22.dp))
            .border(2.dp, Color(0xFFE4ECE2), RoundedCornerShape(22.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(54.dp).background(Color(0xFFFFE5DE), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(painter = painterResource(R.drawable.ic_heart), contentDescription = null,
                    tint = Color(0xFFB8482D), modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(cuidador.nome,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp, fontWeight = FontWeight.Black))
                Text(cuidador.telefone, style = MaterialTheme.typography.bodyLarge, color = UlsTextSecondary)
                textoEstado(cuidador.estado)?.let {
                    Text(it, style = MaterialTheme.typography.bodyLarge, color = UlsGreenDark)
                }
            }
        }
        // com letra grande: «Ligar» numa linha e «Editar»/«Apagar» na seguinte
        FlowRow(
            modifier = Modifier.padding(top = 12.dp),
            maxItemsInEachRow = if (letraGrande()) 1 else Int.MAX_VALUE,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                modifier = Modifier.weight(1f).heightIn(min = 54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UlsGreen, contentColor = Color.White),
                onClick = onLigar
            ) {
                Icon(painter = painterResource(R.drawable.ic_phone), contentDescription = null, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ligar", style = MaterialTheme.typography.titleMedium, color = Color.White,
                    modifier = Modifier.semantics { contentDescription = "Ligar a ${cuidador.nome}, ${cuidador.telefone}" })
            }
            OutlinedButton(
                modifier = Modifier
                    .then(if (letraGrande()) Modifier.fillMaxWidth() else Modifier)
                    .heightIn(min = 54.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.dp, UlsGreen),
                contentPadding = PaddingValues(horizontal = 14.dp),
                onClick = onEditar
            ) {
                Text("Editar", style = MaterialTheme.typography.titleMedium, color = UlsGreen,
                    modifier = Modifier.semantics { contentDescription = "Editar ${cuidador.nome}" })
            }
            OutlinedButton(
                modifier = Modifier
                    .then(if (letraGrande()) Modifier.fillMaxWidth() else Modifier)
                    .heightIn(min = 54.dp),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 14.dp),
                border = BorderStroke(2.dp, UlsRed),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = UlsRed),
                onClick = onApagar
            ) {
                Text("Apagar", style = MaterialTheme.typography.titleMedium, color = UlsRed,
                    modifier = Modifier.semantics { contentDescription = "Apagar ${cuidador.nome}" })
            }
        }
    }
}

@Composable
fun Formulario(
    uiState : CuidadoresViewState,
    onNome : (String) -> Unit,
    onTelefone : (String) -> Unit,
    onGuardar : () -> Unit,
    onCancelar : () -> Unit,
    onNomeUtente : (String) -> Unit = {}
){
    Text(if (uiState.aEditar != null) "Editar cuidador" else "Adicionar cuidador",
        style = MaterialTheme.typography.headlineMedium)

    // ROADMAP M8.1: no primeiro cuidador, o nome do utente (se ainda não o escreveu no perfil)
    if (uiState.pedirNomeUtente) {
        Column {
            Text("O cuidador tem de saber de quem é o aviso. O nome fica no seu perfil.",
                style = MaterialTheme.typography.bodyLarge, color = UlsTextSecondary,
                modifier = Modifier.padding(bottom = 8.dp))
            Campo(rotulo = "O seu nome", valor = uiState.nomeUtente, exemplo = "Ex.: Ana Silva",
                erro = uiState.erros.nomeUtente != null, onValor = onNomeUtente)
            Erro(uiState.erros.nomeUtente)
        }
    }

    Column {
        Campo(rotulo = "Nome", valor = uiState.nome, exemplo = "Ex.: Maria (filha)",
            erro = uiState.erros.nome != null, onValor = onNome)
        Erro(uiState.erros.nome)
    }
    Column {
        Campo(rotulo = "Número de telemóvel", valor = uiState.telefone, exemplo = "Ex.: 912 345 678",
            erro = uiState.erros.telefone != null, teclado = KeyboardType.Phone, onValor = onTelefone)
        Erro(uiState.erros.telefone)
    }


    Button(
        modifier = Modifier.fillMaxWidth().heightIn(min = 62.dp),
        shape = RoundedCornerShape(19.dp),
        colors = ButtonDefaults.buttonColors(containerColor = UlsGreen, contentColor = Color.White),
        onClick = onGuardar
    ) {
        Icon(painter = painterResource(R.drawable.ic_check), contentDescription = null, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text("Guardar", style = MaterialTheme.typography.titleLarge, color = Color.White)
    }
    TextButton(modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), onClick = onCancelar) {
        Text("Cancelar", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
    }
}

@Composable
private fun Erro(texto : String?){
    if (texto == null) return
    Text(texto,
        style = MaterialTheme.typography.titleMedium,
        color = UlsRed,
        modifier = Modifier.padding(top = 6.dp).semantics { liveRegion = LiveRegionMode.Polite }
    )
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun CuidadoresViewPreview(){
    ULSPLUSTheme {
        CuidadoresContent(uiState = CuidadoresViewState(cuidadores = listOf(
            Cuidador("1", "Maria", "912 345 678", EstadoCuidador.ativo),
            Cuidador("2", "João", "963 000 111", EstadoCuidador.parou)
        )))
    }
}
