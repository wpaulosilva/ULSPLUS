# ULS+ — Regras de contribuição e colaboração

> **Obrigatório para todos**, quer programem manualmente quer utilizem ChatGPT, Codex ou outro assistente. O objetivo é integrar funcionalidades em equipa, seguindo **Figma + documentação atual**, com o mínimo de tecnologias e configuração.

## 0. Antes de tocar em código — checklist obrigatória

- [ ] Verificar [`ROADMAP.md`](ROADMAP.md), escolher uma tarefa com ID, abrir/assumir um Issue e ler as dependências.
- [ ] Consultar o **estado atual da `main`**, o histórico e os PRs/branches abertos. **Nunca assumir que o código local é o mais recente.**
- [ ] Ler os materiais relevantes em [`docs/`](docs/): proposta PDF/DOCX **mais recente**, diagramas, casos de uso, sequências, materiais da ULSBE.
- [ ] Abrir o [Figma Make](https://www.figma.com/make/WdL0lsEWqSfLzA0SZEwAVH/Literacia-ULSBE-para-Todos?t=OEdrla1YYnBYlYO2-1&preview-route=%2Flogin) e comparar **ecrã, cores, textos, tamanhos, estados, navegação e acessibilidade**. Se não estiver acessível, obter captura do colega; **não inventar** o design.
- [ ] Ver onde a feature encaixa no código existente (`src/app/src/main/java/upca/example/healthsolutions/ulsplus/`): `MainActivity`, `ui`, `models`, `repositories`, `ui/components`, `ui/theme`, ViewModels e navegação.
- [ ] Analisar dependências externas: Firebase (`firebase/firestore.rules`, `firebase.json`, `src/app/build.gradle.kts`), Infomed/EMA, conteúdos ULSBE, permissões Android. Não duplicar serviços sem justificação.
- [ ] Definir um pequeno contrato da feature: entradas, saídas, erros, ecrãs, ficheiros a alterar, teste de aceitação e as **decisões pendentes pertencentes à feature**.

## 1. Git simples para 4 pessoas

**Regra:** `main` é estável; **uma feature/bugfix = uma branch = um Pull Request**. Evitar várias pessoas editarem simultaneamente `MainActivity.kt`, ficheiros Gradle, tema e regras Firebase sem acordo antecipado.

### Iniciar feature nova (PowerShell ou terminal, na raiz do repo)

```bash
git status                 # confirmar que não há alterações esquecidas
git fetch origin
git switch main
git pull --ff-only origin main
git switch -c feature/M4.4-leitor-datamatrix
```

### Continuar trabalho numa branch já existente

```bash
git status
git fetch origin
git switch feature/M4.4-leitor-datamatrix
git pull --ff-only origin feature/M4.4-leitor-datamatrix
git merge origin/main     # atualizar branch com o novo trabalho integrado
```

Se houver conflitos, resolvê-los conscientemente e compilar. **Não usar `git reset --hard`, `git push --force` ou rebase de uma branch partilhada** para “resolver rapidamente”. Se existirem alterações locais não commitadas, guardar primeiro com commit ou `git stash` e recuperar com cuidado. Se a branch remota ainda não existir, omitir o `git pull` para ela.

### Guardar e partilhar trabalho

```bash
git status
git diff
git add <ficheiros-da-feature>   # não fazer git add . sem rever o status
git commit -m "feat(medicacao): adicionar leitura DataMatrix"
git push -u origin feature/M4.4-leitor-datamatrix
```

Abrir um **Pull Request para `main`**, apontar o Issue (`Closes #N` quando aplicável), pedir revisão a outro membro. **Não fazer merge automático sem build, teste e revisão.** Usar squash merge, se disponível, para histórico simples. Apagar a branch após integração e voltar à `main` com `git pull --ff-only`.

### Convenções pequenas

- Branches: `feature/Mx.y-descricao`, `fix/descritivo`, `docs/descritivo`, `chore/descritivo`.
- Commits: `feat:`, `fix:`, `docs:`, `test:`, `chore:` com descrição curta.
- Um PR não deve misturar redesenho completo, atualização Gradle, Firestore Rules e ETL se não for necessário.
- **Atualizar `main` antes de começar** e novamente antes de finalizar PR; conflitos pertencem a quem altera a feature.
- PR deve conter **o que fez, dependências, capturas Figma vs app, testes e riscos**. Nunca ocultar testes não executados.

## 2. Implementação Android — manter simples

- A aplicação já é **Kotlin + Jetpack Compose + Material 3 + Navigation Compose + Firebase**. **Não introduzir React, WebView como UI alternativa, Docker, backend próprio, outro framework de DI ou base de dados adicional** sem necessidade demonstrada e discussão no Issue.
- Reutilizar `ui/components` e `ui/theme`. Criar UI de cada função no seu pacote (`ui/medicacao`, `ui/aprender` etc.) e ViewModel onde há estado e operações. Não acrescentar lógica de negócio ou chamadas de rede diretamente em Composables.
- Fluxo recomendado, já usado na branch inicial: **View → ViewModel (StateFlow) → Repository (Flow/estado) → Firebase/fonte local/API**. Hilt existente na branch, sem reescrever arquitetura.
- `MainActivity` e rotas são ficheiros de integração: mudanças pequenas e coordenadas. Não criar um segundo `NavHost` global.
- Tratar sempre `loading`, `empty`, `success`, `error`; validação de input, rede offline e casos sem permissão (câmara/notificações).
- Se usar mocks, identificá-los e permitir depois substituir a implementação por um repositório real. Nunca mostrar “sucesso” para uma operação que apenas atualizou UI fictícia.
- Dados de medicamentos: manter fonte, data e apresentação; não inventar orientações terapêuticas. Um alerta de duplicação é **possível risco**, não ordem para parar medicação.
- Conteúdo clínico ou institucional da ULSBE só com validação e direitos adequados. **Nunca assumir acesso a sistemas internos da ULSBE**.
- Figma é referência visual; documentos SRS são referência funcional. Em contradição, **registar o conflito no Issue**, propor solução e discutir antes de codificar algo irreversível.

## 3. Firebase, dados e credenciais

- O projeto Firebase referido no branch é `ulsplus`. Cada colega obtém acesso pelo responsável. Colocar **`src/app/google-services.json` localmente**; já está ignorado em `src/app/.gitignore` da branch. Não adicionar service-account JSON, tokens, `.env`, passwords ou dados reais à Git.
- A configuração de cliente **não substitui Firestore Security Rules**. Testar regras com utilizadores diferentes e operações proibidas. As regras atuais permitem atualizar `pontos`: **não usar para premiações reais até corrigir**; não permitir escalar de `utente` para `admin`.
- Alterações a `firebase/firestore.rules` devem ser revistas separadamente por outro colega. Não executar `firebase deploy` do projeto partilhado sem combinar, porque muda o ambiente de todos.
- Autenticação atual com telemóvel transformado num email artificial é **atalho de demonstração**, não verificação do número. A recuperação de palavra-passe não está implementada; resolver na feature M1.2 antes de uso real.
- Não guardar informações médicas sensíveis em logs, mensagens de erro, screenshots do PR ou dados de teste versionados. Usar medicamentos/contas fictícios.
- Para ferramentas externas/ETL: registar URL, licença, data de atualização, mapeamento e limitações. Consultar páginas públicas não autoriza automaticamente copiar/republicar todo o Infomed.

## 4. Testar e entregar a feature

Do diretório `src/`:

```powershell
.\gradlew.bat :app:assembleDebug   # Windows
```

```bash
./gradlew :app:assembleDebug      # Linux / macOS
```

Antes de pedir merge, confirmar:

- [ ] O build passa (ou explicar exatamente por que não foi possível executá-lo).
- [ ] Testei a feature **num dispositivo/emulador**, incluindo navegação, voltar, reentrar e, se necessário, permissões/rede desligada.
- [ ] Comparei o resultado com a referência Figma e registei imagens das diferenças relevantes.
- [ ] Testei casos de erro, não apenas o caminho feliz; campos vazios, listas vazias, resposta não encontrada e taps repetidos.
- [ ] Não introduzi acessos indevidos a dados de outros utilizadores nem escrevi segredos no repositório.
- [ ] Revi os ficheiros tocados e atualizei docs/README/testes quando a funcionalidade muda contratos ou setup.
- [ ] Fiz `git fetch` e integrei `origin/main` na branch; o PR está pronto para revisão.

## 5. Regras para assistentes de IA / Codex

**Obrigatório colocar o contexto no pedido:** repositório, branch, requisito, ficheiros relacionados, mockup Figma (com captura ou acesso real), Firebase, documentação e critérios de aceitação. Assistentes de IA **não devem tomar decisões de arquitetura global** numa tarefa individual.

### Prompt base reutilizável

```text
Estás a contribuir para https://github.com/wpaulosilva/ULSPLUS.
Tarefa: [ID ROADMAP + descrição + critérios de aceitação].
Antes de escrever código:
1. Verifica a branch atual e lê README, ROADMAP.md, CONTRIBUTING.md,
   ficheiros existentes da feature e docs/SRS/diagramas relevantes.
2. Confirma que a branch parte da main atualizada; não alteres main diretamente.
3. Analisa o Figma oficial: [link do ecrã + imagem/captura].
   Se não conseguires abrir o Figma, diz isso; não inventes o design.
4. Inspeciona contratos e setup Firebase / Infarmed / dados ULSBE relevantes,
   apenas se usados nesta tarefa. Não assumes credenciais nem APIs privadas.
5. Propõe alterações mínimas e identifica dependências/decisões da tarefa.
Implementa só esta feature com Kotlin/Compose e arquitetura já existente.
Reutiliza componentes e ViewModel/repositório; não acrescentes Docker,
backend ou outra stack. Trata loading, erro, vazio e permissões.
Nunca exponhas dados pessoais reais, credenciais, nem inventes dados médicos.
Depois verifica Gradle build e descreve testes reais (não inventes resultados),
arquivos alterados e eventuais limitações. Não faças push/merge para main
sem revisão da equipa.
```

O responsável **revê sempre o diff** gerado pela IA, executa o código e consegue explicar o funcionamento. Não aceitar uma resposta “feito” se não houver commits/testes verificáveis.

## 6. Modelo curto de Pull Request

```md
### Tarefa / Issue
- ID: Mx.y
- Requisito(s): RF...

### O que mudou
...

### Referências
- SRS/diagrama: ...
- Figma: link/ecrã/captura ...
- Firebase/ETL/API (se aplicável): ...

### Testes
- Build: comando + resultado
- Dispositivo/Android: ...
- Casos de erro: ...

### Dependências / decisões / limitações
...

### Checklist
- [ ] atualizado com main
- [ ] funciona na app real
- [ ] segue o Figma
- [ ] testado e revisto
- [ ] sem segredos ou dados reais
```

## 7. O que **não** fazer

Não trabalhar semanas numa branch sem sincronizar; não copiar automaticamente código web do Figma Make para uma app Compose; não mexer em `MainActivity`/Gradle/Firebase Rules para tarefas paralelas sem avisar; não manter duas soluções concorrentes para login/navegação; não mergir PR com `ComingSoonCard` apresentado como funcionalidade completa; não inventar ligação ao Infarmed, à ULSBE ou WhatsApp; não marcar checkbox sem PR testado.

Ver [ROADMAP.md](ROADMAP.md) e [auditoria inicial](docs/AUDITORIA_INICIAL_2026-12-12.md).
