# ULS+ — Roadmap da equipa

Base de 30/12/2026. A [Proposta de Sistema G11](docs/Proposta_de_Sistema_G11.pdf) em `main` define os requisitos RF01–RF31 e RNF01–RNF10. O [Figma Make](https://www.figma.com/make/WdL0lsEWqSfLzA0SZEwAVH/Literacia-ULSBE-para-Todos?preview-route=%2Flogin) define a experiência pretendida. Quando houver diferenças, registar a decisão na tarefa. Consultar a [auditoria](docs/AUDITORIA_2026-12-30.md) e as [regras da equipa](CONTRIBUTING.md).

**Próxima entrega** — validar M0.1 num dispositivo e continuar com M5.2. Em cada linha, a primeira frase descreve o código existente. A caixa fica aberta até cumprir o critério indicado. P0 é prioritário para uma demonstração fiável, P1 completa o relatório e P2 corresponde à fase de administração.

## M0 — Uma aplicação em main

- [x] **M0.1a · P0** Integrar as cinco histórias, manter o relatório atualizado e resolver a sobreposição de login e regras. Gerar APK e compilar testes. Histórico e decisões na auditoria.
- [ ] **[M0.1 · P0](docs/M0.1.md)** A pessoa responsável pela integração testa o [APK](docs/TESTAR.md) num Android, confirma os fluxos do guião, regista o modelo, versão e resultado na tarefa e coordena a atualização dos quatro clones. Confirmar que cada colega recuperou alterações locais antes de fechar a tarefa.
- [ ] **M0.2 · P0** Repetir o build a partir de um clone limpo. Confirmar a variante debug com a configuração privada de teste e a demo com os emuladores.
- [ ] **M0.3 · P0** Regras locais validadas com duas contas e catálogo de leitura. Rever os documentos antigos de `users`, testar a migração e validar as regras no projeto de teste antes da publicação autorizada.
- [ ] **M0.4 · P0** Há tema, componentes, navegação e quatro separadores. Comparar cada percurso com as páginas do Figma em telemóvel e tablet e corrigir diferenças.
- [ ] **M0.5 · P1** Rever os diagramas e exemplos antigos no relatório. Cada novo ecrã deve indicar os RF aplicáveis e os dados que usa.

## M1 — Conta e acessibilidade

- [ ] **M1.1 · P0 · RF01–02** Registo por email, consentimento, entrada e sessão implementados. Verificar a leitura da política, pedidos de notificações e alarmes no registo, recusas e recuperação de um registo interrompido entre Auth e Firestore.
- [ ] **M1.2 · P0 · RF02** Há reposição por email. Validar o ciclo completo com conta de teste, incluindo ligação expirada, erro de rede e nova palavra-passe.
- [ ] **M1.3 · P0 · RF01, RF19** Perfil, edição do nome e prazo, saída e email oculto. Testar com duas contas no mesmo telefone, falta de documento, mudança de conta e erros de sincronização.
- [ ] **M1.4 · P0 · RF09, RNF01, RNF02** Nunito, texto ampliado, contraste, largura de tablet e «Ouvir» em vários ecrãs. Validar os 48 dp, 56 dp nos botões principais, 18 sp, contraste 4,5:1, TalkBack, ampliação e áudio em todos os percursos.

## M2 — Início, ajuda e unidade

- [ ] **M2.1 · P0 · RF23** Pesquisa por tema sem acentos, respostas expansíveis, áudio e estado vazio. Validar o conteúdo com a ULSBE e testar pesquisa e navegação.
- [ ] **M2.2 · P1 · RF11** Guias para marcar e desmarcar, passos e acesso ao marcador. Confirmar os contactos e testar os dois percursos.
- [ ] **M2.3 · P0 · RF12, RF31** Há contactos e acesso ao marcador. Completar morada, horários e Gabinete do Cidadão. «Preciso de ajuda» deve abrir a lista de contactos prevista no relatório. Validar dados na fonte oficial.
- [ ] **M2.4 · P1 · RF17** Identificar fonte, data e aprovação de cada conteúdo. Preparar versões publicadas e recuperação da última versão válida.
- [ ] **M2.5 · P1 · RF13** A Ajuda mostra notícias recentes, lista, detalhe, fonte e áudio. Validar o uso dos textos e imagens, o tema da semana e o erro de rede.

## M3 — Segurança, literacia e perguntas

- [ ] **M3.1 · P0 · RF21** Quatro temas, ilustrações, cartões e checklist de segurança em casa. Validar conteúdos e a persistência da checklist.
- [ ] **M3.2 · P1 · RF09, RF21, RF26** Resumos dos capítulos, leitura e ligações a PDF. Completar o texto integral dos capítulos, rever os atalhos de cirurgia e alta no Figma e acrescentar vídeos acessíveis aprovados.
- [ ] **M3.3 · P1 · RF20** Perguntas escritas ou ditadas, guardadas no dispositivo, com estado, eliminação e apresentação em letra grande. Testar isolamento entre contas, limpeza e utilização sem rede.
- [ ] **M3.4 · P1 · RF22** Existe «Brevemente». Implementar jogos curtos e histórias com áudio a partir do Início.

## M4 — Catálogo e identificação

- [ ] **M4.1 · P0 · RF03–04** Modelo, repositório, procura por identificador e GTIN. Validar os identificadores nacionais, o vínculo a cada apresentação e o formato de dados em [MODELO_MEDICAMENTO](docs/MODELO_MEDICAMENTO.md).
- [ ] **M4.2 · P0 · RF04** Importador Python e 353 apresentações EMA, zero caixas portuguesas confirmadas. Reconciliar com Infarmed, rever as exclusões e a correspondência portuguesa, validar os textos com a ULSBE e testar a importação num projeto isolado.
- [ ] **M4.3 · P0 · RF04, RF09** Pesquisa por nome, substância, dosagem e forma, ficha com fonte, aviso e confirmação. Verificar a apresentação de textos validados, fichas incompletas e dados desatualizados.
- [ ] **M4.4 · P0 · RF03** DataMatrix GS1 e leitura EAN, UPC-A e ITF. Testar em dispositivo com Google Play, códigos válidos, inválidos e cancelamento. Seguir o [guião do leitor](docs/TESTE_LEITOR_CAIXA.md).
- [ ] **M4.5 · P0 · RF03, RF08** Resolução por código nacional e GTIN. O erro de consulta tem mensagem própria. Distinguir também um resultado negativo da cache, testar a confirmação da apresentação e repetir a verificação ao recuperar a ligação.
- [ ] **M4.6 · P1 · RF03** Implementar fotografia e identificação do texto da caixa, com seleção manual em caso de dúvida.
- [ ] **M4.7 · P1 · RF04, RF17** Definir atualização, controlo de versões e revisão das fichas. Conferir os dados importados e a origem de cada campo.

## M5 — Medicação e histórico

- [ ] **M5.1 · P0 · RF03, RF05, RF29** Adicionar, editar, pausar, remover, ajustar dias, dose e horários, fim de tratamento e «Só se precisar». Testar alterações nos alarmes e tomas futuras, incluindo tratamentos terminados.
- [ ] **M5.2 · P0 · RF08** Hoje o alerta compara código ou nome normalizado. Cruzar as substâncias ativas das fichas, incluindo associações e marcas diferentes. Exibir «Ainda não verificado» quando faltarem dados, repetir com rede e testar um medicamento com dois princípios ativos.
- [ ] **M5.3 · P0 · RF07, RF10** Próxima toma, histórico de sete dias, confirmação e registos pontuais. Testar a passagem da meia-noite, renovação de tomas para além de sete dias, confirmação única e prazo desde a primeira notificação.
- [ ] **M5.4 · P0 · RF27, RNF04, RNF08** Firestore e cache local. Validar escrita sem rede, conflitos, troca de dispositivo, recuperação de dados e reagendamento. Testar falhas de gravação e saída da conta.
- [ ] **M5.5 · P1 · RF28** Partilha atual em texto. Gerar PDF da lista, abrir e partilhar por escolha do utente, com teste de leitura e privacidade.

## M6 — Lembretes

- [ ] **M6.1 · P0 · RF06** AlarmManager, notificações, permissões e reagendamento. Testar som e voz, hora exata, alternativa sem autorização, reinício e fuso. Preservar a data final no reagendamento.
- [ ] **M6.2 · P0 · RF07, RF19** «Tomei» e dois adiamentos de dez minutos. Testar confirmação pelo Início ou histórico após adiar, cancelamento do alarme pendente e expiração sem interação. O prazo inicial é de 30 minutos e só pode aumentar em relação ao mínimo.
- [ ] **M6.3 · P0 · RNF04, RNF05** Medir sete dias em vários aparelhos. Pelo menos 99% dos alertas devem surgir até um minuto após a hora prevista. Incluir app fechada, ecrã bloqueado, modo de avião e reinício.

## M7 — Aprender

- [ ] **M7.1 · P0 · RF24** Dois quizzes locais com três perguntas, áudio, explicação, resultado e repetição. Validar os conteúdos e completar os desafios práticos e teóricos.
- [ ] **M7.2 · P1 · RF14, RF25, RF27** Pontos protegidos no perfil. Implementar atribuição validada uma vez por atividade, progresso por conta e sincronização. Testar repetição, dois dispositivos e ausência de pontos por tomas.
- [ ] **M7.3 · P1 · RF15** Implementar medalhas, níveis e troca de pontos com histórico e validação de saldo.

## M8 — Cuidadores

- [ ] **M8.1 · P0 · RF18** Lista de contactos, edição, remoção e chamada. Exigir o nome do utente ao indicar o primeiro cuidador. Implementar apresentação inicial, consentimento e cancelamento por «PARAR».
- [ ] **M8.2 · P0 · RF19, RNF04** Existe partilha manual. Implementar aviso automático por WhatsApp através de serviço autorizado. Enviar apenas nome e hora após o prazo. Testar fila sem rede, confirmação antes do envio, remoção de contacto e ausência de duplicados.

## M9 — Administração

- [ ] **M9.1 · P2 · RF02, RF17** Criar painel web com autenticação, editor e aprovador, gestão de conteúdos, aprovação antes de publicação e histórico de versões.
- [ ] **M9.2 · P2 · RF16** Criar estatísticas anónimas e exportação Excel. Validar agregação, permissões e impossibilidade de identificar utentes.

## M10 — Validação e entrega

- [ ] **M10.1 · P0 · RNF03, RNF07** A suite local passou 82 testes unitários Android e 16 do importador. Executar os testes instrumentados e os percursos reais em três modelos. Medir abertura abaixo de 3 segundos e lista de medicação abaixo de 2 segundos.
- [ ] **M10.2 · P0 · RF30, RNF06, RNF09** A app pede nova autenticação e elimina documentos, subcoleções e conta. Testar limpeza local, interrupção e retoma, alarmes, acesso de um segundo utente, região UE, App Check e revisão de segurança.
- [ ] **M10.3 · P1 · RNF01, RNF10** Documentar os resultados, declaração de acessibilidade, versões, titularidade e entrega de código, conteúdos, serviços e contas à ULSBE.
