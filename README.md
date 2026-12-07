# ULS+ (ULSPLUS)

Aplicação Android para **idosos utentes da ULS** (Unidade Local de Saúde), pensada para ajudar no dia a dia da sua saúde, com foco em **acessibilidade**: texto grande, alto contraste, botões grandes e opção «Ouvir» nas informações importantes.


---

## Projeto académico — **Grupo 11**.

| Name | Student No. |
|------|-------------|
| João Pereira | a31505 |
| Paulo Silva | a31506 |
| Vítor Rezende | a31521 |
| Leonardo Costa | a31528 |

**Institution:** Instituto Politécnico do Cávado e do Ave — Escola Superior de Tecnologia  
**Degree:** Licenciatura em Engenharia de Sistemas Informáticos  
**Academic Year:** 2025/2026

---

## Funcionalidades principais

A aplicação está organizada em quatro separadores (barra inferior, como no Figma):

- **Início** — dúvidas (perguntas e respostas com pesquisa), notícias da ULS e botão «Preciso de ajuda».
- **Segurança** — conceitos de segurança do utente: quedas, identificação correta, medicamentos, exames e cirurgias.
- **Medicação** — reconhecimento do medicamento (caixa / Data Matrix), dados do Infarmed e lembretes das tomas.
- **Aprender** — quizzes e desafios com pontos, trocáveis por prémios.

Inclui ainda contas de utilizador (criar conta / entrar).

### Estado atual

- [x] Boas-vindas, criar conta e entrar (Firebase Auth) com os dados guardados no Firestore (`users/{uid}`)
- [x] Navegação entre os quatro separadores e terminar sessão
- [ ] Conteúdos informativos (quando a ULS os disponibilizar)
- [ ] Reconhecimento de medicamentos e lembretes
- [ ] Quizzes, pontos e prémios

## Tecnologias

- Kotlin
- Jetpack Compose + Material 3, Navigation Compose
- Firebase Auth e Cloud Firestore
- Hilt (injeção de dependências) + KSP
- Arquitetura das aulas de PDM: `View` → `ViewModel` (`StateFlow`) → repositório (`Flow<ResultWrapper>`)
- Gradle (Kotlin DSL) com version catalog (`libs.versions.toml`)
- minSdk 24

## Configurar o Firebase

O projeto precisa do ficheiro `google-services.json`, que não está no repositório.

1. Na [consola do Firebase](https://console.firebase.google.com), criar um projeto e adicionar uma app Android com o pacote `upca.example.healthsolutions.ulsplus`.
2. Descarregar o `google-services.json` e colocá-lo em `src/app/`.
3. Em **Authentication > Sign-in method**, ativar **Email/Password**.
4. Criar a base de dados **Firestore** e colar as regras de [`firebase/firestore.rules`](firebase/firestore.rules).

O utente entra com o **número de telemóvel** e a palavra-passe (Figura 14 do relatório). Como o Firebase Auth usa email, o número é convertido num email interno (`912345678@utente.ulsplus.app`) que o utente nunca vê. Os administradores são utentes com `role = "admin"` no seu documento, alterado à mão na consola.

## Estrutura do repositório

```
ULSPLUS/
├── docs/                         # Documentação do projeto
│   ├── Diagramas_G11/            # Diagramas (casos de uso, classes, sequência, estados, BPMN...)
│   ├── Proposta_de_Sistema_G11.docx
│   └── Prompts_Figma_G11.md      # Especificação dos ecrãs (design)
├── firebase/
│   └── firestore.rules           # Regras de segurança do Firestore
└── src/                          # Projeto Android Studio
    ├── app/
    │   ├── build.gradle.kts
    │   ├── google-services.json  # (não versionado) configuração do Firebase
    │   └── src/
    │       ├── main/
    │       │   ├── AndroidManifest.xml
    │       │   ├── java/upca/example/healthsolutions/ulsplus/
    │       │   │   ├── MainActivity.kt   # NavHost, rotas (sealed class Screen) e barras
    │       │   │   ├── ULSPlusApp.kt     # @HiltAndroidApp
    │       │   │   ├── AppModule.kt      # Fornece FirebaseAuth e FirebaseFirestore
    │       │   │   ├── Helpers.kt        # Extensões (telemóvel, datas)
    │       │   │   ├── models/           # Utente
    │       │   │   ├── repositories/     # LoginRepository, UserRepository, ResultWrapper
    │       │   │   └── ui/
    │       │   │       ├── welcome/ login/ register/   # Ecrãs sem sessão
    │       │   │       ├── inicio/ seguranca/ medicacao/ aprender/   # Separadores
    │       │   │       ├── profile/      # ViewModel com os dados do utente
    │       │   │       ├── components/   # Barras e componentes reutilizáveis
    │       │   │       └── theme/        # Cores, tipografia e tema Compose
    │       │   └── res/                  # Recursos (strings, ícones, temas)
    │       ├── test/                     # Testes unitários
    │       └── androidTest/              # Testes instrumentados
    ├── gradle/                   # Wrapper e catálogo de versões
    ├── build.gradle.kts
    └── settings.gradle.kts
```

## Como executar

1. Abrir a pasta **`src/`** no Android Studio.
2. Aguardar a sincronização do Gradle.
3. Executar a configuração `app` num emulador ou dispositivo.

Ou pela linha de comandos (dentro de `src/`):

```bash
./gradlew assembleDebug
```
