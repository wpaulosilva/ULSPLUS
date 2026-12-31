package upca.example.healthsolutions.ulsplus.ui.literacia

// Capítulos do e-book «Guia Prático para Melhorar a Sua Saúde» da ULS de Barcelos/Esposende.
// Fonte: https://www.ulsbe.min-saude.pt/2025/08/07/literacia-em-saude/ (resumos curtos escritos a partir dessa página).
data class GuiaLiteracia(
    val id : String,
    val titulo : String,
    val resumo : String,
    val pdf : String,
    // data escrita no guia da ULSBE
    val data : String
)

// datas da página, como no Figma
const val FONTE_LITERACIA = "Fonte: ULS de Barcelos/Esposende · Publicado: 7 de agosto de 2025 · Atualizado: 3 de março de 2026"

const val PAGINA_LITERACIA_ULSBE = "https://www.ulsbe.min-saude.pt/2025/08/07/literacia-em-saude/"

private const val PDF = "https://www.ulsbe.min-saude.pt/wp-content/uploads/sites/11/"

val guiasLiteracia = listOf(
    GuiaLiteracia("gravidez", "Gravidez e Pós-Parto",
        "Hábitos saudáveis e cuidados seguros para a mãe e o bebé, durante a gravidez e depois do parto.",
        PDF + "2024/10/Capitulo-Sa%C3%BAde-Materna.pdf", "outubro de 2024"),
    GuiaLiteracia("vacinacao", "Vacinação",
        "Porque as vacinas protegem contra doenças e são seguras ao longo da vida.",
        PDF + "2024/10/ebook-Vacina%C3%A7%C3%A3o-compactado.pdf", "dezembro de 2024"),
    GuiaLiteracia("quedas", "Prevenção de Quedas",
        "Porque acontecem as quedas e como as evitar: exercício, casa sem obstáculos, calçado seguro e boa luz.",
        PDF + "2025/03/Preven%C3%A7%C3%A3o-de-Quedas.pdf", "fevereiro de 2025"),
    GuiaLiteracia("medicamento", "Segurança do Medicamento",
        "Como tomar e guardar os medicamentos, avisar reações adversas e usar bem os antibióticos.",
        PDF + "2025/03/ebook-Seguran%C3%A7a-do-Medicamento_compressed-1.pdf", "novembro de 2024"),
    GuiaLiteracia("cirurgia", "Doente Cirúrgico",
        "Como se preparar para a cirurgia e os cuidados a ter em casa depois, incluindo os sinais de alerta.",
        PDF + "2025/03/ebook-Cap%C3%ADtulo-Doente-Cir%C3%BArgico.pdf", "outubro de 2024"),
    GuiaLiteracia("urgencia", "Quando devo ir à Urgência?",
        "A diferença entre urgência e emergência, como funciona a triagem e quando ligar para o SNS 24.",
        PDF + "2025/03/ebook-quando-devo-ir-%C3%A0-Urg%C3%AAncia.pdf", "março de 2025"),
    GuiaLiteracia("heparina", "Heparina de Baixo Peso Molecular",
        "Como dar a injeção de heparina em segurança e que sinais de alerta deve vigiar.",
        PDF + "2025/04/ebook-Cap%C3%ADtulo-HBPM.pdf", "fevereiro de 2024"),
    GuiaLiteracia("respiratoria", "Reabilitação Respiratória",
        "Exercícios para respirar melhor, soltar as secreções e ganhar resistência ao esforço.",
        PDF + "2025/04/ebook-Cap%C3%ADtulo-Reabilita%C3%A7%C3%A3o-Respirat%C3%B3ria.pdf", "janeiro de 2025"),
    GuiaLiteracia("seguranca-doente", "Segurança do Doente",
        "Identificação correta, prevenção de quedas, infeções e feridas, e o seu papel na própria segurança.",
        PDF + "2025/04/Seguran%C3%A7a-do-Doente.pdf", "dezembro de 2024"),
    GuiaLiteracia("primeiros-socorros", "Primeiros Socorros",
        "O que fazer até chegar ajuda: ligar 112, desmaios, engasgamento, queimaduras, hemorragias e fraturas.",
        PDF + "2025/05/Primeiros-Socorros_compressed-1.pdf", "abril de 2025"),
    GuiaLiteracia("envelhecimento", "Cuidar da pessoa idosa",
        "Como comunicar melhor com a pessoa idosa e estimular a memória no dia a dia.",
        PDF + "2025/05/O-cuidado-a-pessoa-no-processo-de-envelhecimento-Estrategias-de-Comunicacao-e-Estimulacao-Cognitiva.pdf", "julho de 2025"),
    GuiaLiteracia("testamento-vital", "Testamento Vital",
        "O que é, quem o pode fazer e como se regista no RENTEV. Não tem custos.",
        PDF + "2025/05/Testamento-Vital.pdf", "fevereiro de 2024"),
    GuiaLiteracia("ulceras", "Prevenção de Úlceras por Pressão",
        "Vigiar a pele, mudar de posição, usar almofadas e cuidar da higiene e da alimentação.",
        PDF + "2025/08/Prevencao-de-Ulceras-por-Pressao-UPP.pdf", "junho de 2025"),
    GuiaLiteracia("consulta-externa", "Consulta Externa",
        "Como se preparar para consultas e exames e os cuidados a ter antes e depois.",
        PDF + "2025/08/Consulta-Externa_Seguranca-e-Qualidade-nos-Cuidados_.pdf", "julho de 2025")
)

fun guiaLiteracia(id : String) : GuiaLiteracia =
    guiasLiteracia.firstOrNull { it.id == id } ?: guiasLiteracia.first()
