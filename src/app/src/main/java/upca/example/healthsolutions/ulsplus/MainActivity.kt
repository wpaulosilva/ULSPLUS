package upca.example.healthsolutions.ulsplus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import dagger.hilt.android.AndroidEntryPoint
import upca.example.healthsolutions.ulsplus.ui.brevemente.BrevementeView
import upca.example.healthsolutions.ulsplus.ui.components.MyBottomBar
import upca.example.healthsolutions.ulsplus.ui.components.MyTopBar
import upca.example.healthsolutions.ulsplus.ui.inicio.InicioView
import upca.example.healthsolutions.ulsplus.ui.login.LoginView
import upca.example.healthsolutions.ulsplus.ui.register.RegisterView
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsInicioBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsLoginBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsRegisterBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsWelcomeTop
import upca.example.healthsolutions.ulsplus.ui.welcome.WelcomeView

const val TAG = "ULSPLUS"

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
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

            LaunchedEffect(Unit) {
                val currentUser = Firebase.auth.currentUser
                if (currentUser != null) {
                    navController.navigate(Screen.Inicio.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            }

            ULSPLUSTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = backgroundColor,
                    topBar = {
                        if (showTopBar) {
                            MyTopBar(
                                navController = navController,
                                title = title,
                                isBaseScreen = isBaseScreen,
                                actions = topBarActions
                            )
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
                    NavHost(navController = navController,
                        startDestination = Screen.Welcome.route,
                        modifier = Modifier.padding(innerPadding)) {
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
                        composable(route = Screen.Seguranca.route) {
                            showTopBar = false
                            showBottomBar = true
                            backgroundColor = UlsInicioBackground
                            BrevementeView(
                                title = "Segurança"
                            )
                        }
                        composable(route = Screen.Medicacao.route) {
                            showTopBar = false
                            showBottomBar = true
                            backgroundColor = UlsInicioBackground
                            BrevementeView(
                                title = "Medicação"
                            )
                        }
                        composable(route = Screen.Aprender.route) {
                            showTopBar = false
                            showBottomBar = true
                            backgroundColor = UlsInicioBackground
                            BrevementeView(
                                title = "Aprender"
                            )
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
    object Aprender : Screen("aprender")
}
