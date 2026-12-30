package upca.example.healthsolutions.ulsplus.ui.ajuda

import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.models.Noticia
import upca.example.healthsolutions.ulsplus.ui.components.MyLinkRow
import upca.example.healthsolutions.ulsplus.ui.components.rememberSpeaker
import upca.example.healthsolutions.ulsplus.ui.noticias.NoticiaViewRow
import upca.example.healthsolutions.ulsplus.ui.noticias.NoticiasEstado
import upca.example.healthsolutions.ulsplus.ui.noticias.NoticiasViewModel
import upca.example.healthsolutions.ulsplus.ui.noticias.NoticiasViewState
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsCardBorder
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsInicioBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsInputBorder
import upca.example.healthsolutions.ulsplus.ui.theme.UlsNavSelected
import upca.example.healthsolutions.ulsplus.ui.theme.UlsPlaceholder
import upca.example.healthsolutions.ulsplus.ui.theme.UlsShadow
import upca.example.healthsolutions.ulsplus.ui.theme.UlsText
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

@Composable
fun AjudaView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
){
    val viewModel : AjudaViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val noticiasViewModel : NoticiasViewModel = hiltViewModel()
    val noticiasState by noticiasViewModel.uiState.collectAsState()
    val speaker = rememberSpeaker()

    LaunchedEffect(Unit) {
        noticiasViewModel.fetchNoticias()
    }

    AjudaContent(
        modifier = modifier,
        uiState = uiState,
        noticiasState = noticiasState,
        onPesquisa = { viewModel.updatePesquisa(it) },
        onCategoria = { viewModel.updateCategoria(it) },
        onToggle = { viewModel.toggleTopico(it) },
        onOuvir = { speaker.speak("${it.titulo}. ${it.resposta}") },
        onContactos = { navController.navigate(Screen.Contactos.route) },
        onNoticia = { noticia ->
            navController.navigate(
                Screen.NoticiaDetail.route.replace("{noticiaId}", noticia.id)
            )
        },
        onNoticias = { navController.navigate(Screen.Noticias.route) },
        onTentarOutraVez = { noticiasViewModel.fetchNoticias() }
    )
}

@Composable
fun AjudaContent(
    modifier: Modifier = Modifier,
    uiState: AjudaViewState = AjudaViewState(),
    noticiasState: NoticiasViewState = NoticiasViewState(),
    onPesquisa: (String) -> Unit = {},
    onCategoria: (String) -> Unit = {},
    onToggle: (String) -> Unit = {},
    onOuvir: (TopicoAjuda) -> Unit = {},
    onContactos: () -> Unit = {},
    onNoticia: (Noticia) -> Unit = {},
    onNoticias: () -> Unit = {},
    onTentarOutraVez: () -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UlsInicioBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 26.dp)
    ){
        // pesquisa
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp)
                .dropShadow(
                    shape = RoundedCornerShape(22.dp),
                    shadow = Shadow(
                        radius = 24.dp,
                        color = UlsShadow.copy(alpha = 0.10f),
                        offset = DpOffset(0.dp, 10.dp)
                    )
                )
                .background(Color.White, RoundedCornerShape(22.dp))
                .border(3.dp, UlsGreen, RoundedCornerShape(22.dp))
                .padding(start = 17.dp, end = 9.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = null,
                tint = UlsGreen,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            BasicTextField(
                value = uiState.pesquisa,
                onValueChange = onPesquisa,
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp),
                cursorBrush = SolidColor(UlsGreen),
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = "Procurar um tópico" },
                decorationBox = { innerTextField ->
                    if (uiState.pesquisa.isEmpty()) {
                        Text("Procurar um tópico",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp),
                            color = UlsPlaceholder
                        )
                    }
                    innerTextField()
                }
            )
            // a pesquisa já filtra enquanto escreve; o botão verde fecha o teclado para ver os resultados
            val teclado = LocalSoftwareKeyboardController.current
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(UlsGreen)
                    .clickable(role = Role.Button) { teclado?.hide() }
                    .semantics { contentDescription = "Ver resultados" },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // temas
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            categoriasAjuda.forEach { categoria ->
                val selected = !uiState.aPesquisar && categoria == uiState.categoria
                OutlinedButton(
                    modifier = Modifier.heightIn(min = 56.dp),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(2.dp, if (selected) UlsGreen else UlsInputBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (selected) UlsGreen else Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 19.dp),
                    onClick = { onCategoria(categoria) }
                ) {
                    Text(categoria,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = if (selected) Color.White else UlsText
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 13.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(if (uiState.aPesquisar) "Resultados da pesquisa" else "Ajuda por tema",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = UlsTextSecondary
                )
                Text(if (uiState.aPesquisar) "«${uiState.pesquisa.trim()}»" else uiState.categoria,
                    style = MaterialTheme.typography.headlineMedium
                )
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(UlsNavSelected, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("${uiState.topicos.size}",
                    style = MaterialTheme.typography.titleLarge,
                    color = UlsGreenDark
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (uiState.topicos.isEmpty()) {
                Text("Não encontrámos tópicos com esse texto. Experimente outra palavra.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.72f), RoundedCornerShape(22.dp))
                        .border(2.dp, UlsInputBorder, RoundedCornerShape(22.dp))
                        .padding(horizontal = 20.dp, vertical = 28.dp)
                )
            }
            uiState.topicos.forEach { topico ->
                TopicoCard(
                    topico = topico,
                    aberto = uiState.aberto == topico.id,
                    onToggle = { onToggle(topico.id) },
                    onOuvir = { onOuvir(topico) }
                )
            }
        }

        MyLinkRow(
            modifier = Modifier.padding(top = 16.dp),
            titulo = "Contactos úteis",
            subtitulo = "112, SNS 24 e ULSBE",
            icon = R.drawable.ic_phone,
            onClick = onContactos
        )

        Text("Conteúdo de demonstração, a validar pela ULSBE.",
            style = MaterialTheme.typography.labelMedium,
            color = UlsPlaceholder,
            modifier = Modifier.padding(top = 16.dp)
        )

        // ROADMAP M2.5: as 2 notícias mais recentes (Figura 18 da proposta)
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 20.dp),
            thickness = 2.dp,
            color = UlsInputBorder
        )
        Text("Notícias da ULSBE",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 13.dp)
        )
        if (noticiasState.noticias.isEmpty()) {
            NoticiasEstado(
                uiState = noticiasState,
                onTentarOutraVez = onTentarOutraVez
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                noticiasState.noticias.take(2).forEach { noticia ->
                    NoticiaViewRow(
                        noticia = noticia,
                        onClick = { onNoticia(noticia) }
                    )
                }
                MyLinkRow(
                    titulo = "Ver todas as notícias",
                    subtitulo = "Site oficial da ULSBE",
                    onClick = onNoticias
                )
            }
        }
    }
}

@Composable
fun TopicoCard(
    topico : TopicoAjuda,
    aberto : Boolean = false,
    onToggle : () -> Unit = {},
    onOuvir : () -> Unit = {}
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .dropShadow(
                shape = RoundedCornerShape(22.dp),
                shadow = Shadow(
                    radius = 22.dp,
                    color = UlsShadow.copy(alpha = 0.08f),
                    offset = DpOffset(0.dp, 8.dp)
                )
            )
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
            .border(2.dp, if (aberto) UlsGreen.copy(alpha = 0.55f) else Color.Transparent, RoundedCornerShape(22.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 76.dp)
                .clickable(role = Role.Button) { onToggle() }
                .semantics { stateDescription = if (aberto) "Aberto" else "Fechado" }
                .padding(start = 19.dp, end = 16.dp, top = 15.dp, bottom = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(topico.titulo,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp, fontWeight = FontWeight.Black),
                modifier = Modifier.weight(1f)
            )
            Icon(
                painter = painterResource(R.drawable.ic_chevron),
                contentDescription = null,
                tint = UlsGreen,
                modifier = Modifier
                    .size(28.dp)
                    .rotate(if (aberto) 270f else 90f)
            )
        }
        if (aberto) {
            HorizontalDivider(color = UlsCardBorder)
            Column(
                modifier = Modifier.padding(start = 19.dp, end = 19.dp, bottom = 18.dp)
            ) {
                Text(topico.resposta,
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 27.sp),
                    color = UlsTextSecondary,
                    modifier = Modifier.padding(top = 15.dp, bottom = 12.dp)
                )
                OutlinedButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.dp, UlsGreen),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = UlsGreen
                    ),
                    onClick = onOuvir
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_speaker),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ouvir",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun AjudaViewPreview(){
    ULSPLUSTheme {
        AjudaContent()
    }
}
