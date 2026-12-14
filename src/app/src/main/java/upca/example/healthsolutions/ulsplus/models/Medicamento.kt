package upca.example.healthsolutions.ulsplus.models

data class Medicamento (
    var codigo : String? = null,
    var nome : String? = null,
    var forma : String? = null,
    var dosagem : String? = null,
    var laboratorio : String? = null,
    var indicacoes : String? = null,
    var explicacaoSimples : String? = null,
    var verificado : Boolean = false,
)
