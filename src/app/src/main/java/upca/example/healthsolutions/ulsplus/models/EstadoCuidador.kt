package upca.example.healthsolutions.ulsplus.models

// ROADMAP M8.1: o cuidador só recebe avisos quando está «ativo». Quem muda para «ativo» ou
// «parou» é o servidor: depois da primeira mensagem e quando o cuidador responde «PARAR».
enum class EstadoCuidador {
    porContactar,
    ativo,
    parou
}
