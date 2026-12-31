# Pontos, medalhas e parceiros (ROADMAP M7.2 e M7.3)

## Como funcionam os pontos

- O utente ganha pontos ao acabar uma atividade. Cada atividade só dá pontos uma vez:

  | Atividade | Pontos |
  |---|---|
  | Quiz: Medicação | 20 |
  | Quiz: Evitar quedas | 20 |
  | A minha casa é segura? (checklist completa) | 20 |
  | Jogo da memória | 10 |

- Tomar a medicação **não** dá pontos, para ninguém tomar mais por causa dos pontos.
- O nível depende dos pontos ganhos: Iniciante (0), Aprendiz (20), Conhecedor (40) e Mestre da saúde (70). Trocar pontos não faz descer de nível.
- As medalhas vêm das atividades feitas.
- Os pontos estão no documento `users/{uid}`, nos campos `atividades`, `pontosAcumulados`, `trocas` e `pontosGastos`. As [regras](../firebase/firestore.rules) só deixam juntar uma atividade nova e somar exatamente os pontos dela. Uma troca só passa se o parceiro estiver ativo, se o custo for o do parceiro e se houver saldo. O utente não pode mudar os pontos à mão.
- Os valores estão em dois sítios que têm de ser iguais: `pontosDasAtividades()` nas regras e `PONTOS_ATIVIDADES` na app. O teste `PontosTest` confirma que são.

## Como a ULS acrescenta um parceiro

Até existir o painel web (M9.1), a ULS acrescenta os parceiros na consola do Firebase:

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

A app só lê os parceiros; não os pode criar nem mudar.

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
