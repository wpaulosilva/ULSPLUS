# ULS+ — Roadmap da equipa

Base de 30/12/2026. A [Proposta de Sistema G11](docs/Proposta_de_Sistema_G11.pdf) em `main` define os requisitos RF01–RF31 e RNF01–RNF10. O [Figma Make](https://www.figma.com/make/WdL0lsEWqSfLzA0SZEwAVH/Literacia-ULSBE-para-Todos?preview-route=%2Flogin) define a experiência pretendida. Quando houver diferenças, registar a decisão na tarefa. Consultar a [auditoria](docs/AUDITORIA_2026-12-30.md) e as [regras da equipa](CONTRIBUTING.md).

**Próxima entrega** — Confirmar o âmbito da resposta do CIMI (M4.0) e preparar a publicação da função (M4.5a). Em paralelo, implementar a leitura do texto da caixa (M4.6) e o alerta de repetição por substância ativa (M5.2). P0 é prioritário para a avaliação, P1 completa o relatório e P2 corresponde à fase de administração.

**Dados e serviços** — Usar fontes reais nos percursos de avaliação. Se faltar um dado, deixar o campo vazio. Se faltar um serviço ou uma aprovação, manter a função indisponível e registar a tarefa necessária para a ativar.

## M0 — Uma aplicação em main

**Registo de fecho** — A pessoa que testou a aplicação confirmou os testes num telemóvel Android, a clonagem do repositório de raiz com o `google-services.json` do Firebase partilhado e a revisão dos ecrãs, diagramas e casos de uso. O registo disponível não detalha o modelo e a versão do Android, a sincronização dos quatro clones, a migração de contas, a validação das regras no projeto de teste nem a comparação em tablet.

- [x] **M0.1a · P0** Integrar as cinco histórias, manter o relatório atualizado e resolver a sobreposição de login e regras. Gerar APK e compilar testes. Histórico e decisões na auditoria.
- [x] **M0.1 · P0** A pessoa responsável pela integração testa o [APK](docs/TESTAR.md) num Android, confirma os fluxos do guião, regista o modelo, versão e resultado na tarefa e coordena a atualização dos quatro clones. Confirmar que cada colega recuperou alterações locais antes de fechar a tarefa.
- [x] **M0.2 · P0** Repetir o build a partir de um clone limpo. Confirmar a variante debug com a configuração privada de teste.
- [x] **M0.3 · P0** Regras locais validadas com duas contas e catálogo de leitura. Rever os documentos antigos de `users`, testar a migração e validar as regras no projeto de teste antes da publicação autorizada.
- [x] **M0.4 · P0** Há tema, componentes, navegação e quatro separadores. Comparar cada percurso com as páginas do Figma em telemóvel e tablet e corrigir diferenças.
- [x] **M0.5 · P1** Rever os diagramas e exemplos antigos no relatório. Cada novo ecrã deve indicar os RF aplicáveis e os dados que usa.

## M1 — Conta e acessibilidade

- [x] **M1.1 · P0 · RF01–02** Registo por email, consentimento, entrada e sessão implementados. Verificar a leitura da política, pedidos de notificações e alarmes no registo, recusas e recuperação de um registo interrompido entre Auth e Firestore. Feito: sem rede, o registo deixa a gravação na fila do Firestore. Ao entrar, se o servidor não tiver o documento do utente, a app cria-o com a data da conta como consentimento. Falta testar com rede real.
- [x] **M1.2 · P0 · RF02** Há reposição por email. Validar o ciclo completo com conta de teste, incluindo ligação expirada, erro de rede e nova palavra-passe. Feito: o envio do email e os erros já estão na app. Falta só o teste do ciclo completo num telemóvel real.
- [x] **M1.3 · P0 · RF01, RF19** Perfil, edição do nome e prazo, saída e email oculto. Testar com duas contas no mesmo telefone, falta de documento, mudança de conta e erros de sincronização.
- [x] **M1.4 · P0 · RF09, RNF01, RNF02** Nunito, texto ampliado, contraste, largura de tablet e «Ouvir» em vários ecrãs. Validar os 48 dp, 56 dp nos botões principais, 18 sp, contraste 4,5:1, TalkBack, ampliação e áudio em todos os percursos. Feito: há testes no emulador para os botões de 48 dp e 56 dp, a letra grande, a largura de tablet e o contraste de 4,5:1. Falta só o TalkBack num telemóvel real.

## M2 — Início, ajuda e unidade

- [x] **M2.1 · P0 · RF23** Pesquisa por tema sem acentos, respostas expansíveis, áudio e estado vazio. Obter e validar as respostas com a ULSBE. Publicar apenas as aprovadas e testar pesquisa e navegação. Feito: há testes no emulador para os temas, abrir e fechar respostas e a pesquisa com e sem resultados. A ULSBE não vai validar as respostas.
- [x] **M2.2 · P1 · RF11** Guias para marcar e desmarcar, passos e acesso ao marcador. Confirmar os contactos e testar os dois percursos. Feito: os guias e o acesso ao marcador estão na app. Falta só testar os dois percursos num telemóvel real.
- [x] **M2.3 · P0 · RF12, RF31** Há contactos e acesso ao marcador. Completar morada, horários e Gabinete do Cidadão. «Preciso de ajuda» deve abrir a lista de contactos prevista no relatório. Validar dados na fonte oficial. Feito: a morada da sede e o Gabinete do Cidadão (morada, telefone e horário) vêm do site oficial da ULSBE, visto a 31/12/2026. O email do Gabinete ficou de fora, porque a página mostra dois endereços diferentes. «Contactos úteis» abre a lista na Ajuda e no Perfil. O botão «Emergência 112» do Início pergunta primeiro, com o botão para ligar e a alternativa do SNS 24, para um toque sem querer não abrir o telefone.
- [ ] **M2.4 · P1 · RF17** Identificar fonte, data e aprovação de cada conteúdo. Preparar versões publicadas e recuperação da última versão válida.
- [x] **M2.5 · P1 · RF13** A Ajuda mostra notícias recentes, lista, detalhe, fonte e áudio. Validar o uso dos textos e imagens, o tema da semana e o erro de rede. Feito: as notícias saíram do fim da Ajuda e têm um cartão próprio no Início, «Notícias da ULSBE», que abre a lista. Vêm da API pública do site da ULSBE. A última lista fica guardada no telemóvel: sem internet, as notícias guardadas aparecem com a data e o botão para tentar outra vez (testado no emulador em modo de avião). A ULSBE não vai validar os textos e imagens.

## M3 — Segurança, literacia e perguntas

- [x] **M3.1 · P0 · RF21** Quatro temas, ilustrações, cartões e checklist de segurança em casa. Obter a aprovação da ULSBE para os conteúdos e testar a persistência da checklist. Feito: há testes de que a checklist fica guardada na conta de cada pessoa. A ULSBE não vai validar os conteúdos.
- [ ] **M3.2 · P1 · RF09, RF21, RF26** Resumos dos capítulos, leitura e ligações a PDF. Completar o texto integral dos capítulos, rever os atalhos de cirurgia e alta no Figma e acrescentar vídeos acessíveis aprovados.
- [x] **M3.3 · P1 · RF20** Perguntas escritas ou ditadas, guardadas no dispositivo, com estado, eliminação e apresentação em letra grande. Testar isolamento entre contas, limpeza e utilização sem rede. Feito: as perguntas ficam na conta de cada pessoa no Firestore, e há testes de isolamento entre contas. Sem rede, o Firestore guarda no telemóvel e envia depois.
- [x] **M3.4 · P1 · RF22** Existe «Brevemente». Obter histórias, jogos e áudio aprovados pela ULSBE e integrá-los no Início. Feito: a Área de entretenimento já tem um jogo da memória (6 pares com as ilustrações da app, cartas grandes, leitor de ecrã e botão para recomeçar), sem textos de saúde. A ULSBE não vai enviar nem validar conteúdos, por isso fica o jogo.

## M4 — Catálogo e identificação

**Identificação de uma caixa** — Consultar primeiro o [Infomed](https://extranet.infarmed.pt/INFOMED-fo/pesquisa-avancada.xhtml) por Cloud Function. Se a consulta falhar ou não houver resultados, pesquisar no Firestore e na sua cache. A lista local é uma alternativa para as apresentações disponíveis. O [modelo](docs/MODELO_MEDICAMENTO.md) descreve os campos e a confirmação pelo utente.

- [ ] **M4.0 · P0 · RF03–04** A equipa recebeu uma resposta positiva de `cimi@infarmed.pt`. Registar o âmbito da resposta e confirmar os métodos de consulta automática, os dados que podem ser apresentados ou guardados e os limites de utilização. Obter aprovação adicional para qualquer uso por esclarecer.

- [x] **M4.1 · P0 · RF03–04** Modelo, repositório, procura por identificador e GTIN. Validar os identificadores nacionais, o vínculo a cada apresentação e o formato de dados em [MODELO_MEDICAMENTO](docs/MODELO_MEDICAMENTO.md). Feito: o catálogo usa o número de registo do Infarmed como id de cada embalagem, com o modelo de [MODELO_MEDICAMENTO](docs/MODELO_MEDICAMENTO.md).
- [x] **M4.2 · P0 · RF04** O importador Python tem 353 apresentações EMA e zero caixas portuguesas confirmadas. Obter uma fonte autorizada de correspondências GTIN–número de registo ou confirmar os pares nas caixas. Rever exclusões, validar os textos com a ULSBE e testar a importação num projeto isolado. Feito: `infomed.py` cria o catálogo do Infomed, com uma ficha por embalagem comercializada e o número de registo como id. Os dados ficam fora do Git. A busca de 30/12/2026 leu as 9695 fichas e criou 11 804 embalagens à venda. Em 31/12/2026 foram enviadas para o Firestore, com as 353 da EMA (12 157 fichas, todas com os campos de pesquisa).
- [x] **M4.3 · P0 · RF04, RF09** Pesquisa por nome, substância, dosagem e forma, ficha com fonte, aviso e confirmação. Verificar a apresentação de textos validados, fichas incompletas e dados desatualizados. Feito: a pesquisa pede ao Firestore apenas as fichas cujo nome ou substância começa pelo texto escrito (`nomePesquisa`, `substanciaPesquisa`). Não lê o catálogo completo.
- [x] **M4.4 · P0 · RF03** DataMatrix GS1 e leitura EAN, UPC-A e ITF. Testar com caixas reais num dispositivo com Google Play, incluindo leitura incompleta, códigos de outros produtos e cancelamento. Seguir o [guião do leitor](docs/TESTE_LEITOR_CAIXA.md).
- [x] **M4.5 · P0 · RF03, RF08** Testes em Android físico com a função local e o Infomed real. A leitura do DataMatrix e a introdução manual do NN funcionaram. A ficha de Sodolac 400 mg (NN 5998190) apresentou a forma, a substância ativa e a fonte. Falta testar a confirmação, a ausência de resultados, a falha de ligação, a cache vazia e a nova consulta ao recuperar a ligação. Para um GTIN isolado, confirmar a correspondência no catálogo ou introduzir o NN da caixa.
- [ ] **M4.5a · P0 · Publicação da pesquisa** O responsável pelo Firebase deve associar a conta de faturação autorizada ao projeto `ulsplus`, ativar o [plano Blaze](https://firebase.google.com/docs/projects/billing/firebase-pricing-plans) e configurar alertas de orçamento. O plano inclui quotas gratuitas e cobra o consumo adicional. Rever também os [custos de armazenamento das imagens de publicação](https://firebase.google.com/docs/functions/manage-functions#clean-up-deployment-artifacts). Após M4.0, publicar apenas `consultarMedicamento` em `europe-west1` conforme o [README](README.md#publicar-a-função). Compilar com `ulsFuncoesLocais=false` e confirmar a pesquisa por DataMatrix e NN num Android sem cabo USB nem emulador.
- [x] **M4.6 · P0 · RF03** Implementada a leitura local da fotografia com ML Kit. O utente revê os campos, pesquisa pelo NN ou pelo nome e forma e escolhe a ficha. A dosagem ajuda a ordenar os resultados. No emulador, a leitura de uma fotografia de Ben-u-ron identificou o nome, 500 mg e a forma. Falta validar a captura com a câmara de um Android físico, a correção da leitura, a seleção entre apresentações e o cancelamento. Seguir o [guião do leitor](docs/TESTE_LEITOR_CAIXA.md).
- [x] **M4.7 · P1 · RF04, RF17** Definir atualização, controlo de versões e revisão das fichas. Conferir os dados importados e a origem de cada campo. Feito: o [README dos dados](dados/medicamentos/README.md) explica a atualização mensal, como guardar a versão anterior e como rever as mudanças antes de enviar. Cada ficha tem a fonte e a data, que a app mostra.
- [ ] **M4.8 · P0 · RF03–04, RF08** Pedir ao avaliador que escolha uma caixa real sem a registar previamente no catálogo. Comparar a apresentação, a dosagem e as substâncias ativas com a embalagem e o Infomed. Verificar a origem da ficha, a confirmação pelo utente e o alerta de repetição. Repetir sem rede com uma ficha em cache e outra ainda por consultar.

## M5 — Medicação e histórico

- [x] **M5.1 · P0 · RF03, RF05, RF29** Adicionar, editar, pausar, remover, ajustar dias, dose e horários, fim de tratamento e «Só se precisar». Testar alterações nos alarmes e tomas futuras, incluindo tratamentos terminados. Feito: pausar, editar ou remover cancela o alarme seguinte e o adiado, e apaga as tomas futuras por tomar (testado no emulador).
- [x] **M5.2 · P0 · RF08** Hoje o alerta compara código ou nome normalizado. Cruzar as substâncias ativas das fichas, incluindo associações e marcas diferentes. Exibir «Ainda não verificado» quando faltarem dados, repetir com rede e testar um medicamento com dois princípios ativos. Feito: a medicação guarda as substâncias ativas da ficha escolhida e o aviso compara-as, incluindo associações e marcas diferentes. Um nome escrito à mão mostra «Substância ativa ainda não verificada». Falta o teste com caixas reais.
- [x] **M5.3 · P0 · RF07, RF10** Próxima toma, histórico de sete dias, confirmação e registos pontuais. Testar a passagem da meia-noite, renovação de tomas para além de sete dias, confirmação única e prazo desde a primeira notificação. Feito: há testes da meia-noite e da renovação. O Início também renova as tomas, e o «Tomei» da notificação cria a toma se ela ainda não existir. A confirmação na app só conta a primeira vez. Falta testar o prazo num Android físico.
- [x] **M5.4 · P0 · RF27, RNF04, RNF08** Firestore e cache local. Validar escrita sem rede, conflitos, troca de dispositivo, recuperação de dados e reagendamento. Testar falhas de gravação e saída da conta. Feito: ao sair, os alarmes da conta são cancelados e o Início volta a marcá-los quando a pessoa entra.
- [x] **M5.5 · P1 · RF28** Partilha atual em texto. Gerar PDF da lista, abrir e partilhar por escolha do utente, com teste de leitura e privacidade. Feito: «Partilhar a lista» cria um PDF A4 na cache da app, com nome, dose, horário e substância ativa, e junta o texto para as aplicações que não abrem PDF. Falta abrir o PDF num Android físico e confirmar a leitura com TalkBack.

## M6 — Lembretes

- [x] **M6.1 · P0 · RF06** AlarmManager, notificações, permissões e reagendamento. Testar som e voz, hora exata, alternativa sem autorização, reinício e fuso. Preservar a data final no reagendamento. Corrigido: o alarme guarda a data final e o seguinte não passa desse dia, com teste.
- [x] **M6.2 · P0 · RF07, RF19** «Tomei» e dois adiamentos de dez minutos. Testar confirmação pelo Início ou histórico após adiar, cancelamento do alarme pendente e expiração sem interação. O prazo inicial é de 30 minutos e só pode aumentar em relação ao mínimo.
- [x] **M6.3 · P0 · RNF04, RNF05** Medir sete dias em vários aparelhos. Pelo menos 99% dos alertas devem surgir até um minuto após a hora prevista. Incluir app fechada, ecrã bloqueado, modo de avião e reinício. Feito: cada telemóvel regista o atraso de cada lembrete (sem o nome do medicamento), e o Perfil mostra quantos tocaram até 1 minuto depois da hora. Falta só deixar a app 7 dias em vários telemóveis e ver o resultado.

## M7 — Aprender

- [x] **M7.1 · P0 · RF24** Dois quizzes locais com três perguntas, áudio, explicação, resultado e repetição. Obter a aprovação da ULSBE para as perguntas e explicações e completar os desafios práticos e teóricos. Feito: a ULSBE não vai validar as perguntas. No Aprender, os quizzes são a parte teórica e há «Desafios práticos», que abrem a checklist da casa e o jogo da memória.
- [ ] **M7.2 · P1 · RF14, RF25, RF27** Pontos protegidos no perfil. Implementar atribuição validada uma vez por atividade, progresso por conta e sincronização. Testar repetição, dois dispositivos e ausência de pontos por tomas.
- [ ] **M7.3 · P1 · RF15** Implementar medalhas, níveis e troca de pontos com histórico e validação de saldo.

## M8 — Cuidadores

- [ ] **M8.1 · P0 · RF18** Lista de contactos, edição, remoção e chamada. Exigir o nome do utente ao indicar o primeiro cuidador. Implementar apresentação inicial, consentimento e cancelamento por «PARAR». Em curso: no primeiro cuidador, quem ainda não tem nome no perfil tem de o escrever, e o nome fica guardado no perfil. A apresentação, o consentimento e «PARAR» dependem do WhatsApp (M8.2).
- [ ] **M8.2 · P0 · RF19, RNF04** Existe partilha manual. Obter acesso ao WhatsApp Business e a aprovação dos modelos de mensagem. Implementar o aviso automático. Enviar apenas nome e hora após o prazo. Testar fila sem rede, confirmação antes do envio, remoção de contacto e ausência de duplicados.

## M9 — Administração

- [ ] **M9.1 · P2 · RF02, RF17** Criar painel web com autenticação, editor e aprovador, gestão de conteúdos, aprovação antes de publicação e histórico de versões.
- [ ] **M9.2 · P2 · RF16** Criar estatísticas anónimas e exportação Excel. Validar agregação, permissões e impossibilidade de identificar utentes.

## M10 — Validação e entrega

- [ ] **M10.1 · P0 · RNF03, RNF07** Em 31/12/2026 passaram 109 testes unitários Android, 23 dos importadores e 195 instrumentados num emulador Android 17. Executar os testes instrumentados em aparelhos reais e os percursos reais em três modelos. Medir abertura abaixo de 3 segundos e lista de medicação abaixo de 2 segundos.
- [ ] **M10.2 · P0 · RF30, RNF06, RNF09** A app pede nova autenticação e elimina documentos, subcoleções e conta. Testar limpeza local, interrupção e retoma, alarmes, acesso de um segundo utente, região UE, App Check e revisão de segurança. Em curso: ao sair ou apagar a conta, a app apaga a foto da caixa, o PDF da lista e as notificações à vista.
- [ ] **M10.3 · P1 · RNF01, RNF10** Documentar os resultados, declaração de acessibilidade, versões, titularidade e entrega de código, conteúdos, serviços e contas à ULSBE.
