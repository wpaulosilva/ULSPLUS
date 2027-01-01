package upca.example.healthsolutions.ulsplus.ui.medicacao

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File

enum class AcaoCamara { LER_CODIGO, FOTO_CODIGO, FOTO_TEXTO }

@Composable
fun rememberCamaraCaixa(
    onCodigo: (String) -> Unit,
    onFoto: (Context, File, Boolean) -> Unit,
    onErro: () -> Unit
): (AcaoCamara) -> Unit {
    val context = LocalContext.current
    val fotografar = rememberFotografarCaixa(onFoto, onErro)
    var pendente by rememberSaveable { mutableStateOf<AcaoCamara?>(null) }
    var leitorAberto by rememberSaveable { mutableStateOf(false) }

    fun abrir(acao: AcaoCamara) {
        when (acao) {
            AcaoCamara.LER_CODIGO -> leitorAberto = true
            AcaoCamara.FOTO_CODIGO -> fotografar(true)
            AcaoCamara.FOTO_TEXTO -> fotografar(false)
        }
    }

    val permissao = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedida ->
        val acao = pendente
        pendente = null
        if (concedida && acao != null) abrir(acao) else onErro()
    }
    if (leitorAberto) {
        LeitorCaixa(
            onFechar = { leitorAberto = false },
            onCodigo = {
                leitorAberto = false
                onCodigo(it)
            },
            onErro = {
                leitorAberto = false
                onErro()
            }
        )
    }
    return { acao ->
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            abrir(acao)
        } else {
            pendente = acao
            permissao.launch(Manifest.permission.CAMERA)
        }
    }
}

@Composable
private fun LeitorCaixa(onFechar: () -> Unit, onCodigo: (String) -> Unit, onErro: () -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    val controller = remember(context) { LifecycleCameraController(context) }
    DisposableEffect(controller, lifecycle) {
        val leitor = criarLeitorCodigos()
        val executor = ContextCompat.getMainExecutor(context)
        var ativo = true
        val analisador = MlKitAnalyzer(
            listOf(leitor), CameraController.COORDINATE_SYSTEM_VIEW_REFERENCED, executor
        ) { resultado ->
            if (ativo) {
                val codigo = escolherCodigo(resultado.getValue(leitor).orEmpty())
                if (codigo != null) {
                    ativo = false
                    onCodigo(codigo)
                }
            }
        }
        try {
            controller.setEnabledUseCases(CameraController.IMAGE_ANALYSIS)
            controller.setImageAnalysisAnalyzer(executor, analisador)
            controller.bindToLifecycle(lifecycle)
        } catch (e: RuntimeException) {
            ativo = false
            onErro()
        }
        onDispose {
            ativo = false
            controller.clearImageAnalysisAnalyzer()
            controller.unbind()
            leitor.close()
        }
    }
    Dialog(onDismissRequest = onFechar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxSize().background(Color.Black).systemBarsPadding()) {
            Text(
                "Centre o quadrado ou o código de barras na moldura.",
                modifier = Modifier.padding(20.dp),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { PreviewView(it).apply {
                        implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                        this.controller = controller
                    } }
                )
                Box(Modifier.size(224.dp).border(3.dp, Color.White, RoundedCornerShape(16.dp)))
            }
            Button(
                onClick = onFechar,
                modifier = Modifier.fillMaxWidth().padding(20.dp).heightIn(min = 56.dp)
            ) {
                Text("Cancelar", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}
