package upca.example.healthsolutions.ulsplus.ui.medicamentos

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.models.Medicamento
import upca.example.healthsolutions.ulsplus.ui.medicacao.Campo
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsSafetyBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

// ROADMAP M4.3: «Escolher da lista» (no Figma: medicacao/adicionar)
@Composable
fun MedicamentosView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
){
    val viewModel : MedicamentosViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.abrir()
    }

    MedicamentosContent(
        modifier = modifier,
        uiState = uiState,
        onPesquisa = { viewModel.updatePesquisa(it) },
        onMedicamento = { medicamento ->
            navController.navigate(
                Screen.MedicamentoEscolher.route.replace("{codigo}", Uri.encode(medicamento.codigo!!))
            )
        },
        onEscreverNome = { navController.popBackStack() },
        onTentarOutraVez = { viewModel.fetchMedicamentos() }
    )
}

@Composable
fun MedicamentosContent(
    modifier: Modifier = Modifier,
    uiState: MedicamentosViewState = MedicamentosViewState(),
    onPesquisa: (String) -> Unit = {},
    onMedicamento: (Medicamento) -> Unit = {},
    onEscreverNome: () -> Unit = {},
    onTentarOutraVez: () -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UlsSafetyBackground)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 14.dp)
        ) {
            Campo(
                rotulo = "Procurar pelo nome",
                valor = uiState.pesquisa,
                exemplo = "Nome que vem na caixa",
                erro = false,
                onValor = onPesquisa
            )
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.resultados.isEmpty()) {
                item {
                    MedicamentosEstado(
                        uiState = uiState,
                        onEscreverNome = onEscreverNome,
                        onTentarOutraVez = onTentarOutraVez
                    )
                }
            } else {
                items(
                    items = uiState.resultados,
                    key = { it.medicamento.codigo ?: "" }
                ) { resultado ->
                    MedicamentoViewRow(
                        resultado = resultado,
                        onClick = { onMedicamento(resultado.medicamento) }
                    )
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Não encontra o seu? A lista ainda não tem todos os medicamentos.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = UlsTextSecondary,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                        EscreverNome(onClick = onEscreverNome)
                    }
                }
            }
        }
    }
}

// a carregar, erro, lista vazia ou nada encontrado
@Composable
fun MedicamentosEstado(
    uiState : MedicamentosViewState,
    onEscreverNome : () -> Unit = {},
    onTentarOutraVez : () -> Unit = {}
){
    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                color = UlsGreen,
                modifier = Modifier.semantics { contentDescription = "A carregar os medicamentos" }
            )
        }
        return
    }
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            when {
                uiState.error != null -> "Não foi possível abrir a lista. Veja se tem internet e tente outra vez."
                uiState.porEscrever -> "Escreva o nome ou a substância ativa que vem na caixa."
                else -> "Não encontrámos «${uiState.pesquisa.trim()}». Veja se está escrito como na caixa. " +
                    "A lista ainda não tem todos os medicamentos."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = UlsTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { liveRegion = LiveRegionMode.Polite }
        )
        if (uiState.error != null) {
            Button(
                modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
                shape = RoundedCornerShape(17.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UlsGreen, contentColor = Color.White),
                onClick = onTentarOutraVez
            ) {
                Text("Tentar outra vez", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
        }
        EscreverNome(onClick = onEscreverNome)
    }
}

@Composable
fun EscreverNome(
    onClick : () -> Unit = {}
){
    OutlinedButton(
        modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
        shape = RoundedCornerShape(17.dp),
        border = BorderStroke(2.dp, UlsGreen),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = UlsGreenDark),
        onClick = onClick
    ) {
        Text("Escrever o nome", style = MaterialTheme.typography.titleLarge, color = UlsGreenDark)
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun MedicamentosViewPreview(){
    ULSPLUSTheme {
        MedicamentosContent(
            uiState = MedicamentosViewState(
                medicamentos = agruparMedicamentos(
                    listOf(
                        Medicamento(codigo = "1", nome = "Medicamento A", dosagem = "500 mg", forma = "Comprimido", substanciasAtivas = listOf("Substância X")),
                        Medicamento(codigo = "2", nome = "Medicamento B", dosagem = "1 g", forma = "Xarope", substanciasAtivas = listOf("Substância X", "Substância Y"))
                    )
                )
            )
        )
    }
}
