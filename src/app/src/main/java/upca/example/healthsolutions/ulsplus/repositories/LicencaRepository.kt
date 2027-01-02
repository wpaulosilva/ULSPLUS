package upca.example.healthsolutions.ulsplus.repositories

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.models.Licenca
import javax.inject.Inject

const val LICENCA_NUNITO = "nunito"
const val LICENCA_APACHE = "apache"

// Nas variantes de desenvolvimento o plugin da Google não junta as licenças, só põe esta linha
private const val SEM_LICENCAS = "Debug License Info"

// Cada linha do índice é «início:tamanho nome», com a posição do texto em bytes
fun lerIndiceLicencas(indice : String) : List<Licenca> {
    val licencas = ArrayList<Licenca>()
    for (linha in indice.lines()) {
        val posicao = linha.substringBefore(" ")
        val nome = linha.substringAfter(" ", "").trim()
        if (!Regex("^[0-9]+:[0-9]+$").matches(posicao) || nome.isEmpty() || nome == SEM_LICENCAS) continue
        licencas.add(Licenca(id = posicao.replace(":", "-"), nome = nome))
    }
    return licencas.distinct().sortedBy { it.nome.lowercase() }
}

// ROADMAP M10.3: licenças do que a app usa. O plugin oss-licenses escreve as das bibliotecas em res/raw
class LicencaRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun fetchLicencas() : Flow<ResultWrapper<List<Licenca>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val licencas = ArrayList<Licenca>()
            licencas.add(Licenca(id = LICENCA_NUNITO, nome = "Letra Nunito"))
            licencas.add(Licenca(id = LICENCA_APACHE, nome = "Licença Apache 2.0, texto completo"))
            licencas.addAll(lerIndiceLicencas(lerTexto(R.raw.third_party_license_metadata)))
            emit(ResultWrapper.Success(licencas.toList()))
        } catch (e : Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    fun fetchLicenca(licencaId : String) : Flow<ResultWrapper<Licenca>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val texto = when (licencaId) {
                LICENCA_NUNITO -> lerTexto(R.raw.licenca_nunito)
                LICENCA_APACHE -> lerTexto(R.raw.licenca_apache)
                else -> lerParte(licencaId)
            }
            emit(ResultWrapper.Success(Licenca(id = licencaId, texto = texto.trim())))
        } catch (e : Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    private fun lerTexto(recurso : Int) : String =
        context.resources.openRawResource(recurso).use { it.readBytes().decodeToString() }

    private fun lerParte(licencaId : String) : String {
        val inicio = licencaId.substringBefore("-").toInt()
        val tamanho = licencaId.substringAfter("-").toInt()
        val bytes = context.resources.openRawResource(R.raw.third_party_licenses).use { it.readBytes() }
        return bytes.copyOfRange(inicio, inicio + tamanho).decodeToString()
    }
}
