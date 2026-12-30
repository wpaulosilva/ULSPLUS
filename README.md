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

## Documentos e dados

- [Proposta de Sistema](docs/Proposta_de_Sistema_G11.pdf) e [protótipo](https://www.figma.com/make/WdL0lsEWqSfLzA0SZEwAVH/Literacia-ULSBE-para-Todos?preview-route=%2Flogin)
- [Regras da equipa](CONTRIBUTING.md) e [auditoria da integração](docs/AUDITORIA_2026-12-30.md)
- [Importação do catálogo](dados/medicamentos/README.md), [modelo](docs/MODELO_MEDICAMENTO.md) e [teste do leitor](docs/TESTE_LEITOR_CAIXA.md)
- `firebase/firestore.rules` contém as regras da aplicação, `firebase/demo.json` configura os emuladores locais.
