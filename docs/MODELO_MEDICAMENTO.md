# Modelo de dados do medicamento (ROADMAP M4.1)

> **Proposta de 30/12/2026, a equipa confirma.** Classe: `models/Medicamento.kt`. Leitura: `repositories/MedicamentoRepository.kt`.

## Onde ficam os dados

| Dados | Onde | Quem escreve |
|---|---|---|
| Catálogo de medicamentos | Firestore, `medicamentos/{codigo}` | O importador (M4.2) ou a consola. As regras não deixam a app escrever |
| Medicação do utente | Firestore, `users/{uid}/medicacoes` (M5.1), com o `codigo` em `codigoMedicamento` | O utente |
| Cópia no telemóvel | Cache do próprio Firestore | Automático: o que já foi lido abre sem internet |

- Não se junta outra base de dados (`CONTRIBUTING.md`, ponto 2). A proposta (13.1) pede uma base local com os medicamentos mais usados: quando a pesquisa (M4.3) ler o catálogo, ele fica na cache do Firestore.
- A proposta fala numa Cloud Function que consulta o Infarmed. Só faz sentido se houver acesso programático autorizado. Até lá, a fonte é o catálogo importado, a alternativa que a proposta prevê.

## Campos

Um documento é **uma apresentação** (nome + dosagem + forma + tamanho da caixa), não um medicamento genérico.

| Campo | Tipo | Obrigatório | Significado |
|---|---|---|---|
| id do documento (`codigo`) | texto | sim | Número de registo nacional da apresentação, o `(714)` da caixa. Só os algarismos. Enquanto a caixa portuguesa não estiver confirmada, é o número europeu com `-` (`EU-1-11-691-001`) |
| `gtins` | lista de texto | sim, pode ser vazia | GTIN da caixa, o `(01)`. **Sempre 14 algarismos**: um EAN de 13 leva um `0` à esquerda |
| `numeroUe` | texto | não | Número da autorização europeia, como vem na caixa (`EU/1/11/691/001`) |
| `apresentacaoPt` | sim/não | sim | `true` se alguém confirmou esta caixa em Portugal. `false` = dados da EMA; **a apresentação pode não se vender em Portugal** |
| `nome` | texto | sim | Nome comercial, sem a dosagem |
| `substanciasAtivas` | lista de texto | sim | Uma entrada por substância, com o nome em português (usado no aviso de repetição, M5.2) |
| `forma` | texto | sim | Comprimido, xarope, ... |
| `dosagem` | texto | sim | Ex.: `500 mg` |
| `apresentacao` | texto | não | Ex.: `20 comprimidos` |
| `laboratorio` | texto | não | Titular da autorização |
| `indicacoes` | texto | não | Para que serve (RF04) |
| `comoTomar` | texto | não | Como se toma (RF04) |
| `precaucoes` | texto | não | Cuidados a ter (RF04) |
| `explicacaoSimples` | texto | não | Texto em linguagem simples (RF09) |
| `verificado` | sim/não | sim | Um profissional da ULSBE já reviu a `explicacaoSimples`. Se for `false`, a app não a deve mostrar |
| `fonte` | texto | sim | Nome da fonte |
| `fonteUrl` | texto | não | Ligação para a fonte ou para o folheto |
| `atualizadoEm` | data (Timestamp) | sim | Data dos dados na fonte, não a data em que foram importados |

Quando falta informação, o campo não se preenche. **Nunca inventar indicações, doses ou códigos.**

## Procurar pelo código da caixa

1. Procura o documento com esse id (número nacional).
2. Se não existir, procura em `gtins`.
3. Se não encontrar, devolve `null` e o utente escreve o nome.

Isto resolve a dúvida da M4.5 (NN ou GTIN no id): há caixas sem `(714)` e uma apresentação pode ter mais do que um GTIN. Depois de encontrar, a app guarda sempre o número nacional em `codigoMedicamento`.

## Exemplo (dados inventados)

O importador (M4.2, em [`dados/medicamentos`](../dados/medicamentos/README.md)) gera uma lista com este formato e converte `atualizadoEm` para Timestamp ao enviar.

```json
{
  "codigo": "0000001",
  "gtins": ["00000000000017"],
  "apresentacaoPt": true,
  "nome": "Medicamento A",
  "substanciasAtivas": ["Substância X"],
  "forma": "Comprimido",
  "dosagem": "500 mg",
  "apresentacao": "20 comprimidos",
  "verificado": false,
  "fonte": "Demonstração",
  "atualizadoEm": "2026-12-30"
}
```

## Por decidir

- Pedir ou não autorização ao Infarmed para usar o Infomed (a EMA já permite, ver a M4.2).
- Quem na ULSBE revê as explicações simples.
