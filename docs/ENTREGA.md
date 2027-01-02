# Entrega à ULSBE (M10.3)

O RNF10 pede que o código, os conteúdos, o projeto Firebase e as contas nas lojas fiquem em nome da ULSBE, com a documentação. Este documento diz o que existe, o que falta passar e como confirmar.

**Estado em 02/01/2027:** nada foi ainda transferido. A app é uma versão de teste e não está pronta para utentes.

## Antes de chegar a utentes

- [ ] Política de privacidade. Ao criar a conta é obrigatório aceitá-la, mas o texto não existe e as palavras não abrem nada. A ULSBE escreve e aprova o texto, a equipa liga-o.
- [ ] Conteúdos de saúde aprovados pela ULSBE (M2.4). Ajuda, temas de segurança e quizzes são de demonstração.
- [ ] Regras do Firestore publicadas, região confirmada e App Check ativo ([Segurança](SEGURANCA.md)).
- [ ] Âmbito da resposta do CIMI registado e pesquisa do Infomed publicada (M4.0 e M4.5a).
- [ ] WhatsApp Business e mensagens aprovadas, ou função mantida desligada (M8.1 e M8.2).
- [ ] Testes em três telemóveis reais ([Desempenho](DESEMPENHO.md)).
- [ ] Declaração de acessibilidade publicada ([Acessibilidade](ACESSIBILIDADE.md)).

## Resultados dos testes

Tudo em emulador e com dados inventados. Nenhum telemóvel real foi testado nesta ronda.

| Testes | Data | Resultado |
| --- | --- | --- |
| Unitários da app | 02/01/2027 | 137 de 137 |
| No emulador Android 17 | 02/01/2027 | 249 de 249 |
| Regras do Firestore, com duas contas | 02/01/2027 | 20 de 20 |
| Aviso ao cuidador, com envio simulado | 02/01/2027 | 6 de 6 |
| Leitura do Infomed, com página inventada | 02/01/2027 | 4 de 4 |
| Importadores de medicamentos | 02/01/2027 | 23 de 23 |
| Tempos de abertura e da lista | 02/01/2027 | Dentro dos limites no emulador, ver [Desempenho](DESEMPENHO.md) |

O [guião de teste](TESTAR.md) explica como repetir.

## Versões

| App | |
| --- | --- |
| Versão | 1.0 (código 1) |
| Identificador | `upca.example.healthsolutions.ulsplus` |
| Android | mínimo 7.0 (API 24), alvo API 37 |
| Variantes | `debug`, `demo` e `medicao` para testes, `release` para publicar (reduzida e ofuscada, ainda sem assinatura) |

| Ferramenta ou biblioteca | Versão |
| --- | --- |
| Gradle / Android Gradle Plugin / Kotlin | 9.6.0 / 9.4.1 / 2.4.0 |
| JDK / Build Tools | 25 / 36.0.0 |
| Compose BOM / Navigation Compose | 2026.02.01 / 2.10.2 |
| Hilt / WorkManager | 2.60.1 / 2.11.2 |
| Firebase BOM (Auth, Firestore, Functions) | 35.1.0 |
| CameraX | 1.5.3 |
| ML Kit: códigos de barras / texto | 17.3.0 / 16.0.1 |
| OkHttp BOM / Coil | 5.5.0 / 3.6.3 |
| Functions: Node.js | 22 |
| cheerio / firebase-admin / firebase-functions | 1.2.0 / 14.7.0 / 7.4.1 |

As versões certas são sempre as de `src/gradle/libs.versions.toml`, `src/app/build.gradle.kts` e `functions/package-lock.json`.

**Identificador:** depois de publicada na Google Play, a app não pode mudar de identificador. O atual tem `example` e é de trabalho. A ULSBE deve escolher o definitivo antes da primeira publicação. Mudá-lo obriga a registar a app outra vez no Firebase e a gerar um novo `google-services.json`.

## Serviços e contas

| Serviço | Para quê | Hoje | Na entrega |
| --- | --- | --- | --- |
| GitHub `wpaulosilva/ULSPLUS` | Código e documentação | Conta pessoal de um membro da equipa | Transferir para uma conta da ULSBE |
| Firebase `ulsplus` | Contas, dados e funções | Responsável: [nome por indicar] | ULSBE proprietária, equipa removida |
| Faturação Google Cloud (plano Blaze) | Publicar as funções | Por associar | Conta da ULSBE, com alerta de orçamento |
| Google Play | Publicar a app | Sem conta registada no projeto | Conta de organização da ULSBE |
| WhatsApp Business | Aviso ao cuidador | Por obter | Conta e número da ULSBE |
| Infomed (INFARMED) | Pesquisa de medicamentos | Resposta positiva do CIMI, âmbito por registar | Autorização em nome da ULSBE |
| Site da ULSBE | Notícias | Leitura pública, sem conta | Sem mudança |
| Figma | Protótipo | Conta da equipa | Exportar ou transferir |

## Titularidade

| O quê | Origem | A confirmar |
| --- | --- | --- |
| Código da app, funções e scripts | Grupo 11: João Pereira, Paulo Silva, Vítor Rezende e Leonardo Costa, como na proposta | Conferir os autores com o histórico do Git, que tem outros nomes de utilizador. Não há licença nem acordo de cedência no repositório. Precisa de um documento assinado por todos os autores, depois de ver as regras do IPCA |
| Proposta, diagramas e protótipo | Grupo 11 | O mesmo acordo |
| Resumos da literacia | Escritos pela equipa a partir dos PDF da ULSBE | Revisão e aprovação da ULSBE |
| PDF e notícias | ULSBE, abertos a partir do site | Nada a transferir |
| Ajuda, temas de segurança e quizzes | Protótipo e equipa | Revisão e aprovação da ULSBE |
| Logótipo da ULSBE | ULSBE | Autorização de uso por escrito |
| Ícones e ilustrações | Acrescentados pela equipa, origem por registar | Autor e licença de cada um |
| Letra Nunito | The Nunito Project Authors, licença SIL Open Font License 1.1, segundo o próprio ficheiro | O texto da licença está na app, em Perfil › Licenças |
| Dados de medicamentos | EMA e Infomed | Condições de uso de cada fonte ([dados](../dados/medicamentos/README.md)) |
| Bibliotecas | Terceiros, com licença própria | Lista em Perfil › Licenças, refeita em cada compilação. Ver [Licenças das bibliotecas](#licenças-das-bibliotecas) |

### Licenças das bibliotecas

O plugin oficial da Google `oss-licenses-plugin` junta, ao compilar, a licença que cada biblioteca declara. A app mostra a lista em Perfil › Licenças, sem internet. Os textos completos da Apache 2.0 e da Nunito estão em `src/app/src/main/res/raw`.

- A lista completa só existe em `release` e `medicao`. Nas variantes `debug` e `demo` aparecem apenas a Nunito e a Apache 2.0, porque o plugin não a cria.
- Quase todas as bibliotecas usam a Apache 2.0. O leitor de caixas (ML Kit), os serviços Google Play, parte do Firebase e o Play Integrity seguem os termos de uso da Google, que quem publicar a app deve ler e aceitar.
- Algumas bibliotecas declaram só o endereço da licença. Nesses casos a app mostra a ligação, que precisa de internet.
- Os ícones e as ilustrações não estão na lista: falta saber de onde vieram.

## Passar cada coisa

### Código

1. Confirmar que `main` tem tudo e que os testes passam.
2. Marcar a versão entregue com uma etiqueta Git, por exemplo `v1.0`.
3. Transferir o repositório nas definições do GitHub para a conta da ULSBE. O histórico vai junto.
4. Rever quem fica com acesso.

### Firebase

1. Decidir se a ULSBE fica com o projeto de teste ou cria um de produção. É melhor um novo, para não levar contas e dados de teste.
2. Num projeto novo, escolher `europe-west1`. A região do Firestore não se muda depois.
3. Dar à ULSBE o papel de proprietário e associar a faturação dela.
4. Publicar as regras de `firebase/firestore.rules` e as funções, como no [README](../README.md#publicar-a-função).
5. Confirmar que a ULSBE entra e gere tudo. Só depois retirar a equipa.
6. Criar os administradores em `admins/{uid}` na consola.

### Chaves

O `google-services.json`, a chave de assinatura e as palavras-passe não estão no Git. Passam-se por um meio seguro, nunca por email ou chat. A chave de assinatura deve ser criada pela ULSBE, que a guarda com cópia: sem ela pode não ser possível publicar atualizações. Guardar também o `mapping.txt` de cada versão publicada ([Segurança](SEGURANCA.md)).

### Loja

1. A ULSBE cria a conta de organização e a ficha da app.
2. A ficha precisa da política de privacidade, da declaração sobre os dados recolhidos e da ligação para a declaração de acessibilidade.
3. Publicar primeiro em teste interno.

## Lista final

A entrega fica feita quando a ULSBE confirmar cada linha.

| Item | Entregue por | Recebido por | Data |
| --- | --- | --- | --- |
| Repositório em nome da ULSBE | | | |
| App compilada pela ULSBE a partir do código | | | |
| Projeto Firebase em nome da ULSBE | | | |
| Faturação e alertas | | | |
| Conta da loja e chave de assinatura | | | |
| Conteúdos aprovados | | | |
| Acordo de cedência assinado pelos autores | | | |
| Autorizações do logótipo, imagens e dados | | | |
| Política de privacidade e declaração de acessibilidade publicadas | | | |
| Documentação: README, proposta e pasta `docs/` | | | |
| Acessos da equipa retirados | | | |
