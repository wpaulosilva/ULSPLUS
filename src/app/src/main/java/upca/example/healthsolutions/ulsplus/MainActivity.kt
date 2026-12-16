package upca.example.healthsolutions.ulsplus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint
import upca.example.healthsolutions.ulsplus.ui.aprender.AprenderView
import upca.example.healthsolutions.ulsplus.ui.components.MyBottomBar
import upca.example.healthsolutions.ulsplus.ui.components.MyTopBar
import upca.example.healthsolutions.ulsplus.ui.components.bottomBarItems
import upca.example.healthsolutions.ulsplus.ui.inicio.InicioView
import upca.example.healthsolutions.ulsplus.ui.login.LoginView
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicacaoView
import upca.example.healthsolutions.ulsplus.ui.register.RegisterView
import upca.example.healthsolutions.ulsplus.ui.seguranca.SegurancaView
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.welcome.WelcomeView
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Com sessão iniciada abre logo o Início; sem sessão, as boas-vindas
        val startDestination =
            if (auth.currentUser != null) Screen.Inicio.route else Screen.Welcome.route

        setContent {
            val navController = rememberNavController()
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route
            val currentTab = bottomBarItems.firstOrNull { it.route == currentRoute }
            val isTabScreen = currentTab != null

            var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

            ULSPLUSTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        if (isTabScreen) {
                            MyTopBar(
                                navController = navController,
                                title = currentTab.label,
                                isBaseScreen = true,
                                actions = {
                                    IconButton(onClick = { showLogoutDialog = true }) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_logout),
                                            contentDescription = "Sair da conta",
                                            tint = UlsGreen
                                        )
                                    }
                                }
                            )
                        }
                    },
                    bottomBar = {
                        if (isTabScreen) {
                            MyBottomBar(
                                currentRoute = currentRoute,
                                onItemClick = { item ->
                                    navController.navigate(item.route) {
                                        // Não empilhar separadores: o "voltar" do telemóvel
                                        // regressa sempre ao Início e depois sai da app
                                        popUpTo(Screen.Inicio.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Welcome.route) {
                            WelcomeView(navController = navController)
                        }
                        composable(Screen.Login.route) {
                            LoginView(
                                navController = navController,
                                onLoginSuccess = { navController.navigateClearingStack(Screen.Inicio) }
                            )
                        }
                        composable(Screen.Register.route) {
                            RegisterView(
                                navController = navController,
                                onRegisterSuccess = { navController.navigateClearingStack(Screen.Inicio) }
                            )
                        }
                        composable(Screen.Inicio.route) {
                            InicioView()
                        }
                        composable(Screen.Seguranca.route) {
                            SegurancaView()
                        }
                        composable(Screen.Medicacao.route) {
                            MedicacaoView()
                        }
                        composable(Screen.Aprender.route) {
                            AprenderView()
                        }
                    }
                }

                if (showLogoutDialog) {
                    LogoutDialog(
                        onConfirm = {
                            showLogoutDialog = false
                            auth.signOut()
                            navController.navigateClearingStack(Screen.Welcome)
                        },
                        onDismiss = { showLogoutDialog = false }
                    )
                }
            }
        }
    }
}

// Navega para o ecrã e apaga o histórico, para o "voltar" não regressar
// ao login depois de entrar (nem aos separadores depois de sair)
private fun NavController.navigateClearingStack(screen: Screen) {
    navigate(screen.route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

@Composable
private fun LogoutDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sair da conta?") },
        text = { Text("Para voltar a entrar precisa do número de telemóvel e da palavra-passe.") },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Sair") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Ficar") } }
    )
}

sealed class Screen(val route: String) {
    // Sem sessão
    object Welcome : Screen("welcome")
    object Login : Screen("login")
    object Register : Screen("register")

    // Separadores (com sessão)
    object Inicio : Screen("inicio")
    object Seguranca : Screen("seguranca")
    object Medicacao : Screen("medicacao")
    object Aprender : Screen("aprender")
}
