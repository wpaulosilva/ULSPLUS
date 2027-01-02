package upca.example.healthsolutions.ulsplus.ui.contactos

// ROADMAP M2.3: números confirmados em fonte oficial.
// ULSBE: https://www.ulsbe.min-saude.pt/2017/12/31/contactos-gerais/ (atualizada a 27/06/2024, vista a 28/12/2026)
// Gabinete do Cidadão: https://www.ulsbe.min-saude.pt/2024/02/21/gabinete-do-cidadao-barcelos-esposende/
// (atualizada a 11/11/2026, vista a 31/12/2026). O email não vai: a página mostra dois endereços diferentes.
// 112 e SNS 24: números nacionais.
data class Contacto(
    val nome : String,
    val quando : String,
    val numero : String,
    val horario : String,
    val emergencia : Boolean = false,
    // ROADMAP M2.3: morada, quando a fonte oficial a indica
    val morada : String? = null
)

const val TEXTO_CONTACTOS = "Escolha para quem quer ligar. O telefone abre com o número já escrito."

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
        horario = "Telefone geral",
        morada = "Campo da República, Apartado 181, 4754-909 Barcelos"
    ),
    Contacto(
        nome = "Gabinete do Cidadão",
        quando = "Sugestões, reclamações ou elogios sobre o atendimento.",
        numero = "253 808 307",
        horario = "De segunda a sexta, das 09:00 às 12:30 e das 13:30 às 17:00. Fechado ao fim de semana e feriados.",
        morada = "Rua Dr. Abel Varzim, 4750-253 Barcelos"
    )
)

// ROADMAP M1.4: texto do «Ouvir» (a morada só se lê no ecrã)
fun textoOuvirContactos() : String =
    TEXTO_CONTACTOS + " " + contactos.joinToString(" ") { "${it.nome}: ${it.numero}. ${it.quando} ${it.horario.removeSuffix(".")}." }
