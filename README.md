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
**Academic Year:** 2026/2027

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

O projeto Firebase do grupo já existe: **`ulsplus`**, com Authentication (Email/Password) ativo e o Firestore na Europa (`europe-west1`).

Para correr a app só falta o ficheiro `google-services.json`, que não está no repositório:

1. Pedir o ficheiro a quem já o tem, ou descarregá-lo na [consola do Firebase](https://console.firebase.google.com/project/ulsplus/settings/general) (Definições do projeto → As suas apps → `ULS+` → `google-services.json`). Para isso, o dono do projeto tem de vos adicionar em **Utilizadores e permissões**.
2. Colocá-lo em `src/app/`.

As regras do Firestore estão em [`firebase/firestore.rules`](firebase/firestore.rules). Depois de as alterar, publicam-se com a [Firebase CLI](https://firebase.google.com/docs/cli) a partir da raiz do repositório:

```bash
firebase deploy --only firestore:rules
```

O utente entra com o **número de telemóvel** e a palavra-passe (Figura 14 do relatório). Como o Firebase Auth usa email, o número é convertido num email interno (`912345678@utente.ulsplus.app`) que o utente nunca vê. Os administradores são utentes com `role = "admin"` no seu documento, alterado à mão na consola.

## Estrutura do repositório

```
ULSPLUS/
├── docs/                         # Documentação do projeto
│   ├── diagramas/                # Casos de uso, classes, sequência, estados e BPMN (PNG)
│   ├── visual-paradigm/          # Projeto .vpp e ficheiros XMI/BPMN para importar
│   ├── ConteudoULS/              # Enunciados e requisitos fornecidos pela ULSBE
│   └── Proposta_de_Sistema_G11.docx / .pdf
├── firebase/
│   └── firestore.rules           # Regras de segurança do Firestore
├── firebase.json / .firebaserc   # Configuração da Firebase CLI (projeto ulsplus)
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

1. Colocar o `google-services.json` em `src/app/` (ver [Configurar o Firebase](#configurar-o-firebase)). Sem ele o build falha.
2. Abrir a pasta **`src/`** no Android Studio (não a raiz do repositório).
3. Aguardar a sincronização do Gradle. Na primeira vez o Gradle descarrega sozinho o JDK 25 que o projeto pede (`gradle/gradle-daemon-jvm.properties`).
4. Executar a configuração `app` num emulador ou num telemóvel com a depuração USB ativa.

Pela linha de comandos (dentro de `src/`):

```powershell
.\gradlew.bat :app:assembleDebug   # Windows
```

```bash
./gradlew :app:assembleDebug      # Linux / macOS
```

O APK fica em `src/app/build/outputs/apk/debug/app-debug.apk`.

### Versões testadas

Build e testes unitários (`:app:assembleDebug :app:testDebugUnitTest`) a passar em 13/12/2026 com:

| Ferramenta | Versão |
|---|---|
| JDK | 25 (Temurin 25.0.5) |
| Gradle (wrapper) | 9.6.0 |
| Android Gradle Plugin | 9.4.1 |
| Kotlin | 2.4.10 |
| Android SDK Platform (compileSdk / targetSdk) | 37 |
| Build-Tools | 37.0.0 |
| minSdk | 24 |

### Emulador no Windows

Se o emulador não arrancar com um erro de aceleração (`hypervisor driver is not installed`), é preciso ativar a **Plataforma do Hipervisor do Windows** em *Ativar ou desativar funcionalidades do Windows* e reiniciar o PC. A virtualização (SVM / VT-x) também tem de estar ligada na BIOS. Em alternativa, usar um telemóvel Android por USB.
