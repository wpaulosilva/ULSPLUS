package upca.example.healthsolutions.ulsplus.ui.components

import android.os.SystemClock
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import upca.example.healthsolutions.ulsplus.BuildConfig

// ROADMAP M10.1 (RNF03): tempo desde que o ecrã começa até o conteúdo aparecer.
// Só nas versões de teste, e só escreve o nome do ecrã e os milissegundos (ver docs/DESEMPENHO.md).
@Composable
fun MedirTempo(ecra : String, pronto : Boolean){
    if (!BuildConfig.MEDIR_TEMPOS) return
    val inicio = remember { SystemClock.elapsedRealtime() }
    LaunchedEffect(pronto) {
        if (pronto) {
            withFrameNanos { }
            Log.i("desempenho", "$ecra: ${SystemClock.elapsedRealtime() - inicio} ms")
        }
    }
}
