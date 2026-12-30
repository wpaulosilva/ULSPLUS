package upca.example.healthsolutions.ulsplus.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity

// ROADMAP M1.4: o utente aumentou a letra nas definições do telemóvel (1,3x ou mais).
// Nestes casos os botões que estavam lado a lado passam para baixo uns dos outros.
@Composable
fun letraGrande() : Boolean = LocalDensity.current.fontScale >= 1.3f
