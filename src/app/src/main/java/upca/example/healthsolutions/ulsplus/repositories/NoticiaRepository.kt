package upca.example.healthsolutions.ulsplus.repositories

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import upca.example.healthsolutions.ulsplus.models.Noticia
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject

// ROADMAP M2.5: as notícias vêm da API pública do site da ULSBE (WordPress), só de leitura.
// Não é scraping: é o próprio site que as disponibiliza em JSON.
class NoticiaRepository @Inject constructor(
    private val client: OkHttpClient,
    @ApplicationContext private val context: Context
) {
    // ROADMAP M2.5: a última lista que abriu fica no telemóvel, para ler sem internet
    private val guardadas : File
        get() = File(context.cacheDir, FICHEIRO_GUARDADAS)

    fun fetchNoticias(): Flow<ResultWrapper<List<Noticia>>> = flow {
        // as guardadas aparecem logo, enquanto se pedem as novas
        emit(ResultWrapper.Loading(lerGuardadas()))
        val noticias = try {
            val result = getJson("$URL_NOTICIAS?categories=$CATEGORIA_NOTICIAS&per_page=10&$CAMPOS")
            val lidas = lerLista(result)
            try { guardadas.writeText(result) } catch (e: Exception) { }
            lidas
        } catch (e: Exception) {
            // sem internet: as notícias guardadas vão como dados do erro
            emit(ResultWrapper.Error(ERRO_SEM_REDE_NOTICIAS, lerGuardadas()))
            null
        }
        noticias?.let { emit(ResultWrapper.Success(it)) }
    }.flowOn(Dispatchers.IO)

    fun fetchNoticia(noticiaId: String): Flow<ResultWrapper<Noticia>> = flow {
        emit(ResultWrapper.Loading())
        val noticia = try {
            Noticia.fromJson(JSONObject(getJson("$URL_NOTICIAS/$noticiaId?$CAMPOS")))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(ERRO_SEM_REDE_NOTICIAS, lerGuardadas()?.firstOrNull { it.id == noticiaId }))
            null
        }
        noticia?.let { emit(ResultWrapper.Success(it)) }
    }.flowOn(Dispatchers.IO)

    // quando foram guardadas (null se não há)
    fun guardadasEm(): Long? = guardadas.takeIf { it.exists() }?.lastModified()

    private fun lerGuardadas(): List<Noticia>? = try {
        guardadas.takeIf { it.exists() }?.let { lerLista(it.readText()) }
    } catch (e: Exception) {
        null
    }

    private fun getJson(url: String): String {
        val request = Request.Builder()
            .url(url)
            .build()
        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw Exception("Erro ${response.code}")
            response.body.string()
        }
    }

    companion object {
        const val ERRO_SEM_REDE_NOTICIAS = "sem-rede-noticias"
        const val FICHEIRO_GUARDADAS = "noticias_guardadas.json"

        fun lerLista(json: String): List<Noticia> {
            val noticiasJson = JSONArray(json)
            return (0..<noticiasJson.length()).map { Noticia.fromJson(noticiasJson.getJSONObject(it)) }
        }

        const val URL_NOTICIAS = "https://www.ulsbe.min-saude.pt/wp-json/wp/v2/posts"
        // categoria «Notícias» do site (as outras são documentos, concursos, etc.)
        private const val CATEGORIA_NOTICIAS = 16
        // só os campos que a app usa, com a imagem de destaque
        private const val CAMPOS = "_embed=wp:featuredmedia&_fields=id,date,link,title,content,_links,_embedded"
    }
}
