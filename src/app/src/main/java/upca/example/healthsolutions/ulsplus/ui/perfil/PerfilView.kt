package upca.example.healthsolutions.ulsplus.ui.perfil

import upca.example.healthsolutions.ulsplus.models.PontosDoUtente
import upca.example.healthsolutions.ulsplus.ui.pontos.textoPontos
import upca.example.healthsolutions.ulsplus.ui.pontos.nivelDe
import upca.example.healthsolutions.ulsplus.ui.pontos.PontosViewModel
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import upca.example.healthsolutions.ulsplus.ui.medicacao.textoPontualidade
import upca.example.healthsolutions.ulsplus.ui.medicacao.lerPontualidade
import upca.example.healthsolutions.ulsplus.ui.medicacao.ResumoPontualidade
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import upca.example.healthsolutions.ulsplus.ui.components.MyTextField
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.ui.components.MyLinkRow
import upca.example.healthsolutions.ulsplus.ui.components.rememberSpeaker
import upca.example.healthsolutions.ulsplus.ui.seguranca.OuvirButton
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsCardBorder
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenAvatar
import upca.example.healthsolutions.ulsplus.ui.theme.UlsRed
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

@Composable
fun PerfilView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
){
    val viewModel : PerfilViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchPerfil()
    }

    // depois de sair, volta ao ecrã inicial e apaga o histórico (não se pode voltar atrás)
    LaunchedEffect(uiState.saiu) {
        if (uiState.saiu) {
            navController.navigate(Screen.Welcome.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    // ROADMAP M6.3: lido quando o ecrã abre (fica só neste telemóvel)
    val context = LocalContext.current
    val pontualidade = remember { lerPontualidade(context) }

    // ROADMAP M7.2: saldo de pontos
    val pontosViewModel : PontosViewModel = hiltViewModel()
    val pontosState by pontosViewModel.uiState.collectAsState()
    LaunchedEffect(Unit) { pontosViewModel.fetchPontos() }

    // ROADMAP M1.4: «Ouvir»
    val speaker = rememberSpeaker()

    PerfilContent(
        modifier = modifier,
        uiState = uiState,
        pontualidade = pontualidade,
        pontos = pontosState.pontos,
        onOuvir = { speaker.speak(textoOuvirPerfil(uiState.prazoConfirmacao, textoPontualidade(pontualidade))) },
        onOuvirApagar = { speaker.speak("Apagar a sua conta? $TEXTO_APAGAR_CONTA") },
        onPontos = { navController.navigate(Screen.Pontos.route) },
        onLicencas = { navController.navigate(Screen.Licencas.route) },
        onContactos = { navController.navigate(Screen.Contactos.route) },
        onCuidadores = { navController.navigate(Screen.Cuidadores.route) },
        onSair = { viewModel.pedirSair() },
        onConfirmarSair = { viewModel.sair() },
        onCancelarSair = { viewModel.cancelarSair() },
        onPedirApagar = { viewModel.pedirApagar(it) },
        onEditar = { viewModel.abrirEditar(it) },
        onNomeEditar = { viewModel.updateNomeEditar(it) },
        onPrazo = { viewModel.escolherPrazo(it) },
        onGuardarPerfil = { viewModel.guardarPerfil() },
        onPalavraPasse = { viewModel.updatePalavraPasse(it) },
        onApagar = { viewModel.apagarConta() }
    )
}

@Composable
fun PerfilContent(
    modifier: Modifier = Modifier,
    uiState : PerfilViewState = PerfilViewState(),
    pontualidade : ResumoPontualidade = ResumoPontualidade(),
    pontos : PontosDoUtente = PontosDoUtente(),
    onOuvir: () -> Unit = {},
    onOuvirApagar: () -> Unit = {},
    onPontos: () -> Unit = {},
    onLicencas: () -> Unit = {},
    onContactos: () -> Unit = {},
    onCuidadores: () -> Unit = {},
    onSair: () -> Unit = {},
    onConfirmarSair: () -> Unit = {},
    onCancelarSair: () -> Unit = {},
    onPedirApagar: (Boolean) -> Unit = {},
    onEditar: (Boolean) -> Unit = {},
    onNomeEditar: (String) -> Unit = {},
    onPrazo: (Long) -> Unit = {},
    onGuardarPerfil: () -> Unit = {},
    onPalavraPasse: (String) -> Unit = {},
    onApagar: () -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 7.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ){
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(22.dp))
                .border(2.dp, UlsCardBorder, RoundedCornerShape(22.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(UlsGreenAvatar, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_avatar),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(52.dp)
                )
            }
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = UlsGreen,
                    modifier = Modifier
                        .padding(top = 14.dp)
                        .size(32.dp)
                )
            } else {
                Text(uiState.nome?.takeIf { it.isNotBlank() } ?: "Utente",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
            uiState.error?.let {
                Text(it,
                    style = MaterialTheme.typography.bodyLarge,
                    color = UlsRed,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            if (!uiState.isLoading && uiState.error == null) {
                Text("Confirmar a toma: até ${textoPrazo(uiState.prazoConfirmacao)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = UlsTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp)
                )
                TextButton(
                    modifier = Modifier.heightIn(min = 48.dp),
                    onClick = { onEditar(true) }
                ) {
                    Text("Editar os meus dados", style = MaterialTheme.typography.titleMedium, color = UlsGreen)
                }
            }
        }

        OuvirButton(onClick = onOuvir)

        // ROADMAP M7.2 / M7.3
        MyLinkRow(
            modifier = Modifier.padding(bottom = 12.dp),
            titulo = "Os meus pontos",
            subtitulo = "${textoPontos(pontos.saldo)} · nível ${nivelDe(pontos.acumulados).numero} · medalhas e descontos",
            icon = R.drawable.ic_star,
            onClick = onPontos
        )
        MyLinkRow(
            titulo = "Contactos úteis",
            subtitulo = "112, SNS 24, ULSBE e Gabinete do Cidadão",
            icon = R.drawable.ic_phone,
            onClick = onContactos
        )
        MyLinkRow(
            modifier = Modifier.padding(top = 12.dp),
            titulo = "Os meus cuidadores",
            subtitulo = "Pessoas que o ajudam",
            icon = R.drawable.ic_heart,
            onClick = onCuidadores
        )

        // ROADMAP M6.3: medição dos lembretes neste telemóvel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(22.dp))
                .border(2.dp, UlsCardBorder, RoundedCornerShape(22.dp))
                .padding(16.dp)
        ) {
            Text("Os lembretes estão a tocar a horas?", style = MaterialTheme.typography.titleMedium)
            Text(textoPontualidade(pontualidade),
                style = MaterialTheme.typography.bodyMedium,
                color = UlsTextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // ROADMAP M10.3
        MyLinkRow(
            titulo = "Licenças",
            subtitulo = "Programas e letra usados na app",
            onClick = onLicencas
        )

        OutlinedButton(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(2.dp, UlsRed),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = UlsRed
            ),
            onClick = onSair
        ) {
            Text("Sair da conta",
                style = MaterialTheme.typography.titleLarge,
                color = UlsRed
            )
        }

        // UC27 / ROADMAP M10.2: menos destacado que «Sair», para não se carregar sem querer
        TextButton(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            onClick = { onPedirApagar(true) }
        ) {
            Text("Apagar a minha conta",
                style = MaterialTheme.typography.titleMedium,
                color = UlsTextSecondary
            )
        }
    }

    if (uiState.editar) {
        AlertDialog(
            onDismissRequest = { onEditar(false) },
            title = { Text("Os meus dados", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    MyTextField(
                        label = "Nome",
                        value = uiState.nomeEditar,
                        placeholder = "O seu nome",
                        onValueChange = onNomeEditar,
                        imeAction = ImeAction.Done,
                        onImeAction = onGuardarPerfil
                    )
                    Text("Tempo para confirmar a toma", style = MaterialTheme.typography.titleMedium)
                    PRAZOS_CONFIRMACAO.forEach { (minutos, texto) ->
                        val ativo = uiState.prazoEditar == minutos
                        OutlinedButton(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .semantics { selected = ativo },
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(2.dp, if (ativo) UlsGreen else UlsCardBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (ativo) UlsGreen else Color.White,
                                contentColor = if (ativo) Color.White else UlsGreen
                            ),
                            onClick = { onPrazo(minutos) }
                        ) {
                            Text(texto, style = MaterialTheme.typography.titleMedium,
                                color = if (ativo) Color.White else UlsGreen)
                        }
                    }
                    Text("Depois deste tempo, uma toma sem «Tomei» fica «não confirmada» no histórico.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = UlsTextSecondary)
                    uiState.erroEditar?.let {
                        Text(it,
                            style = MaterialTheme.typography.bodyLarge,
                            color = UlsRed,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onGuardarPerfil) {
                    Text("Guardar", style = MaterialTheme.typography.titleMedium, color = UlsGreen)
                }
            },
            dismissButton = {
                TextButton(onClick = { onEditar(false) }) {
                    Text("Cancelar", style = MaterialTheme.typography.titleMedium, color = UlsTextSecondary)
                }
            }
        )
    }

    if (uiState.confirmarApagar) {
        var verPalavraPasse by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { onPedirApagar(false) },
            title = { Text("Apagar a sua conta?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(TEXTO_APAGAR_CONTA, style = MaterialTheme.typography.bodyLarge)
                    OuvirButton(onClick = onOuvirApagar)
                    MyTextField(
                        label = "Palavra-passe",
                        value = uiState.palavraPasse,
                        placeholder = "A sua palavra-passe",
                        onValueChange = onPalavraPasse,
                        keyboardType = KeyboardType.Password,
                        isPassword = true,
                        passwordVisible = verPalavraPasse,
                        onTogglePassword = { verPalavraPasse = !verPalavraPasse },
                        imeAction = ImeAction.Done,
                        onImeAction = onApagar
                    )
                    uiState.erroApagar?.let {
                        Text(it,
                            style = MaterialTheme.typography.bodyLarge,
                            color = UlsRed,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                    }
                    if (uiState.aApagar) {
                        CircularProgressIndicator(color = UlsGreen, modifier = Modifier.size(32.dp))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onApagar, enabled = !uiState.aApagar) {
                    Text("Apagar tudo", style = MaterialTheme.typography.titleMedium, color = UlsRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { onPedirApagar(false) }, enabled = !uiState.aApagar) {
                    Text("Cancelar", style = MaterialTheme.typography.titleMedium, color = UlsGreen)
                }
            }
        )
    }

    if (uiState.confirmarSair) {
        AlertDialog(
            onDismissRequest = onCancelarSair,
            title = { Text("Sair da conta?", style = MaterialTheme.typography.titleLarge) },
            text = { Text(TEXTO_SAIR,
                style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(onClick = onConfirmarSair) {
                    Text("Sair", style = MaterialTheme.typography.titleMedium, color = UlsRed)
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelarSair) {
                    Text("Cancelar", style = MaterialTheme.typography.titleMedium, color = UlsGreen)
                }
            }
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun PerfilViewPreview(){
    ULSPLUSTheme {
        PerfilContent(uiState = PerfilViewState(nome = "Maria"))
    }
}
