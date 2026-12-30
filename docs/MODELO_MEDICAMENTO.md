# Modelo de dados do medicamento (ROADMAP M4.1)

> **Proposta de 30/12/2026, a equipa confirma.** Classe: `models/Medicamento.kt`. Leitura: `repositories/MedicamentoRepository.kt`.

## Onde ficam os dados

| Dados | Onde | Quem escreve |
|---|---|---|
| Catálogo de medicamentos | Firestore, `medicamentos/{codigo}` | O importador (M4.2) ou a consola. As regras não deixam a app escrever |
| Medicação do utente | Firestore, `users/{uid}/medicacoes` (M5.1), com o `codigo` em `codigoMedicamento` | O utente |
| Cópia no telemóvel | Cache do próprio Firestore | Automático: o que já foi lido abre sem internet |

- Não se junta outra base de dados (`CONTRIBUTING.md`, ponto 2). A proposta (13.1) pede uma base local com os medicamentos mais usados: quando a pesquisa (M4.3) ler o catálogo, ele fica na cache do Firestore.
- A pesquisa na lista usa o catálogo importado. A consulta remota prevista para a identificação de uma caixa está descrita abaixo.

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
| `atualizadoEm` | data (Timestamp) | sim | Data dos dados na fonte, não a data em que foram importados. No Infomed, o dia da consulta |
| `nomePesquisa` | texto | sim | Nome, dosagem e forma em minúsculas e sem acentos (`benuron 500 mg comprimido`). Escrito pelo `enviar.py` |
| `substanciaPesquisa` | texto | sim | Substâncias ativas no mesmo formato. A pesquisa (M4.3) pede ao Firestore as fichas cujo nome ou substância começa pelo que o utente escreveu |

Quando falta informação, o campo não se preenche. **Nunca inventar indicações, doses ou códigos.**

## Identificar uma caixa (M4.5 e M4.6)

**M4.5** — A app envia o número nacional à função `consultarMedicamento` e apresenta o resultado no formulário. A equipa confirmou a leitura do DataMatrix e a introdução manual do NN num Android físico com a função local. A publicação e a validação sem USB estão pendentes em M4.5a.

**Pesquisa** — A equipa recebeu uma resposta positiva do CIMI. Confirmar os usos abrangidos em [M4.0](../ROADMAP.md#m4--catálogo-e-identificação) antes de publicar a consulta à [pesquisa avançada do Infomed](https://extranet.infarmed.pt/INFOMED-fo/pesquisa-avancada.xhtml). A tabela devolve o nome, a substância ativa, a forma, a dosagem e o titular da autorização. A app usa o NN pesquisado para identificar a apresentação. Os campos ausentes ficam vazios.

1. Ler a caixa no telemóvel. Enviar apenas os campos necessários à consulta. A fotografia, o número de série, o lote, a validade e a medicação do utente ficam fora do pedido.
2. Usar o número de registo nacional introduzido pelo utente ou lido no campo `(714)` do DataMatrix. Se só houver o GTIN `(01)`, procurar uma correspondência confirmada com o número nacional. O formulário não tem campo GTIN. Sem correspondência, pedir o número nacional ou ler o texto da caixa.
3. Na fotografia, o ML Kit lê o texto no telemóvel e a app elimina a imagem temporária. O utente revê o NN, o nome, a dosagem e a forma. Sem NN, a função pesquisa pelo nome e pela forma quando reconhecida. A app ordena a primeira página de resultados pelo nome, dosagem e forma e pede a escolha da ficha. A pesquisa por nome não devolve o número de registo da embalagem. Para a identificar pelo NN, o utente pode introduzi-lo manualmente.
4. Se a consulta remota falhar, faltar ligação ou não houver resultados, pesquisar no catálogo Firestore e na sua cache. Identificar a fonte da ficha apresentada. Se a cache estiver vazia, indicar que a pesquisa ficou por concluir.
5. Se faltar uma identificação segura, permitir a entrada manual. Enquanto o formulário estiver aberto, repetir a consulta pendente quando a ligação voltar. A revisão do alerta por substância ativa pertence à M5.2.

Os resultados de pesquisa identificam o medicamento. As explicações em linguagem simples continuam sujeitas a revisão pela ULSBE. Se faltar um campo, deixá-lo vazio.

## Importação

O [importador](../dados/medicamentos/README.md) converte `atualizadoEm` para Timestamp ao enviar. O catálogo do Infomed (`infomed.py`) tem uma ficha por embalagem comercializada e fica fora do Git. A [lista de apresentações da EMA](../dados/medicamentos/medicamentos.json) contém os dados disponíveis para a pesquisa local.

## Por decidir

- Quem na ULSBE revê as explicações simples.
