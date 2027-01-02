package upca.example.healthsolutions.ulsplus.ui.seguranca

import upca.example.healthsolutions.ulsplus.ui.literacia.GuiaLiteracia
import upca.example.healthsolutions.ulsplus.ui.literacia.guiaLiteracia
import androidx.compose.ui.graphics.Color
import upca.example.healthsolutions.ulsplus.R

// as 6 ilustrações do protótipo Figma
enum class Ilustracao(val res : Int) {
    CASA(R.drawable.ill_home),
    CALCADO(R.drawable.ill_shoes),
    NOITE(R.drawable.ill_night),
    BANHO(R.drawable.ill_bath),
    LEVANTAR(R.drawable.ill_rise),
    MEDICAMENTO(R.drawable.ill_medicine)
}

data class CartaoSeguranca(
    val pergunta : String,
    val resposta : String,
    val ilustracao : Ilustracao
)

data class TemaSeguranca(
    val id : String,
    val titulo : String,
    val descricao : String,
    val resumo : String,
    val ilustracao : Ilustracao,
    val cor : Color,
    val fundo : Color,
    val guia : GuiaLiteracia,
    val cartoes : List<CartaoSeguranca>
)

// mosaico do tema «Evitar quedas»; cada quadrado abre o cartão com o mesmo índice
data class QuadradoQuedas(
    val titulo : String,
    val ilustracao : Ilustracao,
    val cor : Color,
    val fundo : Color
)

const val TEMA_QUEDAS = "quedas"
const val TEMA_CIRURGIA = "cirurgia"

// Conteúdo de demonstração copiado do protótipo do Figma.
// Tem de ser validado pela ULSBE antes de ser usado com utentes (ROADMAP M3.1 / M2.4).
val temasSeguranca = listOf(
    TemaSeguranca(
        id = TEMA_QUEDAS,
        titulo = "Evitar quedas",
        descricao = "Casa, calçado e movimentos seguros",
        resumo = "",
        ilustracao = Ilustracao.CASA,
        cor = Color(0xFF087B43),
        fundo = Color(0xFFE4F3E8),
        guia = guiaLiteracia("quedas"),
        cartoes = listOf(
            CartaoSeguranca("Como posso tornar a casa mais segura?", "Retire fios e tapetes soltos das zonas onde passa.", Ilustracao.CASA),
            CartaoSeguranca("Que calçado devo usar em casa?", "Sapatos fechados, com sola que não escorrega.", Ilustracao.CALCADO),
            CartaoSeguranca("O que devo fazer quando me levanto à noite?", "Acenda a luz antes de começar a andar.", Ilustracao.NOITE),
            CartaoSeguranca("Como torno a casa de banho mais segura?", "Use barras de apoio e um tapete antiderrapante.", Ilustracao.BANHO),
            CartaoSeguranca("Como devo levantar-me da cama?", "Sente-se primeiro e levante-se devagar.", Ilustracao.LEVANTAR),
            CartaoSeguranca("O que faço se a medicação me der tonturas?", "Sente-se e fale com o médico ou o enfermeiro.", Ilustracao.MEDICAMENTO)
        )
    ),
    TemaSeguranca(
        id = "identificacao",
        titulo = "Identificação correta",
        descricao = "Confirme sempre os seus dados",
        resumo = "Confirmar o nome completo e a data de nascimento ajuda a receber os cuidados certos.",
        ilustracao = Ilustracao.LEVANTAR,
        cor = Color(0xFF176B87),
        fundo = Color(0xFFE2EFF5),
        guia = guiaLiteracia("seguranca-doente"),
        cartoes = listOf(
            CartaoSeguranca("Diga o nome completo", "Diga o seu nome e a data de nascimento sempre que um profissional confirmar os seus dados.", Ilustracao.LEVANTAR),
            CartaoSeguranca("Veja a pulseira", "Confirme se a pulseira tem os seus dados corretos e se está bem colocada.", Ilustracao.MEDICAMENTO),
            CartaoSeguranca("Confirme antes dos cuidados", "É normal perguntarem os seus dados antes de um medicamento, exame ou tratamento.", Ilustracao.CASA)
        )
    ),
    TemaSeguranca(
        id = "medicacao-segura",
        titulo = "Tomar os medicamentos bem",
        descricao = "Nome, dose e horário certos",
        resumo = "Conheça o nome, a dose e o horário de cada medicamento e esclareça sempre as suas dúvidas.",
        ilustracao = Ilustracao.MEDICAMENTO,
        cor = Color(0xFFB8482D),
        fundo = Color(0xFFFFEBE5),
        guia = guiaLiteracia("medicamento"),
        cartoes = listOf(
            CartaoSeguranca("Medicamento certo", "Confirme o nome na caixa e na sua lista antes de tomar.", Ilustracao.MEDICAMENTO),
            CartaoSeguranca("Hora e dose certas", "Siga o horário e a dose indicados. Não tome uma dose a dobrar.", Ilustracao.NOITE),
            CartaoSeguranca("Peça ajuda se tiver dúvidas", "Fale com um profissional de saúde ou farmacêutico antes de alterar a medicação.", Ilustracao.LEVANTAR)
        )
    ),
    TemaSeguranca(
        id = TEMA_CIRURGIA,
        titulo = "Exames e cirurgias",
        descricao = "Prepare-se e regresse a casa em segurança",
        resumo = "Prepare-se com antecedência, confirme as instruções e saiba o que fazer quando regressar a casa.",
        ilustracao = Ilustracao.BANHO,
        cor = Color(0xFF916900),
        fundo = Color(0xFFFFF1C9),
        guia = guiaLiteracia("cirurgia"),
        cartoes = listOf(
            CartaoSeguranca("Antes do exame", "Confirme se precisa de jejum, quais os documentos necessários e onde deve apresentar-se.", Ilustracao.NOITE),
            CartaoSeguranca("Antes da cirurgia", "Partilhe alergias e medicamentos e confirme o procedimento com a equipa.", Ilustracao.BANHO),
            CartaoSeguranca("Regresso seguro a casa", "Leve as instruções, a lista de medicação e os contactos para pedir ajuda.", Ilustracao.CASA)
        )
    )
)

val quadradosQuedas = listOf(
    QuadradoQuedas("Casa segura", Ilustracao.CASA, Color(0xFF087B43), Color(0xFFEEF8F1)),
    QuadradoQuedas("Calçado", Ilustracao.CALCADO, Color(0xFFB37B00), Color(0xFFFFF6D9)),
    QuadradoQuedas("Luz de noite", Ilustracao.NOITE, Color(0xFFB37B00), Color(0xFFFFF6D9)),
    QuadradoQuedas("Casa de banho", Ilustracao.BANHO, Color(0xFF087983), Color(0xFFE6F6F7)),
    QuadradoQuedas("Levantar-se devagar", Ilustracao.LEVANTAR, Color(0xFF4F63A3), Color(0xFFEFF1FB)),
    QuadradoQuedas("Medicação e tonturas", Ilustracao.MEDICAMENTO, Color(0xFFB74730), Color(0xFFFFF0EC))
)

fun temaSeguranca(id : String) : TemaSeguranca =
    temasSeguranca.firstOrNull { it.id == id } ?: temasSeguranca.first()
