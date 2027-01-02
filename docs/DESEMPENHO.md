# Desempenho e compatibilidade (M10.1)

A proposta pede (RNF03) que a aplicação abra em menos de 3 segundos e que a lista de medicação apareça em menos de 2, medido em pelo menos três telemóveis. O RNF07 pede Android 7.0 ou superior, ecrãs de 5 polegadas ou maiores e teste em três modelos com versões diferentes.

**Estado:** cumpre no emulador. Faltam os três telemóveis reais, por isso a tarefa continua aberta.

## Resultados no emulador (02/01/2027)

Android 17, conta inventada com 15 medicamentos e uma semana de tomas, variante `medicao`, app fechada antes de cada medição. Mediana, com o pior valor entre parênteses, em milissegundos.

| Medida | Limite | Antes (6 vezes) | Depois (12 vezes) |
| --- | --- | --- | --- |
| Primeiro ecrã visível | 3000 | 730 (915) | 771 a 833 (844) |
| Início com a próxima toma | 3000 | 1117 (1255) | 990 a 1131 (1163) |
| Lista de medicação | 2000 | 870 (1045) | 272 a 312 (337) |

As duas versões foram medidas seguidas, pela ordem nova, antiga, nova; por isso a nova tem duas medianas. A lista ficou cerca de três vezes mais rápida. A abertura ficou igual, dentro da variação normal.

Os tempos dependem muito da carga do computador. Noutra altura do mesmo dia, com o emulador mais lento, a versão antiga passou os limites (Início 3110, lista 2273) e uma versão já corrigida cumpriu (Início 2262, lista 957). Com os gráficos do emulador por software, nenhuma cumpriu. Por isso só contam os telemóveis reais.

O emulador e a base de dados estavam no mesmo computador, por isso o tempo da rede não está incluído. O valor de um telemóvel real pode ser maior ou menor.

A variante `debug`, a do botão Run, é muito mais lenta porque o Android não a compila: com o emulador lento, demorou 5,2 s até ao primeiro ecrã, antes das correções. Não serve para verificar o RNF03.

## O que foi corrigido

- Os alarmes de todos os medicamentos eram marcados na thread do ecrã antes de desenhar a lista. Passaram para segundo plano.
- As tomas dos próximos 7 dias eram pedidas para todos os medicamentos ao mesmo tempo. Agora é um de cada vez, e a lista é pedida primeiro.
- Com sessão iniciada, a app abre logo no Início, sem passar pelas boas-vindas.
- Rodar o telemóvel levava a pessoa de volta ao Início. Agora fica no ecrã onde estava, também quando o Android fecha a app para libertar memória.
- No Android 7, criar o canal de notificações usava funções que só existem a partir do Android 8, o que fecharia a app. O botão das definições de notificações tinha o mesmo problema. Foram detetados pelo lint e corrigidos, mas ainda não testados num Android 7.

## Como medir num telemóvel

1. No computador, arranque os emuladores do Firebase na raiz do repositório:
   `npx firebase-tools emulators:start --project demo-ulsplus --config firebase/demo.json --only auth,firestore`
2. Na pasta `src`, compile com `.\gradlew.bat :app:assembleMedicao`. O `google-services.json` precisa do cliente `upca.example.healthsolutions.ulsplus.demo`, como a variante `demo`.
3. Ligue o telemóvel por USB e, na raiz:
   `adb install -r src/app/build/outputs/apk/medicao/app-medicao.apk`
   `adb reverse tcp:9099 tcp:9099`
   `adb reverse tcp:8080 tcp:8080`
4. Abra a app, crie uma conta inventada e adicione alguns medicamentos inventados.
5. Volte ao ecrã principal e compile a app como faz a Play Store (Android 7 ou superior):
   `adb shell cmd package compile -m speed-profile -f upca.example.healthsolutions.ulsplus.demo`
6. Com o ecrã ligado e desbloqueado:
   `powershell -ExecutionPolicy Bypass -File docs\medir-tempos.ps1 -Pacote upca.example.healthsolutions.ulsplus.demo`
7. Copie a tabela que o script escreve para a secção seguinte.

O script só mede tempos: abre e fecha a app e carrega no separador Medicação.

## Telemóveis reais

| Modelo | Android | Primeiro ecrã | Início | Lista | Quem mediu e quando |
| --- | --- | --- | --- | --- | --- |
| Por medir (de preferência Android 7 a 9) | | | | | |
| Por medir | | | | | |
| Por medir | | | | | |
