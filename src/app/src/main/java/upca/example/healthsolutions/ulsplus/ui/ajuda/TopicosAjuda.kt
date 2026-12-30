package upca.example.healthsolutions.ulsplus.ui.ajuda

data class TopicoAjuda(
    val id : String,
    val categoria : String,
    val titulo : String,
    val resposta : String
)

val categoriasAjuda = listOf("Medicação", "Quedas", "Consultas", "Exames")

// Conteúdo de demonstração copiado do protótipo do Figma.
// Tem de ser validado pela ULSBE antes de ser usado com utentes (ROADMAP M2.1 / M2.4).
val topicosAjuda = listOf(
    TopicoAjuda("medicacao-horario", "Medicação", "Esqueci-me de tomar um medicamento",
        "Não tome uma dose a dobrar. Consulte o folheto e fale com um profissional de saúde ou farmacêutico."),
    TopicoAjuda("medicacao-efeitos", "Medicação", "Tenho um efeito que não esperava",
        "Anote o que sentiu e quando aconteceu. Se for grave ou repentino, procure ajuda médica de imediato."),
    TopicoAjuda("medicacao-lista", "Medicação", "Como preparar a minha lista de medicação",
        "Inclua o nome, a dose e o horário de cada medicamento, mesmo os que comprou sem receita."),
    TopicoAjuda("quedas-casa", "Quedas", "Como tornar a casa mais segura",
        "Retire tapetes soltos, mantenha as passagens livres e use luzes de presença durante a noite."),
    TopicoAjuda("quedas-levantar", "Quedas", "Levantar-me da cama com segurança",
        "Sente-se primeiro na beira da cama, espere alguns segundos e levante-se devagar, com apoio."),
    TopicoAjuda("quedas-depois", "Quedas", "O que fazer depois de uma queda",
        "Não se levante depressa. Veja se tem dor ou feridas e peça ajuda. Em emergência, ligue 112."),
    TopicoAjuda("consultas-levar", "Consultas", "O que devo levar para a consulta",
        "Leve o Cartão de Cidadão, a lista de medicação, exames recentes e as perguntas que preparou."),
    TopicoAjuda("consultas-preparar", "Consultas", "Como preparar perguntas",
        "Escreva as dúvidas antes da consulta e comece pelas que são mais importantes para si."),
    TopicoAjuda("consultas-acompanhante", "Consultas", "Posso levar um acompanhante",
        "Pode pedir para ter consigo uma pessoa de confiança, respeitando as regras do serviço."),
    TopicoAjuda("exames-jejum", "Exames", "Preciso de estar em jejum",
        "Depende do exame. Confirme nas indicações que recebeu ou contacte o serviço antes do dia."),
    TopicoAjuda("exames-resultados", "Exames", "Quando recebo os resultados",
        "O prazo varia com o exame. O serviço indica como e quando pode consultar os resultados."),
    TopicoAjuda("exames-preparacao", "Exames", "Como me devo preparar",
        "Siga as instruções do serviço e leve os documentos e exames anteriores que lhe pediram.")
)

// compara sem maiúsculas nem acentos («medicacao» encontra «Medicação»)
fun String.semAcentos() : String =
    java.text.Normalizer.normalize(this, java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "")
        .lowercase()
