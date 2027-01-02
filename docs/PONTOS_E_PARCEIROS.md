# Pontos, medalhas, quizzes e parceiros (ROADMAP M7.1, M7.2 e M7.3)

## Como funcionam os pontos

- O utente ganha pontos assim (cada coisa só conta uma vez):

  | Atividade | Pontos |
  |---|---|
  | Cada resposta certa num quiz | 5 |
  | A minha casa é segura? (checklist completa) | 20 |
  | Jogo da memória | 10 |

- Tomar a medicação **não** dá pontos, para ninguém tomar mais por causa dos pontos.
- O nível depende dos pontos ganhos: Iniciante (0), Aprendiz (15), Conhecedor (30) e Mestre da saúde (50). Trocar pontos não faz descer de nível.
- As medalhas vêm das atividades feitas.
- Os pontos estão no documento `users/{uid}`, nos campos `atividades`, `pontosAcumulados`, `trocas` e `pontosGastos`. As [regras](../firebase/firestore.rules) só deixam juntar uma atividade nova e somar exatamente os pontos dela. Uma troca só passa se o parceiro estiver ativo, se o custo for o do parceiro e se houver saldo. O utente não pode mudar os pontos à mão.
- Os valores estão em dois sítios que têm de ser iguais: `pontosDasAtividades()` e `pontosPorPergunta()` nas regras, e `PONTOS_ATIVIDADES` e `PONTOS_POR_PERGUNTA` na app. O teste `PontosTest` confirma que são.
- Uma resposta certa fica guardada como `quiz_{quiz}_{n}` (por exemplo `quiz_quedas_0`). As regras confirmam que o quiz existe e tem essa pergunta.

## Como a ULS acrescenta ou muda um quiz

Os quizzes estão na coleção `quizzes` do Firestore (um documento por quiz). Até existir o portal (M9.1), a ULS muda-os na consola do Firebase:

1. Abrir **Firestore Database** no projeto `ulsplus` e a coleção `quizzes`.
2. Para um quiz novo, **Adicionar documento**. O id só pode ter letras minúsculas, números e «-», por exemplo `vacinas`. Não se deve mudar depois, porque os pontos de cada pergunta ficam ligados a ele.
3. Preencher os campos:

   | Campo | Tipo | Exemplo |
   |---|---|---|
   | `titulo` | string | Quiz: Vacinação |
   | `ativo` | boolean | true (aparece na app) |
   | `ordem` | number (inteiro) | 30 (lugar na lista) |
   | `ilustracao` | string | CASA, CALCADO, NOITE, BANHO, LEVANTAR ou MEDICAMENTO |
   | `guia` | string | id do guia de literacia, por exemplo `vacinacao` |
   | `perguntas` | array | uma entrada por pergunta (até 20) |
   | `fonte` | string (opcional) | Fonte: ULSBE, aprovado em março de 2027. Aparece no fim do quiz. Sem este campo, a app diz que é conteúdo de demonstração |

4. Cada entrada de `perguntas` é um **map** com:

   | Campo | Tipo | Exemplo |
   |---|---|---|
   | `pergunta` | string | O texto da pergunta |
   | `respostas` | array de strings | 2 a 4 respostas |
   | `certa` | number (inteiro) | posição da resposta certa: 0 é a primeira, 1 a segunda… |
   | `explicacao` | string | Aparece depois de responder |

5. Para tirar um quiz da app, mudar `ativo` para `false`. Uma pergunta com erros (por exemplo `certa` fora das respostas) não aparece; o resto do quiz continua a funcionar.

Na app, os quizzes ativos aparecem no Aprender. Sem internet, ou se não houver quizzes no Firestore, a app usa os quizzes que já traz. Os 2 quizzes da app já estão carregados no Firestore (`medicacao` e `quedas`).

As regras já deixam escrever quizzes e parceiros a contas de administrador (`admins/{uid}`), para o portal futuro. Pela consola não é preciso: a consola não passa pelas regras.

## Como a ULS acrescenta um parceiro

Até existir o portal (M9.1), a ULS acrescenta os parceiros na consola do Firebase:

1. Abrir **Firestore Database** no projeto `ulsplus`.
2. Na coleção `parceiros`, escolher **Adicionar documento**. O id pode ser um nome curto, por exemplo `farmacia-centro`.
3. Preencher os campos:

   | Campo | Tipo | Exemplo |
   |---|---|---|
   | `nome` | string | Nome do parceiro |
   | `descricao` | string | O que o utente recebe, por exemplo «10% de desconto em produtos de higiene» |
   | `localidade` | string (opcional) | Barcelos |
   | `pontos` | number (inteiro) | 30 |
   | `ativo` | boolean | true |

4. Para retirar um parceiro, mudar `ativo` para `false`. As trocas já feitas ficam no histórico do utente.

Para experimentar a troca há 3 parceiros de teste (`teste-farmacia`, `teste-otica` e `teste-ginasio`, com `teste: true`). Não são parceiros reais: devem ser desligados antes de a app chegar aos utentes.

A app só lê os parceiros e os quizzes; não os pode criar nem mudar.

## Na troca

O utente confirma a troca e recebe um código de 8 letras e números, que mostra no parceiro. O código e a data ficam em «As minhas trocas». A ULS pode confirmar um código na consola, no campo `trocas` do utente.

## Cuidados antes de juntar parceiros

- A publicidade de medicamentos ao público tem regras próprias, e a de medicamentos sujeitos a receita médica é proibida. Os descontos devem ser em produtos e serviços como higiene, ortopedia ou rastreios, não em medicamentos.
- A ULS é uma entidade pública: a escolha dos parceiros e a publicidade na app devem ser aprovadas pela ULS.

## Publicar as regras

As regras do repositório estão em [firebase/firestore.rules](../firebase/firestore.rules). Para as publicar: Firebase Console > Firestore Database > **Regras** > colar o ficheiro > **Publicar**. Os testes das regras correm no emulador local:

```
npx firebase-tools emulators:exec --project demo-ulsplus --config firebase/demo.json --only firestore "node firebase/regras.test.cjs"
```
