# ULS+ — Auditoria inicial do GitHub (12-12-2026)

**Objetivo:** decidir o que aproveitar do arranque do projeto e identificar riscos antes de repartir tarefas. **Auditoria estática de código/configurações do repositório GitHub**; não foi executado um build nem acedido ao Firebase Console. O Figma Make indicado pela equipa não pôde ser aberto diretamente nesta sessão. O conteúdo integral dos binários PDF/DOCX mais recentes no Git não foi extraído por esta ferramenta: a verificação de pormenores deve ser feita pelo responsável M0.5. As evidências abaixo são verificáveis nos ficheiros de código, README e XMI consultados.

## Repositório e divergências

- Repositório: <https://github.com/wpaulosilva/ULSPLUS>; `main` no commit `3acd50b4fda1d94708f3458de92245196cea59db` na auditoria.
- `feature/login-navegacao` no commit `0385874199f8987985a77ae4a5d80e54510d6dea`; **2 commits ahead, 2 behind** da `main` naquele momento.
- [PR #1](https://github.com/wpaulosilva/ULSPLUS/pull/1) aberto, com aproximadamente 50 ficheiros alterados (login, registo, navegação, Firebase, tema/ícones, placeholders).
- A `main` recebeu updates ao relatório PDF/DOCX em 12/12/2026 (commits `ac38a589...` e `3acd50b4...`) **depois de criada a branch**. Antes de integrar #1, trazer `main` para a branch sem perder as versões recentes dos relatórios.
- `README.md` da `main` menciona caminhos `docs/Prompts_Figma_G11.md` / `docs/Diagramas_G11/` que não existem na árvore inspecionada (os diagramas estão em `docs/diagramas/`). O `README` do feature branch descreve outra distribuição dos quatro separadores. Normalizar após decidir com SRS/Figma.
- O README do branch também indica ano letivo `2025/2026`, quando o contexto atual é 2026/2027; confirmar e corrigir.

## Implementação que vale a pena conservar

- **Jetpack Compose + Material 3**, tema e componentes (`UlsComponents.kt`, `MyTopBar.kt`, `MyBottomBar.kt`). Reaproveitar e ajustar ao Figma; não criar segunda UI.
- `MainActivity.kt` já organiza login, registo, boas-vindas e os quatro separadores com Navigation Compose, mais confirmação de logout.
- `LoginRepository`, `UserRepository`, `LoginViewModel`, `RegisterViewModel`, `ProfileViewModel`, modelo `Utente`, DI Hilt e `Flow/StateFlow` constituem base razoável para trabalho separado por funcionalidades.
- Projeto Firebase `ulsplus` e regras em `firebase/firestore.rules`; `src/app/google-services.json` fica fora do Git.
- Ecrãs `InicioView`, `SegurancaView`, `MedicacaoView`, `AprenderView` fornecem **esqueleto visual**. Os cartões de medicação, notícias, segurança e quizzes são maioritariamente `ComingSoonCard`, não fluxos implementados.
- `InicioView.kt` já inicia o marcador com `ACTION_DIAL` para um número SNS 24, mas o contexto/rótulos dos contactos precisam de validação institucional.

## Achados críticos antes de merge / prémios reais

1. **Build não comprovado.** O README diz que funciona; não há evidência nesta auditoria de `assembleDebug` executado nem APK validado. O ficheiro Firebase local é necessário. Validar JDK 25 configurado em `src/gradle/gradle-daemon-jvm.properties`, Gradle 9.6.0 e versões Android/Kotlin/Hilt/KSP efetivas em cada PC.
2. **Pontos manipuláveis:** em `firebase/firestore.rules`, o utilizador pode atualizar o próprio documento sem restrição do campo `pontos` (apenas é impedido de mudar `role`). Bloquear antes de ativar pontos/recompensas; validar eventos do servidor/transações e segurança de novas coleções.
3. **Telemóvel não verificado:** `Helpers.kt` converte número em email artificial para `FirebaseAuth`; isso **não valida posse do número**. `LoginView` mostra recuperação de palavra-passe apenas como mensagem de futuro. Escolher estratégia na M1.2; não usar para pacientes reais.
4. **Registo parcialmente atómico:** `LoginRepository.register` cria conta Firebase Auth e depois escreve no Firestore; falha da escrita pode deixar conta sem perfil, a tratar no M1.1/M1.3.
5. **UI inacabada:** os quatro separadores existem, mas as principais funcionalidades prometidas (DataMatrix, alertas, lembretes, dados Infarmed, quizzes) não estão implementadas no branch consultado.
6. **Inconsistência documental:** os XMI de `docs/visual-paradigm/importar-xmi/` apresentam entidades como `Cuidador`, `Conteúdo`, `Pergunta`, `Quiz`, `Resultado do quiz`, `Tópico de ajuda` e RF01–RF25; algumas versões antigas do projeto têm foco/entidades diferentes. Resolver pelo relatório PDF/DOCX **mais recente** na M0.5.
7. **Infraestrutura assumida nos diagramas:** sequências `docs/visual-paradigm/sequencia-texto/` mostram `Servidor`, `Infarmed`, notificações push e WhatsApp. Isso é desenho conceptual, **não backend comprovadamente disponível**. Evitar adicionar servidor ou envio WhatsApp sem decisão por feature.
8. **Figma não inspecionado:** link existe e os componentes citam o seu estilo, mas não é possível afirmar correspondência pixel-a-pixel. Comparação visual obrigatória na M0.4 e em cada PR.
9. **Integração ULSBE/Infarmed não existe:** documentos de contexto em `docs/ConteudoULS/` não constituem APIs nem autorização para ler dados hospitalares. Catálogo/ETL independentes com fontes permitidas e fallback manual.

## Check rápido recomendado para o PR #1

1. Colocar `src/app/google-services.json` localmente e abrir `src/` no Android Studio.
2. Atualizar branch com `origin/main`; inspecionar conflitos em documentos e README.
3. Fazer `:app:assembleDebug`; registar exatamente erros de Gradle/JDK/plugins, se existirem.
4. Criar conta fictícia → logout → login → navegar nos quatro separadores → voltar → reiniciar app; testar login errado, offline e conta sem documento Firestore.
5. Confirmar que os ecrãs correspondem ao Figma acessível à equipa e que os placeholders não são apresentados como tarefas concluídas.
6. Rever regras Firestore, `role`, `pontos`, acesso por UID e política de dados; não publicar pacientes reais.
7. Abrir revisão na PR e fazer merge apenas após critérios M0.1.

**Recomendação arquitetural:** sem Docker, sem backend novo e sem duplicar tecnologias por agora. Kotlin/Compose/Navigation + Firebase + um ETL offline (quando a feature de medicamentos o exigir) chegam para o MVP. Reavaliar apenas quando uma funcionalidade demonstrar necessidade concreta.
