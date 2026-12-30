package upca.example.healthsolutions.ulsplus.models

import org.json.JSONObject
import upca.example.healthsolutions.ulsplus.htmlToText
import upca.example.healthsolutions.ulsplus.toServerDate
import java.util.Date

// ROADMAP M2.5: notícia publicada no site oficial da ULSBE
data class Noticia (
    var id : String = "",
    var titulo : String? = null,
    var texto : String? = null,
    var publicadaEm : Date? = null,
    var imagem : String? = null,
    var link : String? = null
) {
    companion object {
        fun fromJson(noticiaJson: JSONObject) : Noticia {
            return Noticia(
                id = noticiaJson.getInt("id").toString(),
                titulo = noticiaJson.getJSONObject("title").getString("rendered").htmlToText(),
                texto = noticiaJson.getJSONObject("content").getString("rendered").htmlToText(),
                publicadaEm = noticiaJson.getString("date").toServerDate(),
                imagem = imagemFromJson(noticiaJson),
                link = noticiaJson.getString("link")
            )
        }

        // há notícias sem imagem; quando existe a versão «large» não se descarrega a original, que é muito maior
        private fun imagemFromJson(noticiaJson: JSONObject) : String? {
            val media = noticiaJson.optJSONObject("_embedded")
                ?.optJSONArray("wp:featuredmedia")
                ?.optJSONObject(0)
            val large = media?.optJSONObject("media_details")
                ?.optJSONObject("sizes")
                ?.optJSONObject("large")
            val url = large?.optString("source_url") ?: media?.optString("source_url")
            return url?.takeIf { it.isNotBlank() }
        }
    }
}
