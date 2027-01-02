package upca.example.healthsolutions.ulsplus

import upca.example.healthsolutions.ulsplus.ui.pontos.PontosView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Box
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import upca.example.healthsolutions.ulsplus.ui.entretenimento.JogoMemoriaView
import upca.example.healthsolutions.ulsplus.ui.components.MyAvisoSemInternet
import upca.example.healthsolutions.ulsplus.ui.components.rememberTemInternet
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import upca.example.healthsolutions.ulsplus.ui.ajuda.AjudaView
import upca.example.healthsolutions.ulsplus.ui.brevemente.BrevementeView
import upca.example.healthsolutions.ulsplus.ui.aprender.AprenderView
import upca.example.healthsolutions.ulsplus.ui.medicacao.HistoricoView
import upca.example.healthsolutions.ulsplus.ui.medicacao.Lembretes
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicacaoView
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicamentoFormView
import upca.example.healthsolutions.ulsplus.ui.medicacao.NOVA_MEDICACAO
import upca.example.healthsolutions.ulsplus.ui.medicamentos.MedicamentoDetailView
import upca.example.healthsolutions.ulsplus.ui.medicamentos.MedicamentosView
import upca.example.healthsolutions.ulsplus.ui.aprender.QuizView
import upca.example.healthsolutions.ulsplus.ui.aprender.quizIncluido
import upca.example.healthsolutions.ulsplus.ui.consultas.ConsultasView
import upca.example.healthsolutions.ulsplus.ui.contactos.ContactosView
import upca.example.healthsolutions.ulsplus.ui.licencas.LicencaDetailView
import upca.example.healthsolutions.ulsplus.ui.licencas.LicencasView
import upca.example.healthsolutions.ulsplus.ui.perfil.PerfilView
import upca.example.healthsolutions.ulsplus.ui.perguntas.PerguntasView
import upca.example.healthsolutions.ulsplus.repositories.LoginRepository
import javax.inject.Inject
import upca.example.healthsolutions.ulsplus.ui.literacia.GuiaDetailView
import upca.example.healthsolutions.ulsplus.ui.literacia.LiteraciaView
import upca.example.healthsolutions.ulsplus.ui.seguranca.CartoesView
import upca.example.healthsolutions.ulsplus.ui.seguranca.ChecklistView
import upca.example.healthsolutions.ulsplus.ui.cuidadores.CuidadoresView
import upca.example.healthsolutions.ulsplus.ui.seguranca.OuvirTopo
import upca.example.healthsolutions.ulsplus.ui.seguranca.PrepararView
import upca.example.healthsolutions.ulsplus.ui.seguranca.prepararPorId
import upca.example.healthsolutions.ulsplus.ui.seguranca.QuedasView
import upca.example.healthsolutions.ulsplus.ui.seguranca.SegurancaView
import upca.example.healthsolutions.ulsplus.ui.seguranca.TEMA_QUEDAS
import upca.example.healthsolutions.ulsplus.ui.seguranca.TemaView
import upca.example.healthsolutions.ulsplus.ui.seguranca.temaSeguranca
import upca.example.healthsolutions.ulsplus.ui.seguranca.textoOuvirQuedas
import upca.example.healthsolutions.ulsplus.ui.theme.UlsSafetyBackground
import upca.example.healthsolutions.ulsplus.ui.components.MyBottomBar
import upca.example.healthsolutions.ulsplus.ui.components.MyTopBar
import upca.example.healthsolutions.ulsplus.ui.inicio.InicioView
import upca.example.healthsolutions.ulsplus.ui.login.LoginView
import upca.example.healthsolutions.ulsplus.ui.noticias.NoticiaDetailView
import upca.example.healthsolutions.ulsplus.ui.noticias.NoticiasView
import upca.example.healthsolutions.ulsplus.ui.register.RegisterView
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsInicioBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsLoginBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsRegisterBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsWelcomeTop
import upca.example.healthsolutions.ulsplus.ui.welcome.WelcomeView

const val TAG = "ULSPLUS"

// ROADMAP M4.3: código que a ficha devolve ao formulário do medicamento
const val MEDICAMENTO_ESCOLHIDO = "medicamentoEscolhido"

// ROADMAP M1.4: largura máxima do conteúdo (tablets)
val LARGURA_MAXIMA = 640.dp

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var loginRepository: LoginRepository
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            var title by remember { mutableStateOf("") }
            var isBaseScreen by remember { mutableStateOf(true) }
            var showTopBar by remember { mutableStateOf(false) }
            var showBottomBar by remember { mutableStateOf(false) }
            var backgroundColor by remember { mutableStateOf(UlsWelcomeTop) }
            var topBarActions by remember {mutableStateOf<@Composable () -> Unit>({})}

            // ROADMAP M10.1: com sessão, abre logo no Início (passar pelas boas-vindas atrasava a abertura)
            val primeiroEcra = remember {
                if (loginRepository.uidAtual() != null) Screen.Inicio.route else Screen.Welcome.route
            }

            LaunchedEffect(Unit) {
                if (loginRepository.uidAtual() != null) {
                    // ROADMAP M6.1: veio da notificação do lembrete -> histórico das tomas (Voltar leva ao Início)
                    if (intent?.getStringExtra(Lembretes.EXTRA_ABRIR) == Lembretes.ABRIR_HISTORICO) {
                        intent.removeExtra(Lembretes.EXTRA_ABRIR)
                        navController.navigate(Screen.MedicacaoHistorico.route)
                    }
                }
            }

            ULSPLUSTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = backgroundColor,
                    topBar = {
                        Column {
                            if (showTopBar) {
                                MyTopBar(
                                    navController = navController,
                                    title = title,
                                    isBaseScreen = isBaseScreen,
                                    actions = topBarActions
                                )
                            }
                            // ROADMAP M5.4: aviso de sem internet em toda a app
                            if (!rememberTemInternet()) {
                                MyAvisoSemInternet(
                                    modifier = if (showTopBar) Modifier else Modifier.statusBarsPadding()
                                )
                            }
                        }
                    },
                    bottomBar = {
                        if (showBottomBar) {
                            MyBottomBar(
                                navController = navController
                            )
                        }
                    }
                ) { innerPadding ->
                    // ROADMAP M1.4: num tablet o conteúdo fica com 640 dp no máximo, ao centro
                    // (botões e linhas de texto de ponta a ponta eram difíceis de seguir)
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
                    NavHost(navController = navController,
                        startDestination = primeiroEcra,
                        modifier = Modifier.widthIn(max = LARGURA_MAXIMA).fillMaxHeight()) {
                        composable(route = Screen.Welcome.route) {
                            showTopBar = false
                            showBottomBar = false
                            backgroundColor = UlsWelcomeTop
                            WelcomeView(
                                navController = navController
                            )
                        }
                        composable(route = Screen.Login.route) {
                            showTopBar = true
                            showBottomBar = false
                            isBaseScreen = false
                            title = "Entrar na conta"
                            topBarActions = {}
                            backgroundColor = UlsLoginBackground
                            LoginView(
                                navController = navController
                            )
                        }
                        composable(route = Screen.Register.route) {
                            showTopBar = true
                            showBottomBar = false
                            isBaseScreen = false
                            title = "Criar conta"
                            topBarActions = {}
                            backgroundColor = UlsRegisterBackground
                            RegisterView(
                                navController = navController
                            )
                        }
                        composable(route = Screen.Inicio.route) {
                            showTopBar = false
                            showBottomBar = true
                            backgroundColor = UlsInicioBackground
                            InicioView(
                                navController = navController
                            )
                        }
                        composable(route = Screen.Ajuda.route) {
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = "Ajuda"
                            topBarActions = {}
                            backgroundColor = UlsInicioBackground
                            AjudaView(
                                navController = navController
                            )
                        }
                        composable(route = Screen.Seguranca.route) {
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = "Segurança"
                            topBarActions = {}
                            backgroundColor = UlsSafetyBackground
                            SegurancaView(
                                navController = navController
                            )
                        }
                        composable(route = Screen.Consultas.route) {
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = "Marcar e desmarcar consultas"
                            topBarActions = {}
                            backgroundColor = UlsInicioBackground
                            ConsultasView()
                        }
                        composable(route = Screen.Literacia.route) {
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = "Literacia em Saúde"
                            topBarActions = {}
                            backgroundColor = UlsInicioBackground
                            LiteraciaView(
                                navController = navController
                            )
                        }
                        composable(route = Screen.GuiaDetail.route) { backStateEntry ->
                            val guiaId = backStateEntry.arguments?.getString("guiaId")!!
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = "Literacia em Saúde"
                            topBarActions = {}
                            backgroundColor = UlsInicioBackground
                            GuiaDetailView(
                                guiaId = guiaId
                            )
                        }
                        composable(route = Screen.Noticias.route) {
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = "Notícias da ULSBE"
                            topBarActions = {}
                            backgroundColor = UlsInicioBackground
                            NoticiasView(
                                navController = navController
                            )
                        }
                        composable(route = Screen.NoticiaDetail.route) { backStateEntry ->
                            val noticiaId = backStateEntry.arguments?.getString("noticiaId")!!
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = "Notícia"
                            topBarActions = {}
                            backgroundColor = UlsInicioBackground
                            NoticiaDetailView(
                                noticiaId = noticiaId
                            )
                        }
                        composable(route = Screen.Contactos.route) {
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = "Contactos úteis"
                            topBarActions = {}
                            backgroundColor = UlsInicioBackground
                            ContactosView()
                        }
                        composable(route = Screen.Cuidadores.route) {
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = "Os meus cuidadores"
                            topBarActions = {}
                            backgroundColor = UlsSafetyBackground
                            CuidadoresView()
                        }
                        composable(route = Screen.Checklist.route) {
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = "A minha casa é segura?"
                            topBarActions = {}
                            backgroundColor = UlsSafetyBackground
                            ChecklistView(
                                navController = navController
                            )
                        }
                        composable(route = Screen.Perfil.route) {
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = "O meu perfil"
                            topBarActions = {}
                            backgroundColor = UlsInicioBackground
                            PerfilView(
                                navController = navController
                            )
                        }
                        composable(route = Screen.Pontos.route) {
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = "Os meus pontos"
                            topBarActions = {}
                            backgroundColor = UlsInicioBackground
                            PontosView()
                        }
                        composable(route = Screen.Licencas.route) {
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = "Licenças"
                            topBarActions = {}
                            backgroundColor = UlsInicioBackground
                            LicencasView(
                                navController = navController
                            )
                        }
                        composable(route = Screen.LicencaDetail.route) { backStateEntry ->
                            val licencaId = backStateEntry.arguments?.getString("licencaId")!!
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = "Licença"
                            topBarActions = {}
                            backgroundColor = UlsInicioBackground
                            LicencaDetailView(
                                licencaId = licencaId
                            )
                        }
                        composable(route = Screen.Perguntas.route) {
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = "Perguntas ao profissional"
                            topBarActions = {}
                            backgroundColor = UlsInicioBackground
                            PerguntasView()
                        }
                        composable(route = Screen.Tema.route) { backStateEntry ->
                            val temaId = backStateEntry.arguments?.getString("temaId")!!
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = temaSeguranca(temaId).titulo
                            backgroundColor = UlsSafetyBackground
                            if (temaId == TEMA_QUEDAS) {
                                topBarActions = { OuvirTopo(texto = textoOuvirQuedas) }
                                QuedasView(
                                    navController = navController
                                )
                            } else {
                                topBarActions = {}
                                TemaView(
                                    navController = navController,
                                    temaId = temaId
                                )
                            }
                        }
                        composable(route = Screen.Preparar.route) { backStateEntry ->
                            val prepararId = backStateEntry.arguments?.getString("prepararId")!!
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = prepararPorId(prepararId).titulo
                            topBarActions = {}
                            backgroundColor = UlsSafetyBackground
                            PrepararView(
                                navController = navController,
                                prepararId = prepararId
                            )
                        }
                        composable(route = Screen.Cartoes.route) { backStateEntry ->
                            val temaId = backStateEntry.arguments?.getString("temaId")!!
                            val cartao = backStateEntry.arguments?.getString("cartao")?.toIntOrNull() ?: 0
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = "Cartões"
                            topBarActions = {}
                            backgroundColor = UlsSafetyBackground
                            CartoesView(
                                temaId = temaId,
                                cartao = cartao
                            )
                        }
                        composable(route = Screen.Medicacao.route) {
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = "A minha medicação"
                            topBarActions = {}
                            backgroundColor = UlsSafetyBackground
                            MedicacaoView(
                                navController = navController
                            )
                        }
                        composable(route = Screen.Entretenimento.route) {
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = "Entretenimento"
                            topBarActions = {}
                            backgroundColor = UlsInicioBackground
                            JogoMemoriaView(
                                onQuizzes = { navController.navigate(Screen.Aprender.route) }
                            )
                        }
                        composable(route = Screen.MedicacaoHistorico.route) {
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = "Histórico das tomas"
                            topBarActions = {}
                            backgroundColor = UlsSafetyBackground
                            HistoricoView(navController = navController)
                        }
                        composable(route = Screen.MedicacaoEditar.route) { backStateEntry ->
                            val id = backStateEntry.arguments?.getString("id")!!
                            showTopBar = true
                            showBottomBar = false
                            isBaseScreen = false
                            val escolhido by backStateEntry.savedStateHandle
                                .getStateFlow<String?>(MEDICAMENTO_ESCOLHIDO, null).collectAsState()
                            title = if (id == NOVA_MEDICACAO) "Adicionar medicamento" else "Editar medicamento"
                            topBarActions = {}
                            backgroundColor = UlsSafetyBackground
                            MedicamentoFormView(
                                navController = navController,
                                medicacaoId = id,
                                medicamentoEscolhido = escolhido,
                                onMedicamentoRecebido = { backStateEntry.savedStateHandle[MEDICAMENTO_ESCOLHIDO] = null }
                            )
                        }
                        composable(route = Screen.Medicamentos.route) {
                            showTopBar = true
                            showBottomBar = false
                            isBaseScreen = false
                            title = "Escolher da lista"
                            topBarActions = {}
                            backgroundColor = UlsSafetyBackground
                            MedicamentosView(
                                navController = navController
                            )
                        }
                        composable(route = Screen.MedicamentoEscolher.route) { backStateEntry ->
                            val codigo = backStateEntry.arguments?.getString("codigo")!!
                            showTopBar = true
                            showBottomBar = false
                            isBaseScreen = false
                            title = "É este medicamento?"
                            topBarActions = {}
                            backgroundColor = UlsSafetyBackground
                            MedicamentoDetailView(
                                navController = navController,
                                codigo = codigo,
                                escolher = true
                            )
                        }
                        composable(route = Screen.MedicamentoDetail.route) { backStateEntry ->
                            val codigo = backStateEntry.arguments?.getString("codigo")!!
                            showTopBar = true
                            showBottomBar = false
                            isBaseScreen = false
                            title = "Sobre o medicamento"
                            topBarActions = {}
                            backgroundColor = UlsSafetyBackground
                            MedicamentoDetailView(
                                navController = navController,
                                codigo = codigo
                            )
                        }
                        composable(route = Screen.Aprender.route) {
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = "Aprender"
                            topBarActions = {}
                            backgroundColor = UlsSafetyBackground
                            AprenderView(
                                navController = navController
                            )
                        }
                        composable(route = Screen.Quiz.route) { backStateEntry ->
                            val quizId = backStateEntry.arguments?.getString("quizId")!!
                            showTopBar = true
                            showBottomBar = true
                            isBaseScreen = false
                            title = quizIncluido(quizId)?.titulo ?: "Quiz"
                            topBarActions = {}
                            backgroundColor = UlsSafetyBackground
                            QuizView(
                                navController = navController,
                                quizId = quizId
                            )
                        }
                    }
                    }
                }
            }
        }
    }
}

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object Login : Screen("login")
    object Register : Screen("register")
    object Inicio : Screen("inicio")
    object Seguranca : Screen("seguranca")
    object Medicacao : Screen("medicacao")
    object MedicacaoEditar : Screen("medicacao/editar/{id}")
    object MedicacaoHistorico : Screen("medicacao/historico")
    object Medicamentos : Screen("medicacao/lista")
    object MedicamentoEscolher : Screen("medicacao/lista/{codigo}")
    object MedicamentoDetail : Screen("medicacao/ficha/{codigo}")
    object Aprender : Screen("aprender")
    object Entretenimento : Screen("entretenimento")
    object Quiz : Screen("aprender/quiz/{quizId}")
    object Ajuda : Screen("ajuda")
    object Consultas : Screen("consultas")
    object Literacia : Screen("literacia")
    object GuiaDetail : Screen("literacia/{guiaId}")
    object Noticias : Screen("noticias")
    object NoticiaDetail : Screen("noticias/{noticiaId}")
    object Contactos : Screen("contactos")
    object Perfil : Screen("perfil")
    object Pontos : Screen("perfil/pontos")
    object Licencas : Screen("perfil/licencas")
    object LicencaDetail : Screen("perfil/licencas/{licencaId}")
    object Perguntas : Screen("perguntas")
    object Tema : Screen("tema/{temaId}")
    object Cartoes : Screen("tema/{temaId}/cartoes/{cartao}")
    object Preparar : Screen("tema/cirurgia/preparar/{prepararId}")
    object Checklist : Screen("tema/quedas/checklist")
    object Cuidadores : Screen("cuidadores")
}
