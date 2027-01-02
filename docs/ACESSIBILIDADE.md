# Acessibilidade (M10.3)

Verificação de 02/01/2027 para RNF01 e RNF02. Serve de base à declaração de acessibilidade, que é a ULSBE que emite e publica.

**Estado:** a app ainda não pode ser declarada conforme. Falta a avaliação que a lei pede e há pontos por corrigir, listados abaixo.

## O que a lei pede

O [Decreto-Lei n.º 83/2018](https://www.cm-cantanhede.pt/mcsite/Media/upload/2020/2020724105559_Dl832018.pdf) aplica-se às aplicações móveis das entidades públicas. Confirmar se houve alterações ao diploma antes de publicar.

| Artigo | O que pede | Estado na ULS+ |
| --- | --- | --- |
| Anexo | Nível AA das WCAG 2.1 / EN 301 549 | Por avaliar |
| 8.º, n.º 1 | Declaração no modelo oficial, com o que não é acessível, o motivo e as alternativas | Rascunho abaixo |
| 8.º, n.º 3 | Declaração no site do proprietário, com ligação na ficha da loja e na página de ajuda da app | Por fazer |
| 9.º, n.º 2 a) | Avaliação automática dos ecrãs com um validador de uso corrente | Por fazer. Os testes abaixo são nossos e não a substituem |
| 9.º, n.º 2 b) | Avaliação manual com a lista de verificação para aplicações móveis de acessibilidade.gov.pt | Por fazer |
| 9.º, n.º 2 c) | Testes com pessoas com deficiência (recomendado) | Por fazer |
| 10.º | Relatório público da avaliação, com ligação na declaração | Por fazer |
| 12.º | Forma de qualquer pessoa comunicar um problema, por vários canais | A ULSBE indica os contactos |
| 13.º | Indicar como apresentar queixa | No rascunho |

## O que foi verificado

Testes automáticos num emulador Android 17, com dados inventados.

| Requisito | Como foi verificado | Resultado |
| --- | --- | --- |
| Zonas de toque de 48 dp, com nome para o TalkBack | `BotoesAcessiveisTest`, em 27 ecrãs ou estados | Passa |
| Contraste de 4,5:1 | `ContrasteTest`, em 11 pares de cores de texto | Passa nesses pares. Os restantes não foram medidos |
| Letra de 18 sp | Procura no código de todos os tamanhos abaixo de 18 | Passa, com as exceções abaixo |
| Letra aumentada no Android | `LetraGrandeTest` e `AcessibilidadeTest` | Passa nos ecrãs testados |
| Tablet | `TabletTest`, em 23 ecrãs ou estados | Passa |
| Nomes lidos pelo TalkBack | `AcessibilidadeTest`, `LoginAcessibilidadeTest` e `TalkBackTomasTest` | Passa. Falta usar o TalkBack num telemóvel real |

Nesta revisão passaram de 14 ou 16 para 18 sp o horário e a morada dos contactos, a fonte das notícias, a etiqueta dos guias de consulta e o título «Próxima toma».

## O que não está acessível

| Problema | Alternativa atual | O que falta |
| --- | --- | --- |
| Os nomes da barra de baixo têm 14 sp e só crescem até 125% | Cada separador tem ícone, e o TalkBack lê o nome | Rever o desenho da barra |
| O botão «Ouvir» do topo de alguns ecrãs tem 16 sp | Tem ícone e nome | Passar a 18 sp se couber |
| Há ecrãs sem «Ouvir» (lista abaixo) | TalkBack | Confirmar se algum precisa |
| Os PDF da literacia são da ULSBE e não foram avaliados | Resumo por partes e «Ouvir» na app | A ULSBE avalia os PDF |
| O TalkBack salta as imagens das notícias, sem as descrever | Texto com «Ouvir» | Ler a descrição que vier do site da ULSBE, quando existir |

## Ecrãs com «Ouvir»

| Com «Ouvir» | Sem «Ouvir» |
| --- | --- |
| Criar conta | Boas-vindas e Entrar |
| Ajuda e Contactos | Início |
| Segurança, temas, quedas, cartões e lista da casa | Lista de notícias |
| Consultas | Histórico e Perguntas |
| Literacia e cada capítulo | Pesquisa de medicamentos |
| Cada notícia | Aprender, jogo da memória e «Brevemente» |
| Medicação e aviso de repetição no formulário | |
| Ficha do medicamento | |
| Quiz | |
| Cuidadores, Os meus pontos e Perfil, com o aviso de apagar a conta | |

O RNF02 pede áudio em todas as explicações e conteúdos importantes. Os ecrãs sem «Ouvir» têm sobretudo botões, listas e campos. A equipa e a ULSBE confirmam se chega.

O «Ouvir» precisa de uma voz em português instalada no telemóvel. Se faltar, a app avisa.

## Rascunho da declaração

A ULSBE passa este texto para o modelo oficial, com o gerador indicado em [acessibilidade.gov.pt](https://www.acessibilidade.gov.pt/gerador), depois da avaliação. Os campos entre parênteses retos estão por preencher. Não publicar antes disso.

> **Declaração de acessibilidade da aplicação ULS+**
>
> A Unidade Local de Saúde de Barcelos/Esposende compromete-se a disponibilizar a aplicação móvel ULS+ em conformidade com o Decreto-Lei n.º 83/2018, de 19 de outubro.
>
> Esta declaração aplica-se à ULS+ para Android, versão [versão publicada].
>
> **Estado de conformidade:** [plenamente, parcialmente ou não conforme, segundo a avaliação].
>
> **Conteúdo não acessível:** [pontos que ainda existirem da tabela «O que não está acessível», com o motivo e a alternativa].
>
> **Avaliação:** [data, método, quem avaliou e ligação para o relatório].
>
> **Contacto:** para comunicar um problema ou pedir informação num formato acessível: [email], [telefone], [morada].
>
> **Queixa:** uma pessoa com deficiência que tenha sido tratada de forma menos favorável pode apresentar queixa nos termos do artigo 13.º do Decreto-Lei n.º 83/2018, por exemplo no formulário do [Instituto Nacional para a Reabilitação](https://www.inr.pt/formulario-de-queixa).
>
> Declaração de [data], revista em [data].

## Por fazer

| O quê | Quem |
| --- | --- |
| Percorrer a app com o TalkBack e letra no máximo num telemóvel real | Equipa |
| Correr um validador nos ecrãs, por exemplo o Accessibility Scanner da Google | Equipa |
| Preencher a lista de verificação de acessibilidade.gov.pt | Equipa e ULSBE |
| Testar com utentes, de preferência com pessoas com deficiência | ULSBE e equipa |
| Ouvir os textos num telemóvel real e confirmar a lista de ecrãs com «Ouvir» | Equipa e ULSBE |
| Indicar os contactos, emitir e publicar a declaração | ULSBE |
| Pôr a ligação na página de ajuda da app e na loja, depois de publicada | Equipa |
