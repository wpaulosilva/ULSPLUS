package upca.example.healthsolutions.ulsplus.ui.contactos

// ROADMAP M2.3: números confirmados em fonte oficial.
// ULSBE: https://www.ulsbe.min-saude.pt/2017/12/31/contactos-gerais/ (atualizada a 27/06/2024, vista a 28/12/2026)
// 112 e SNS 24: números nacionais.
data class Contacto(
    val nome : String,
    val quando : String,
    val numero : String,
    val horario : String,
    val emergencia : Boolean = false
)

const val FONTE_CONTACTOS_ULSBE = "https://www.ulsbe.min-saude.pt/2017/12/31/contactos-gerais/"

val contactos = listOf(
    Contacto(
        nome = "Emergência",
        quando = "Perigo de vida: por exemplo, a pessoa não responde, não respira bem ou teve um acidente grave.",
        numero = "112",
        horario = "24 horas",
        emergencia = true
    ),
    Contacto(
        nome = "SNS 24",
        quando = "Está doente e não sabe se deve ir à urgência. Ligue antes de sair de casa.",
        numero = "808 24 24 24",
        horario = "24 horas"
    ),
    Contacto(
        nome = "Serviço de Urgência da ULSBE",
        quando = "Informações sobre um doente que está na urgência.",
        numero = "253 090 732",
        horario = "Atendimento permanente"
    ),
    Contacto(
        nome = "Consulta Externa da ULSBE",
        quando = "Dúvidas sobre consultas no hospital.",
        numero = "253 090 721",
        horario = "Das 08:00 às 19:30"
    ),
    Contacto(
        nome = "ULS de Barcelos/Esposende",
        quando = "Contacto geral do hospital.",
        numero = "253 809 200",
        horario = "Telefone geral"
    )
)
