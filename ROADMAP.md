# ULS+ — Roadmap e checklist da equipa

> **Versão de planeamento:** 2026-12-12 · **Projeto:** [wpaulosilva/ULSPLUS](https://github.com/wpaulosilva/ULSPLUS) · **Aplicação:** Android nativa, Kotlin + Jetpack Compose + Firebase.
>
> **Fonte funcional:** a versão mais recente da proposta em [`docs/Proposta_de_Sistema_G11.pdf`](docs/Proposta_de_Sistema_G11.pdf), os diagramas em [`docs/`](docs/) e os requisitos fornecidos pela ULSBE. **Fonte visual:** [Figma Make — Literacia ULSBE para Todos](https://www.figma.com/make/WdL0lsEWqSfLzA0SZEwAVH/Literacia-ULSBE-para-Todos?t=OEdrla1YYnBYlYO2-1&preview-route=%2Flogin).
>
> **Nota de validação:** os XMI dos casos de uso identificam RF01–RF25, mas há diferenças entre documentos/versões. Antes de finalizar cada feature, conferir o requisito na proposta PDF/DOCX mais recente. O ficheiro Figma não estava acessível para inspeção direta na auditoria inicial: obter capturas/export das páginas relevantes quando se inicia a tarefa, sem inventar comportamentos.

## Como usar este roadmap

- Cada elemento `- [ ]` é uma tarefa selecionável. Antes de começar, abrir um **GitHub Issue** com o ID e título; indicar responsável e deixar um comentário `Em curso: @utilizador`. Não é preciso criar uma ferramenta externa de gestão.
- `P0` = necessário para um MVP demonstrável; `P1` = completar fluxos previstos no relatório; `P2` = extensão/integração futura. São **prioridades de implementação propostas**, não uma transcrição das prioridades oficiais do relatório.
- `Dep.:` refere tarefas cuja interface/dados devem existir antes da integração; **pode-se desenvolver UI com dados de demonstração em paralelo**, desde que o contrato de dados esteja acordado.
- `Feita` significa **PR aprovado e merged na `main` + build + teste manual**. Código existente noutro branch não equivale a concluído.
- Ao fechar cada tarefa: acrescentar ao Issue/PR uma captura do ecrã face ao Figma, ficheiros alterados, evidência de testes, riscos/decisões e referências aos requisitos.
- **Responsáveis:** ficam por atribuir; o colega escolhe uma tarefa e combina primeiro alterações em componentes/contratos partilhados.

## Estado em 29/12/2026 (resumo para a equipa)

> Tudo o que está marcado `[x]` ou «em curso» está no branch **`feature/inicio-login`** (último commit `10ae18b`), com build e testes a passar (27 testes unitários e 31 no emulador). **Ainda não há PR para a `main`**: pela regra acima, só fica «Feita» depois do PR aprovado e merged. Os pormenores de cada ponto estão na nota «Estado» da tarefa.

**Feito no branch (falta PR):**

| Tarefa | O que há na app |
|---|---|
| M1.3 Perfil e sessão | Perfil com nome/email, «Sair da conta» com confirmação, sessão única via `LoginRepository` |
| M2.1 Pesquisa de dúvidas | «Preciso de ajuda»: tópicos com pesquisa, resultados e detalhe |
| M2.2 Guia de consultas | Como marcar/desmarcar, com «Ligar» e «Ouvir» (sem integração hospitalar) |
| M2.3 Ajuda e contactos | Botão «Emergência 112», «Contactos úteis» (112, SNS 24, ULSBE) com fonte oficial |
| M3.1 Temas de segurança | 4 temas do Figma, mosaico «Evitar quedas», cartões que viram, «Ouvir» |
| M3.3 Perguntas ao profissional | Escrever ou ditar, guardar no telemóvel e «Mostrar ao profissional» |
| M7.1 Quizzes | Separador «Aprender»: guia em destaque e 2 quizzes com explicação e resultado |
| M8.1 Cuidadores | Perfil → «Os meus cuidadores»: guardar no telemóvel, «Ligar», «Apagar» (sem envio de mensagens) |

**Em curso:**

| Tarefa | O que falta |
|---|---|
| M1.2 Recuperação de conta | Confirmar que o email de recuperação chega |
| M1.4 Acessibilidade | Ecrãs de login/registo e uma volta completa com TalkBack |
| M2.4 Catálogo de conteúdo | Guias de Literacia da ULSBE já ligados; falta modelo com data de revisão |
| M3.2 Formatos acessíveis | Feito «A minha casa é segura?»; faltam vídeos (licença) e testes sem rede/voz |
| M5.1 Medicação | Lista, adicionar/editar/apagar em `users/{uid}/medicacoes`; falta ler o código da caixa / lista (M4) |
| M5.3 Tomas e histórico | Tomas dos próximos 7 dias em `users/{uid}/tomas`; falta `naoConfirmada` e ecrã de histórico |
| M6.1 Lembretes | Alarme + notificação «Hora da medicação»; falta testar com conta num telemóvel real |
| M6.2 Adiar e confirmar | «Tomei» e «Adiar 10 minutos» na notificação; falta decidir repetições |

**Por fazer:** M0.1–M0.5 (integração, ambiente, regras Firebase, contratos, documentação), M1.1 (registo do PR #1), M2.5 Notícias, M3.4 Entretenimento, **M4.1–M4.7 Catálogo de medicamentos e DataMatrix (o maior bloco)**, M5.2 Substância repetida, M5.4 Offline, M6.3 Testes de lembretes reais, M7.2–M7.3 Pontos e prémios, M8.2 Avisos a cuidador, M9.1–M9.2 Gestão e estatísticas, M10.1–M10.3 Testes, privacidade e README.

**Decisões tomadas no branch (para a equipa confirmar):**
- Modelo `Medicacao`: juntei o campo `nome` (quando o utente escreve o nome sem catálogo) e `diasSemana` usa 7 caracteres de segunda a domingo (ex.: `1111100`).
- Perguntas, cuidadores e a checklist ficam só no telemóvel (SharedPreferences); as regras do Firestore não foram mudadas nem publicadas.
- Conteúdos tirados do Figma (quizzes, checklist, cartões) estão marcados no código como demonstração, a validar pela ULSBE.

## M0 — Tornar o projeto integrável (executar primeiro)

- [ ] **M0.1 · P0 · Validar e integrar o trabalho inicial** — Rever [PR #1](https://github.com/wpaulosilva/ULSPLUS/pull/1) (`feature/login-navegacao`), atualizar a branch contra `main`, resolver conflitos com os relatórios atualizados e testar a compilação. **Não fechar sem executar o APK**, percorrer login/registo/logout/navegação, e verificar o Figma. Não substituir silenciosamente os DOCX/PDF recentes da `main`. **Dep.: nenhuma.** Responsável: ____
- [ ] **M0.2 · P0 · Ambiente reproduzível** — Confirmar Android Studio, SDK, Gradle Wrapper, JDK/Gradle toolchain, dispositivo físico ou emulador; registar versões efetivamente testadas. Instruir como obter `src/app/google-services.json` de forma privada e abrir **`src/`**, não a raiz, no Android Studio. Documentar `cd src; .\gradlew.bat :app:assembleDebug` (Windows) / `./gradlew :app:assembleDebug` (Linux/macOS). **Dep.: M0.1.** Responsável: ____
- [ ] **M0.3 · P0 · Rever Firebase e segurança de dados** — Verificar o projeto `ulsplus`, Authentication, Firestore, regras publicadas, permissões de teste e ambiente sem dados clínicos reais. As regras atuais protegem `role` em update, mas **não impedem alteração arbitrária de `pontos`**. Fechar essa falha antes de pontos/prémios; verificar outras coleções à medida que são adicionadas. Testar acesso a documentos de outros utilizadores. **Dep.: M0.1, M0.2.** Responsável: ____
- [ ] **M0.4 · P0 · Contratos partilhados e base visual** — Confirmar nomes das quatro rotas (`inicio`, `seguranca`, `medicacao`, `aprender`), paleta/tipografia/componentes Compose, estados (`loading/erro/vazio/sucesso`) e interfaces mínimas dos repositórios. Capturar e guardar referências dos ecrãs Figma no `docs/` (sem publicar conteúdo privado sem permissão). **Dep.: M0.1.** Responsável: ____
- [ ] **M0.5 · P0 · Alinhar documentação e âmbito V1** — Comparar a proposta PDF/DOCX de 12/12/2026, o README, os XMI/diagramas e o Figma; registar quaisquer divergências (incluindo RF e fluxos de consultas, cuidados e administração). Atualizar README (ano letivo, estrutura real, passos de configuração). **Dep.: nenhuma; executar antes de aceitar funcionalidades contraditórias.** Responsável: ____

## M1 — Contas, sessão e acessibilidade transversal

- [ ] **M1.1 · P0 · Registo/autenticação Firebase** — Aproveitar `LoginRepository`, `LoginViewModel`, `RegisterViewModel` e ecrãs já propostos no PR #1. Validar nomes, telefone, data de nascimento, erros, loading, desativação de duplo clique e sessão após reiniciar. **Dep.: M0.1–M0.3.** Responsável: ____
- [ ] **M1.2 · P1 · Política de identidade e recuperação de conta** — Escolher e documentar autenticação demo por telefone convertido em email interno **ou** autenticação verificável (telefone/SMS ou email real); provar fluxo de recuperação/reset. A conversão atual **não prova a posse do número** e não suporta reset normal por email. Não usar contas de pacientes reais enquanto isto estiver por resolver. **Dep.: M1.1.** Responsável: ____ **Estado (28/12/2026):** em curso. Decisão: email real (a conta já é criada com email). «Esqueci-me da palavra-passe» envia o email do Firebase e mostra a mesma mensagem quer a conta exista ou não. Testado no emulador: aviso sem email e erro sem internet/Firebase. **Falta testar o envio do email com o Firebase real.**
- [x] **M1.3 · P0 · Perfil e sessão partilhados** — Fonte única do utilizador autenticado, loading/erro, leitura de `users/{uid}`, logout, navegação protegida, tratamento de documento inexistente e testes. **Dep.: M1.1.** Responsável: ____ **Estado (28/12/2026, branch feature/inicio-login):** ecrã «O meu perfil» (toque no avatar do Início) lê `users/{uid}` com loading/erro, mostra «Utente» se o documento não tiver nome, e «Sair da conta» com confirmação, que volta ao início e limpa o histórico (testado na app real). O `LoginRepository` é a fonte única da sessão (`uidAtual`, `emailAtual`, `logout`), usada pelo `MainActivity`, `InicioViewModel` e `PerfilViewModel`; já não há `Firebase.auth` espalhado pelos ecrãs.
- [ ] **M1.4 · P0 · Acessibilidade nas quatro áreas** — Texto legível e escalável, contraste, alvos de toque grandes, TalkBack, ícones com descrição quando necessária, leitura áudio opcional, erros em português claro; comparar ecrãs com Figma em telemóvel. **Dep.: M0.4; tarefa transversal.** Responsável: ____ **Estado: em curso (28/12/2026, branch feature/inicio-login).** Revistos com letra a 130% e 150% no emulador os ecrãs Início, Ajuda, Consultas, Literacia, Perguntas, Perfil, Contactos e Segurança. Corrigido: botões com altura fixa passaram a crescer com o texto; temas de Segurança mostram um cartão por linha com letra grande; palavras compridas do Início dividem-se com hífen em português; o texto da barra de baixo cresce só até 125% para caber. TalkBack: «←» lê-se «Voltar», a barra de baixo já não lê o nome duas vezes, o botão verde da pesquisa da Ajuda tem nome e fecha o teclado. Testes: `AcessibilidadeTest` (4). Contraste (WCAG AA 4,5:1) verificado nas cores destes ecrãs: só o coral do texto das Consultas falhava (3,98) e foi escurecido. Falta: ecrãs de login/registo e uma passagem completa com TalkBack ligado.

## M2 — Início, dúvidas, consultas e contactos

- [x] **M2.1 · P0 · Início com pesquisa de dúvidas** — Substituir `ComingSoonCard` por lista pesquisável de perguntas/respostas, categorias e detalhe; suportar pesquisa sem resultados. Começar com conteúdos demonstrativos **claramente assinalados** e depois migrar para conteúdos verificados. **Dep.: M0.4; integração com M2.4.** Responsável: ____ **Estado (28/12/2026, branch feature/inicio-login):** ecrã Ajuda igual ao Figma (pesquisa sem acentos em todos os temas, 4 temas, tópicos que abrem/fecham, «Ouvir», texto quando não há resultados), aberto pelo cartão «Ajuda» e por «Preciso de ajuda». Conteúdo do Figma marcado como demonstração. Testes: `AjudaViewStateTest` (4) e `AjudaViewTest` (4, no emulador).
- [x] **M2.2 · P1 · Guia de consultas (sem integração hospitalar)** — Instruções para marcar/desmarcar consultas, contactos e passos. **Não afirmar que a app consulta ou cancela marcações reais** sem integração confirmada. Decisão do responsável: só guias ou registo privado de consultas inseridas manualmente, conforme o SRS atual. **Dep.: M2.4.** Responsável: ____ **Estado (28/12/2026, branch feature/inicio-login):** decisão = só guias. Ecrã «Marcar e desmarcar consultas» igual ao Figma (2 cartões com 3 passos, «Ligar» que abre o marcador com o número já escrito, «Ouvir» e a nota «A marcação faz-se noutra aplicação ou por telefone»), aberto pelo cartão «Consultas» do Início. O número 253 809 200 é o do Figma e **tem de ser confirmado** (M2.3). Testes: `ConsultasViewTest` (2, no emulador).
- [x] **M2.3 · P0 · “Preciso de ajuda” e contactos** — Confirmar telefones e horários em fonte oficial, abrir o marcador com `ACTION_DIAL`, escolher comportamento sem aplicação de telefone e tornar explícito quando contactar SNS 24 vs emergência. O número presente no código é provisório até validação. **Dep.: M0.4.** Responsável: ____ **Estado (28/12/2026, branch feature/inicio-login):** números confirmados no site oficial da ULSBE (página «Contactos Gerais», atualizada a 27/06/2024): geral 253 809 200, Urgência 253 090 732 (permanente), Consulta Externa 253 090 721 (08:00–19:30); mais 112 e SNS 24 (808 24 24 24). Ecrã «Contactos úteis» (a partir da Ajuda e do Perfil) diz quando usar cada um. O botão vermelho do Início é agora «Emergência 112». Todos usam `ACTION_DIAL` (o utente confirma a chamada) e, sem aplicação de telefone, aparece uma mensagem com o número. Testes: `ContactosTest` (1) e `PerfilContactosViewTest` (no emulador).
- [ ] **M2.4 · P1 · Catálogo de conteúdo institucional** — Modelo de tópico/notícia/fonte/data de revisão, armazenamento local **ou** Firestore, conteúdos da ULSBE apenas com autorização/referência, pesquisa e estado desatualizado. Os documentos em `docs/ConteudoULS/` são referências e **não** prova de integração com sistemas ULSBE. **Dep.: M0.3.** Responsável: ____ **Estado: em curso (28/12/2026).** Ecrã «Literacia em Saúde» com os 14 capítulos do e-book da ULSBE (resumo curto, «Ler guia» abre o PDF oficial, «Ouvir»); fonte e data na página da ULSBE. Os temas de Segurança ligam ao capítulo certo. Falta o modelo com data de revisão.
- [ ] **M2.5 · P1 · Notícias ULSBE** — Lista, detalhe, fonte/ligação e data; decidir entre notícias locais curadas ou feed oficial verificável. Evitar scraping não autorizado. **Dep.: M2.4.** Responsável: ____

## M3 — Segurança, aprendizagem informativa e multimédia

- [x] **M3.1 · P0 · Temas de segurança** — Ecrãs com quedas, identificação inequívoca, medicação segura, exames e cirurgia, com conteúdo claro e fontes; estes títulos já são placeholders em `SegurancaView`. **Dep.: M0.4, M2.4.** Responsável: ____ **Estado (28/12/2026, branch feature/inicio-login):** separador «Segurança» igual ao Figma: lista dos 4 temas com as ilustrações do protótipo (vetores), mosaico «Evitar quedas» (6 quadrados), página de Identificação / Medicação / Exames e cirurgias e cartões que viram (pergunta ↔ resposta), tudo com «Ouvir». Conteúdo do Figma marcado como demonstração. Testes: `CartoesViewModelTest` (4) e `SegurancaViewTest` (4, no emulador). **Ficou de fora (no Figma são só exemplo):** vídeos (M3.2, falta licença), checklist «A minha casa» (M7.1) e os atalhos «Vou ser operado» / «Vou ter alta».
- [ ] **M3.2 · P1 · Formatos acessíveis** — Cartões/flashcards, ilustrações, vídeos se houver licença e opção “Ouvir” com TTS/áudio; testar sem rede e serviços de voz ausentes. **Dep.: M3.1, M1.4.** Responsável: ____ **Estado (29/12/2026, em curso):** já há cartões que viram (M3.1), «Ouvir» em todos os ecrãs e a lista «A minha casa é segura?» (Evitar quedas → botão verde): 6 pontos do Figma, «X de 6 verificados», «Ouvir», «Recomeçar» e guia da ULSBE; os pontos ficam guardados no telemóvel (`ChecklistRepository`). Conteúdo do Figma, a validar pela ULSBE. **Falta:** vídeos (licença) e testar sem rede / sem voz.
- [x] **M3.3 · P1 · Perguntas ao profissional / tópicos de ajuda** — Definir se são perguntas **para guardar e mostrar presencialmente** ou envio real (este último requer entidade responsável, canal e consentimento). Nunca apresentar uma mensagem como enviada a profissional se não houver backend real. **Dep.: M2.4.** Responsável: ____ **Estado (28/12/2026, branch feature/inicio-login):** decisão = **guardar e mostrar presencialmente**, como no Figma. Ecrã «Perguntas ao profissional» (cartão do Início): escrever ou «Ditar» (reconhecimento de voz do Android), «Guardar pergunta», lista com data e «Apagar», e «Mostrar ao profissional» em letra grande (no Figma era um PDF). As perguntas ficam **só no telemóvel** (`PerguntasRepository`, SharedPreferences): nada é enviado e o Firestore não muda. Testes: `PerguntasTest` (2) e `PerguntasViewTest` (3, no emulador).
- [ ] **M3.4 · P2 · Entretenimento educativo adicional** — Só depois de conteúdos essenciais e quizzes; sem dados clínicos inventados. **Dep.: M3.1, M7.1.** Responsável: ____

## M4 — Catálogo de medicamentos, DataMatrix e origem de dados

- [ ] **M4.1 · P0 · Modelo e fonte de dados de medicamento** — Acordar campos: ID interno, nome, apresentação, dosagem, forma, substâncias ativas, identificadores (`NN`/número de registo, `GTIN` quando disponíveis), indicações, precauções, fonte, versão/data. Definir o que fica local, Firestore ou ficheiro exportado pelo ETL. **Dep.: M0.4; pode avançar em paralelo com UI.** Responsável: ____
- [ ] **M4.2 · P0 · Dataset inicial reproduzível/ETL** — Implementar importação de dados públicos **com reutilização permitida** (p. ex., ficheiros EMA relevantes) e um conjunto reduzido de correspondências portuguesas `NN ↔ medicamento` verificadas manualmente. Guardar script, instruções, data, licença/origem e dados de teste; diferenciar medicamentos EMA vs apresentações portuguesas. **Não assumir API REST Infomed pública nem redistribuir scraping em massa sem verificar condições**. **Dep.: M4.1.** Responsável: ____
- [ ] **M4.3 · P0 · Pesquisa manual e ficha de medicamento** — Pesquisar por nome e apresentar resultados, substância, dosagem e indicação com fonte/data; tratar homónimos e diferentes dosagens/apresentações, zero resultados, conteúdo incompleto e dados antigos. **Dep.: M4.1, M4.2 (pode usar repositório mock).** Responsável: ____
- [ ] **M4.4 · P0 · Leitor DataMatrix e interpretação GS1** — Integrar câmara e leitura DataMatrix (p. ex., ML Kit). Interpretar campos GS1 aplicáveis como `(01)` GTIN, `(17)` validade, `(10)` lote, `(21)` série, e `(714)` identificador nacional **quando realmente presente**; podem existir códigos sem `(714)`. Testar com embalagens de demonstração e permissões negadas. **Dep.: M4.1.** Responsável: ____
- [ ] **M4.5 · P0 · Resolução do código → ficha** — Procurar `NN` ou `GTIN` na base; confirmar apresentação exata no ecrã; se não houver correspondência, permitir pesquisa manual/OCR com confirmação do utilizador. Não confundir reconhecimento com autenticação oficial da embalagem. **Dep.: M4.2–M4.4.** Responsável: ____
- [ ] **M4.6 · P1 · Fotografia/OCR da caixa** — Extrair nome/dosagem quando não há DataMatrix legível; devolver opções e pedir confirmação explícita, nunca assumir identificação única só pelo OCR. **Dep.: M4.3, M4.5.** Responsável: ____
- [ ] **M4.7 · P1 · Atualização e qualidade dos dados** — Script repetível, registos sem correspondência, fontes que mudaram, duplicados, resultados em falta, revisão de textos de saúde, link para FI/RCM oficial quando permitido. **Dep.: M4.2.** Responsável: ____

## M5 — Medicação pessoal, alertas e histórico

- [ ] **M5.1 · P0 · Adicionar/editar/remover medicação** — Associar medicamento **confirmado** ao utente, registar dose, frequência, horários, início/fim; lista ativa com próxima toma. **Dep.: M1.3, M4.3, M0.3.** Responsável: ____ **Estado (29/12/2026, branch feature/inicio-login, em curso):** separador «Medicação» como no Figma: lista «A minha medicação» (próxima toma, horário, «Ouvir»), «Adicionar medicamento» e editar/apagar com confirmação. «Quando toma?»: 1/2/3 vezes ou «Só se precisar», mudar/juntar/tirar horas (relógio do Android, 24 h) e dias da semana. Guarda em `users/{uid}/medicacoes` com o modelo `Medicacao` da equipa (juntei só o campo `nome`, para quando o utente escreve o nome; `diasSemana` = 7 caracteres de segunda a domingo, ex. `1111100`). **Falta:** ler o código da caixa / escolher da lista (dependem do M4) e por isso o medicamento ainda não é «confirmado» pelo catálogo. Testes: `TomasTest` (6) e `MedicacaoViewTest` (3, no emulador).
- [ ] **M5.2 · P0 · Detetar possível duplicação de substância ativa** — Comparar substâncias normalizadas entre medicações ativas, apresentar aviso com os dois medicamentos e orientação para **confirmar com médico/farmacêutico**; não suspender nem modificar automaticamente um tratamento. **Dep.: M4.1, M5.1.** Responsável: ____
- [ ] **M5.3 · P0 · Estado de toma e histórico** — Gerar instâncias de toma, marcar `tomada`, `adiada`, `não confirmada`, preservar histórico e impedir confirmações duplicadas. **Dep.: M5.1.** Responsável: ____ **Estado (29/12/2026, em curso):** ao guardar, a app cria as tomas dos próximos 7 dias em `users/{uid}/tomas` (estado `agendada`) e apaga as agendadas que deixaram de estar no horário; as passadas e as confirmadas ficam como histórico. Ao abrir a Medicação as tomas são postas em dia. O cartão «Próxima toma» do Início já as mostra. **Falta:** marcar `naoConfirmada` quando passa o prazo e um ecrã de histórico.
- [ ] **M5.4 · P1 · Persistência, sincronização e offline** — Decidir armazenamento local vs Firestore e comportamento em falta de rede, troca de dispositivo, fusos horários e dados sensíveis; testar isolamento por utente. **Dep.: M0.3, M5.1–M5.3.** Responsável: ____

## M6 — Notificações e lembretes

- [ ] **M6.1 · P0 · Lembretes locais de toma** — Agendar lembretes Android nos horários definidos, gerir permissão de notificações (Android 13+), atualização/cancelamento ao editar medicação e abertura do ecrã correto. O responsável escolhe a API adequada aos requisitos de precisão (WorkManager não garante hora exata). **Dep.: M5.1, M5.3.** Responsável: ____ **Estado (29/12/2026, em curso):** `Lembretes` + `LembreteReceiver`: um alarme do Android por medicação para a próxima toma (exato quando o Android deixa, senão pode atrasar uns minutos), notificação «Hora da medicação» e novo alarme a seguir; volta a marcar os alarmes depois de reiniciar o telemóvel. Pede a permissão de notificações (Android 13+) e mostra o aviso «Os lembretes estão desligados» com «Ligar lembretes». Sem sessão iniciada não há lembretes.
- [ ] **M6.2 · P1 · Adiar toma e falta de confirmação** — Ação `Tomei` / `Adiar` e estado não confirmado; decidir política de repetições, após reinício, mudanças de hora e notificações perdidas. **Dep.: M6.1, M5.3.** Responsável: ____ **Estado (29/12/2026, em curso):** a notificação tem «Tomei» (toma passa a `tomada`) e «Adiar 10 minutos» (toma passa a `adiada`, conta os adiamentos e volta a tocar). **Falta:** decidir quantas vezes repete e quando passa a `naoConfirmada`.
- [ ] **M6.3 · P1 · Testes de lembretes reais** — Ecrã bloqueado, app fechada, modo poupança, fuso/hora, reboot, autorização negada. Não anunciar lembretes fiáveis sem testes no dispositivo. **Dep.: M6.1, M6.2.** Responsável: ____

## M7 — Quizzes, pontos e recompensas

- [x] **M7.1 · P1 · Quizzes e desafios educativos** — Perguntas/respostas, pontuação, feedback, repetição e conteúdos devidamente referenciados; teste com dados locais primeiro. **Dep.: M3.1, M0.4.** Responsável: ____ **Estado (29/12/2026, branch feature/inicio-login):** separador «Aprender» como no Figma: cartão «Guia em destaque» (abre Literacia em Saúde) e 2 quizzes com dados locais (`Quizzes.kt`): «Medicação» e «Evitar quedas», 3 perguntas cada, tiradas do protótipo. Uma pergunta de cada vez, com «Ouvir», resposta certa/errada a cores e explicação, resultado «Acertou X de 3», «Repetir o quiz» e ligação ao guia da ULSBE do tema. Conteúdo marcado como demonstração (a validar pela ULSBE). **Ficou de fora:** pontos, «Trocar por prémios» e «Desafio do dia» (dependem do M7.2/M7.3, regras ainda por definir). Testes: `QuizViewModelTest` (4) e `AprenderViewTest` (2, no emulador).
- [ ] **M7.2 · P1 · Regras de pontos e histórico** — Especificar eventos e limites (quizzes, eventual confirmação de toma). **Não confiar em escrita direta de `users/{uid}.pontos` pelo cliente**: usar operação segura/validada, transações e testes de abuso antes de recompensas reais. **Dep.: M0.3, M5.3 e/ou M7.1.** Responsável: ____
- [ ] **M7.3 · P1 · Catálogo e troca de prémios** — Recompensa, pontos necessários, disponibilidade, histórico de troca, operação atómica e confirmação; começar por prémios fictícios assinalados se não existirem parceiros. **Dep.: M7.2.** Responsável: ____

## M8 — Cuidadores e comunicação (segunda fase)

- [x] **M8.1 · P2 · Contactos de cuidadores** — Permitir guardar/validar contactos e consentimento, definir o que pode ser partilhado; cuidador não tem login autónomo na V1 conforme versões anteriores. **Dep.: M1.3, M5.3.** Responsável: ____ **Estado (29/12/2026, branch feature/inicio-login):** ecrã «Os meus cuidadores» (Perfil → Os meus cuidadores): adicionar com nome, telemóvel (9 algarismos, aceita +351) e a pergunta se o cuidador sabe e concorda; «Ligar» abre o marcador e «Apagar» pede confirmação; aviso quando o cuidador ainda não concordou. **Decisão:** nada é partilhado — os contactos ficam só no telemóvel (`CuidadoresRepository`, SharedPreferences) e a app não envia mensagens. O Figma fala de WhatsApp automático: ficou de fora (é o M8.2 e precisa de decisão). Testes: `CuidadoresChecklistTest` e `CuidadoresChecklistViewTest`.
- [ ] **M8.2 · P2 · Avisos a cuidador** — A sequência documentada menciona WhatsApp após falta de confirmação. Antes de implementar, decidir **partilha iniciada pelo utente** versus envio automático com serviço autorizado, consentimento e limites; não prometer automação gratuita nem expor medicação no WhatsApp sem avaliação. **Dep.: M8.1, M6.2.** Responsável: ____

## M9 — Administração e indicadores (segunda fase)

- [ ] **M9.1 · P2 · Gestão de conteúdos/recompensas/quizzes** — Definir UI administrativa mínima (app ou Firebase Console), permissões reais baseadas em regras/claims, publicação e revisão. `role = admin` apenas no documento **não basta** como controlo de acesso. **Dep.: M0.3, M2.4, M7.1.** Responsável: ____
- [ ] **M9.2 · P2 · Estatísticas agregadas e anónimas** — Métricas que não revelem dados clínicos nem individuais; validar âmbito, consentimento e retenção antes de recolher. **Dep.: M0.3, M9.1.** Responsável: ____

## M10 — Qualidade, documentação e entrega

- [ ] **M10.1 · P0 · Testes por fluxo crítico** — Criar teste de autenticação, navegação, pesquisa, DataMatrix reconhecido/desconhecido, duplicação, confirmação de toma e persistência; incluir casos offline/erro/permissões. **Dep.: features correspondentes.** Responsável: ____
- [ ] **M10.2 · P0 · Privacidade e segurança** — Sem dados reais de utentes nas demos, logs, prints ou repositório; rever Firestore Rules, retenção/apagamento, informação clínica como orientação não prescritiva e segurança de textos de saúde. **Dep.: transversal.** Responsável: ____
- [ ] **M10.3 · P0 · README e demonstração final** — Passos do zero, configuração Firebase sem segredos, arquitetura, origem/licenças dos dados, limitações, contas fictícias e script curto de apresentação. **Dep.: M0.2 e fluxos demonstrados.** Responsável: ____

## Paralelização sugerida (sem bloquear a equipa)

Depois de M0.1–M0.4, podem trabalhar simultaneamente em **M2/M3 (conteúdos e UI)**, **M4 (catálogo + DataMatrix)** e **M1 (auth/perfil)**. M5 depende do contrato de M4 e do perfil M1; M6 depende de M5; M7 pode começar com quizzes isolados, mas o **saldo persistente** depende da segurança M0.3/M7.2. M8/M9 podem ficar para a segunda fase. Se o prazo apertar, apresentar o percurso mínimo: **entrar → digitalizar/pesquisar → confirmar medicamento → agendar → receber lembrete → confirmar toma**.

## Decisões em aberto: resolver na tarefa respetiva, não criar bloqueios globais

| Assunto | Tarefa responsável | Decisão a documentar no PR |
|---|---|---|
| Login por telefone e recuperação | M1.2 | Identidade verificável vs protótipo apenas com contas de teste |
| Origem das informações ULSBE | M2.4 | Conteúdo curado local ou sincronização permitida |
| Consultas | M2.2 | Guia informativo vs agenda manual; não assumir integração ULSBE |
| EMA/Infarmed e ligações NN/GTIN | M4.2 / M4.5 | Cobertura/condições de reutilização e fallback |
| Persistência da medicação | M5.4 | Local/Firestore e política offline |
| Precisão e persistência de alarmes | M6.1 / M6.2 | API de agendamento e política após reboot |
| Pontos e fraude | M7.2 | Como calcular e proteger operações |
| WhatsApp/cuidador | M8.2 | Consentimento e modo de envio viável |
| Gestão administrativa | M9.1 | Apenas consola ou ecrã autenticado |

## Referências técnicas e de produto

- [Figma Make — protótipo visual](https://www.figma.com/make/WdL0lsEWqSfLzA0SZEwAVH/Literacia-ULSBE-para-Todos?t=OEdrla1YYnBYlYO2-1&preview-route=%2Flogin)
- [`docs/Proposta_de_Sistema_G11.pdf`](docs/Proposta_de_Sistema_G11.pdf) e [`docs/Proposta_de_Sistema_G11.docx`](docs/Proposta_de_Sistema_G11.docx)
- [`docs/visual-paradigm/importar-xmi/`](docs/visual-paradigm/importar-xmi/) e [`docs/diagramas/`](docs/diagramas/)
- [`docs/ConteudoULS/`](docs/ConteudoULS/) — materiais institucionais; validar atualidade/direitos de utilização
- [Infomed — consulta pública](https://extranet.infarmed.pt/INFOMED-fo/); [EMA — dados disponíveis](https://www.ema.europa.eu/en/about-us/about-website/download-website-data-json-data-format)
- [PR #1 — base de login/navegação](https://github.com/wpaulosilva/ULSPLUS/pull/1)
- [Guia obrigatório da equipa](CONTRIBUTING.md) · [Auditoria inicial](docs/AUDITORIA_INICIAL_2026-12-12.md)
