# ULS+ — Literacia ULSBE para Todos

Aplicação Android do Grupo 11 do IPCA, Engenharia de Sistemas Informáticos, Projeto Aplicado 2026/2027. João Pereira, Paulo Silva, Vítor Rezende e Leonardo Costa.

O Início dá acesso à próxima toma, ajuda, consultas, contactos, literacia, perguntas e cuidadores. A navegação tem Início, Medicação, Aprender e Segurança. Ver o [roadmap](ROADMAP.md) para distinguir as funcionalidades implementadas das tarefas pendentes.

## Testar

Para o pacote Windows, seguir o [guião de teste](docs/TESTAR.md). A demo usa o Firebase local, uma conta fictícia e o catálogo de demonstração. O catálogo e os conteúdos educativos ainda requerem validação.

Para compilar, abrir `src/` no Android Studio. O projeto usa Kotlin, Compose, Hilt, Firebase, Gradle 9.6.0, AGP 9.4.1, JDK 25, SDK 37 e Build Tools 36.0.0. O mínimo é Android 7 (API 24).

```powershell
cd src
.\gradlew.bat :app:assembleDemo :app:testDemoUnitTest :app:assembleDemoAndroidTest -PulsTestBuild=demo
```

O APK fica em `src/app/build/outputs/apk/demo/app-demo.apk`. Para a variante normal, obter do responsável pelo Firebase o ficheiro `src/app/google-services.json` do projeto de teste para `upca.example.healthsolutions.ulsplus`. Ativar autenticação por email e palavra-passe e configurar Firestore com as regras revistas. Executar `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest`. Manter a configuração privada fora do Git.

## Documentos e dados

- [Proposta de Sistema](docs/Proposta_de_Sistema_G11.pdf) e [protótipo](https://www.figma.com/make/WdL0lsEWqSfLzA0SZEwAVH/Literacia-ULSBE-para-Todos?preview-route=%2Flogin)
- [Regras da equipa](CONTRIBUTING.md) e [auditoria da integração](docs/AUDITORIA_2026-12-30.md)
- [Importação do catálogo](dados/medicamentos/README.md), [modelo](docs/MODELO_MEDICAMENTO.md) e [teste do leitor](docs/TESTE_LEITOR_CAIXA.md)
- `firebase/firestore.rules` contém as regras da aplicação, `firebase/demo.json` configura os emuladores locais.
