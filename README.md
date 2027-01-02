# ULS+ — Literacia ULSBE para Todos

Aplicação Android do Grupo 11 do IPCA, Engenharia de Sistemas Informáticos, Projeto Aplicado 2026/2027. João Pereira, Paulo Silva, Vítor Rezende e Leonardo Costa.

O Início dá acesso à próxima toma, ajuda, consultas, contactos, literacia, perguntas e cuidadores. A navegação tem Início, Medicação, Aprender e Segurança. Ver o [roadmap](ROADMAP.md) para distinguir as funcionalidades implementadas das tarefas pendentes.

## Testar

Seguir o [guião de teste](docs/TESTAR.md) com o projeto Firebase de teste e caixas reais. O catálogo e os conteúdos educativos ainda requerem validação.

Para compilar, abrir `src/` no Android Studio. O projeto usa Kotlin, Compose, Hilt, Firebase, Gradle 9.6.0, AGP 9.4.1, JDK 25, SDK 37 e Build Tools 36.0.0. O mínimo é Android 7 (API 24).

Obter do responsável pelo Firebase o ficheiro `src/app/google-services.json` do projeto de teste para `upca.example.healthsolutions.ulsplus`. Confirmar a autenticação por email e palavra-passe e as regras do Firestore.

```powershell
cd src
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest
```

O APK fica em `src/app/build/outputs/apk/debug/app-debug.apk`. Todas as variantes usam configuração local fora do Git. A variante `demo` existente requer o seu próprio ficheiro `src/app/src/demo/google-services.json` para `upca.example.healthsolutions.ulsplus.demo`.

## Pesquisa de medicamentos no Infomed

A variante `debug` chama `consultarMedicamento` em `europe-west1` com a sessão Firebase do utente. O pedido contém o número de registo de sete algarismos ou o nome e a forma farmacêutica. A app lê o texto da fotografia no telemóvel e usa a dosagem para ordenar os resultados. A função usa a pesquisa avançada do Infomed e devolve a identificação disponível. A app consulta o Firestore se a pesquisa falhar ou não devolver resultados.

### Testar num telemóvel por USB sem publicar a função

O emulador executa a função no computador e consulta o Infomed real. A autenticação e o Firestore continuam a usar o projeto partilhado. Use uma conta de teste. Na raiz do repositório, com o Firebase CLI autenticado, execute e deixe o terminal aberto.

```powershell
npm ci --prefix functions
firebase emulators:start --only functions --project ulsplus
```

Num segundo terminal, com a depuração USB ativa e um telemóvel ligado, execute os comandos seguintes. Repita o `adb reverse` se voltar a ligar o cabo.

```powershell
adb -d reverse tcp:5001 tcp:5001
.\src\gradlew.bat -p src :app:assembleDebug -PulsFuncoesLocais=true
adb -d install -r src/app/build/outputs/apk/debug/app-debug.apk
```

Abra **Medicação → Adicionar medicamento → Escrever o número de registo (NN)**. Pesquise `3854585` e confirme a origem **Infomed (INFARMED)** e a forma **Comprimido**. O número `5397435` corresponde à apresentação em cápsulas. Para um teste com a câmara, use o DataMatrix de uma caixa com NN e compare o resultado com a embalagem. Pode sair do formulário sem guardar.

Para testar a fotografia, abra **Fotografar a caixa**, reveja os campos e siga o [guião do leitor](docs/TESTE_LEITOR_CAIXA.md#3-fotografia-da-caixa-m46).

Para usar o botão **Run** do Android Studio, adicione `ulsFuncoesLocais=true` ao ficheiro local `src/local.properties` e volte a compilar a variante `debug`. A opção de linha de comandos tem prioridade. Para voltar à função publicada, retire a linha ou altere o valor para `false`. Para terminar o teste, pare o emulador com Ctrl+C e execute `adb -d reverse --remove tcp:5001`.

Se a pesquisa falhar, confirme que o emulador continua ativo e que `adb -d reverse --list` inclui `tcp:5001 tcp:5001`. Se faltar, volte a executar `adb -d reverse tcp:5001 tcp:5001`. A compilação local e a ligação USB são necessárias mesmo quando o telemóvel tem internet.

### Publicar a função

Para publicar a função, confirmar o âmbito da resposta do CIMI (M4.0), o projeto Firebase de teste e o plano Blaze (M4.5a). Usar Node.js 22 e a Firebase CLI autenticada. Na raiz do repositório, confirmar que o identificador do projeto da configuração Android é `ulsplus`.

```powershell
npm ci --prefix functions
firebase deploy --only functions:consultarMedicamento --project ulsplus
firebase functions:list --project ulsplus
.\src\gradlew.bat -p src :app:assembleDebug -PulsFuncoesLocais=false
```

Verificar que a função está em `europe-west1`. Instalar o APK e desligar o cabo USB. Com o telemóvel ligado à internet, testar a leitura de um DataMatrix com NN e a introdução manual do NN. Em ambos os casos, confirmar a origem **Infomed (INFARMED)**.

Para verificar a consulta ao Infomed sem publicar a função, usar um número real de uma caixa. O comando seguinte consulta a apresentação portuguesa com o número 3854585.

```powershell
node -e "require('./functions/infomed').consultarInfomed('3854585').then(console.log)"
```

## Documentos e dados

- [Proposta de Sistema](docs/Proposta_de_Sistema_G11.pdf) e [protótipo](https://www.figma.com/make/WdL0lsEWqSfLzA0SZEwAVH/Literacia-ULSBE-para-Todos?preview-route=%2Flogin)
- [Regras da equipa](CONTRIBUTING.md) e [auditoria da integração](docs/AUDITORIA_2026-12-30.md)
- [Entrega à ULSBE](docs/ENTREGA.md) e [acessibilidade](docs/ACESSIBILIDADE.md)
- [Importação do catálogo](dados/medicamentos/README.md), [modelo](docs/MODELO_MEDICAMENTO.md) e [teste do leitor](docs/TESTE_LEITOR_CAIXA.md)
- `firebase/firestore.rules` contém as regras da aplicação, `firebase/demo.json` configura os emuladores locais.
