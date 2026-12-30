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
import javax.inject.Inject

// ROADMAP M2.5: as notícias vêm da API pública do site da ULSBE (WordPress), só de leitura.
// Não é scraping: é o próprio site que as disponibiliza em JSON.
class NoticiaRepository @Inject constructor(
    private val client: OkHttpClient
) {
    fun fetchNoticias(): Flow<ResultWrapper<List<Noticia>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val result = getJson("$URL_NOTICIAS?categories=$CATEGORIA_NOTICIAS&per_page=10&$CAMPOS")
            val noticiasJson = JSONArray(result)
            val noticias = ArrayList<Noticia>()
            for (index in 0..<noticiasJson.length()) {
                noticias.add(Noticia.fromJson(noticiasJson.getJSONObject(index)))
            }
            emit(ResultWrapper.Success(noticias.toList()))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    fun fetchNoticia(noticiaId: String): Flow<ResultWrapper<Noticia>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val result = getJson("$URL_NOTICIAS/$noticiaId?$CAMPOS")
            emit(ResultWrapper.Success(Noticia.fromJson(JSONObject(result))))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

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
        const val URL_NOTICIAS = "https://www.ulsbe.min-saude.pt/wp-json/wp/v2/posts"
        // categoria «Notícias» do site (as outras são documentos, concursos, etc.)
        private const val CATEGORIA_NOTICIAS = 16
        // só os campos que a app usa, com a imagem de destaque
        private const val CAMPOS = "_embed=wp:featuredmedia&_fields=id,date,link,title,content,_links,_embedded"
    }
}
