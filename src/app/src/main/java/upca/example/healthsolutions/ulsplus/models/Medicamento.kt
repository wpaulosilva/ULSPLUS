package upca.example.healthsolutions.ulsplus.models

import com.google.firebase.Timestamp

// ROADMAP M4.1: ficha de uma apresentação de um medicamento (medicamentos/{codigo}, só de leitura na app).
// O significado de cada campo e o formato para o importador (M4.2) estão em docs/MODELO_MEDICAMENTO.md.
data class Medicamento (
    // id do documento: número de registo nacional da apresentação, o (714) da caixa,
    // ou o número europeu («EU-1-11-691-001») enquanto ninguém confirmar a caixa portuguesa
    var codigo : String? = null,
    // GTIN da caixa, o (01), sempre com 14 algarismos; a mesma apresentação pode ter mais do que um
    var gtins : List<String> = emptyList(),
    // ROADMAP M4.2: número da autorização europeia e se já foi confirmada numa caixa portuguesa
    var numeroUe : String? = null,
    var apresentacaoPt : Boolean = false,
    var nome : String? = null,
    var substanciasAtivas : List<String> = emptyList(),
    var forma : String? = null,
    var dosagem : String? = null,
    var apresentacao : String? = null,
    var laboratorio : String? = null,
    // RF04: para que serve, como se toma e cuidados a ter
    var indicacoes : String? = null,
    var comoTomar : String? = null,
    var precaucoes : String? = null,
    // RF09: só se mostra ao utente se um profissional já a reviu (verificado)
    var explicacaoSimples : String? = null,
    var verificado : Boolean = false,
    // de onde vieram os dados e de quando são
    var fonte : String? = null,
    var fonteUrl : String? = null,
    var atualizadoEm : Timestamp? = null,
    // ROADMAP M4.3: o importador escreve o nome e a substância em minúsculas e sem acentos,
    // para a pesquisa pedir ao Firestore só as fichas que começam pelo que o utente escreveu
    var nomePesquisa : String? = null,
    var substanciaPesquisa : String? = null,
)
