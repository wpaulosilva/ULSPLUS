# ULS+ — Auditoria da integração de 30/12/2026

O repositório tinha cinco branches e um único projeto Android, sempre na pasta `src/`. A equipa desenvolveu duas versões do login, da navegação e de vários ecrãs no mesmo caminho. Em `main` estava a atividade inicial do projeto, enquanto a aplicação mais completa estava em `feature/inicio-login`. As cinco histórias foram integradas com merges e o código de cada versão continua acessível pelos commits.

| Branch original | Último commit | Trabalho recuperado |
| --- | --- | --- |
| `main` | `d8edd6d` | Proposta de Sistema em PDF e DOCX, documentação e base Android. Os dois ficheiros do relatório foram verificados contra o original. |
| `docs/roadmap-equipa` | `e700ecf` | Regras, auditoria anterior e progresso até 29/12. A versão de 30/12 do roadmap da aplicação serviu de base à revisão por requisito. |
| `feature/inicio-login` | `9b5f244` | Aplicação completa, recursos, testes, importador e catálogo. É a base funcional. |
| `feature/login-navegacao` | `b8ff81e` | PR #1. Configuração Firebase, mensagens de erro em português e histórico da primeira navegação. |
| `fix/firestore-pontos` | `c820120` | PR #2. Proteção de pontos e campos adicionais adaptada ao modelo atual. |

## Decisões de integração

O primeiro conflito foi no roadmap. A integração do PR #1 trouxe 34 conflitos, incluindo o manifesto, a configuração Gradle, modelos, vistas e recursos. Ficou a versão que usa o email, consentimento e recuperação da palavra-passe (RF01–02). A versão anterior convertia o telefone num email interno. A configuração `.firebaserc` e `firebase.json` veio do PR #1. A alteração dos pontos e de campos como `role` ficou bloqueada. A conta tem agora `pontosAcumulados`, `consentimentoEm`, `id`, `nome` e `prazoConfirmacao`. A eliminação pelo titular é necessária para RF30. Os documentos antigos exigem revisão antes da publicação das regras. Ver os merges `868f7a9`, `b2d4135` e `d72d7a3`.

O commit `66d8692` inclui a variante demo, oculta o email no perfil, retira a dependência de Analytics, corrige a palavra-passe com espaços, limita o adiamento a duas vezes, acrescenta leitura de códigos de barras e diferencia falhas de consulta de códigos desconhecidos. A comparação do Figma ficou limitada à pré-visualização pública de boas-vindas. O texto e a ordem dos botões coincidem com o código. Falta comparar as restantes páginas e o resultado em dispositivo.

## Validação

- Gradle 9.6.0, JDK 25, SDK 37 e Build Tools 36.0.0. A variante demo e o APK dos testes instrumentados compilaram. Passaram 82 testes unitários sem falhas ou testes ignorados.
- Passaram 16 testes do importador Python. Foi possível carregar 353 fichas e autenticar a conta de demonstração nos emuladores locais. Um segundo teste com duas contas confirmou isolamento, bloqueio de pontos, papel, identidade, consentimento e prazo abaixo de 30 minutos, acesso às subcoleções e leitura do catálogo sem escrita pelo cliente.
- A exportação e reimportação dos emuladores funcionaram. A CLI Firebase 16.0.1 apresentou um erro genérico ao terminar os processos no Windows depois de confirmar o sucesso dos scripts.
- Sem Android ligado, ficaram por executar a instalação, os testes instrumentados, os percursos manuais, câmara, áudio e alarmes. Sem o ficheiro privado de configuração, o build normal e os serviços do projeto continuam por validar. A publicação das regras e dos dados é uma tarefa independente.

## Riscos a resolver primeiro

1. **M5.2** — a deteção atual compara código ou nome. Falta cruzar substâncias ativas e rever casos sem rede. Os dados EMA têm zero caixas portuguesas confirmadas.
2. **M6.1–M6.3** — o recetor reconstrói o medicamento a partir do alarme sem a data final. O histórico é calculado com uma janela de sete dias. Confirmar o cancelamento de um adiamento após «Tomei» e o funcionamento ao fim da semana.
3. **M0.3 e M10.2** — rever dados de contas antigas, gravação parcial de perfis, limpeza e isolamento. As regras permitem ao titular escrever nas suas subcoleções, pelo que a atribuição de pontos deve ser validada noutro serviço.
4. **M8.2, M7.2, M9** — a partilha com cuidadores é manual, os quizzes são locais e faltam os serviços de WhatsApp, pontos e painel web. O [roadmap](../ROADMAP.md) cobre os 31 requisitos funcionais e os 10 requisitos não funcionais.

A cópia Git em formato bundle contém as referências anteriores à integração. Para consultar uma versão anterior, usar `git show 9b5f244:ROADMAP.md` ou `git show b8ff81e:README.md`. A [auditoria anterior](AUDITORIA_INICIAL_2026-12-12.md) é histórica.
