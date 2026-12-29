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

A aplicação está organizada em quatro separadores:

- **Medicação** (ecrã inicial) — próxima toma, adicionar medicamentos e lembretes.
- **Aprender** — informação útil (cirurgia, alta, evitar quedas), quizzes e prémios.
- **Segurança** — conselhos e prevenção.
- **Ajuda** — botão «Preciso de ajuda» e contactos.

Inclui ainda contas de utilizador (criar conta / entrar) e informação sobre como marcar e desmarcar consultas.

## Tecnologias

- Kotlin
- Jetpack Compose + Material 3
- Gradle (Kotlin DSL) com version catalog (`libs.versions.toml`)
- minSdk 24

## Estrutura do repositório

```
ULSPLUS/
├── docs/                         # Documentação do projeto
│   ├── Diagramas_G11/            # Diagramas (casos de uso, classes, sequência, estados, BPMN...)
│   ├── Proposta_de_Sistema_G11.docx
│   └── Prompts_Figma_G11.md      # Especificação dos ecrãs (design)
└── src/                          # Projeto Android Studio
    ├── app/
    │   ├── build.gradle.kts
    │   └── src/
    │       ├── main/
    │       │   ├── AndroidManifest.xml
    │       │   ├── java/upca/example/healthsolutions/ulsplus/
    │       │   │   ├── MainActivity.kt
    │       │   │   └── ui/theme/         # Cores, tipografia e tema Compose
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

## Configurar o Firebase e testar (ROADMAP M10.3)

> Secção juntada no branch `feature/inicio-login`. O resto do README fica como estava.

**1. Ficheiro do Firebase (não está no repositório)**
- Na [consola do Firebase](https://console.firebase.google.com/), projeto `ulsplus` › Definições do projeto › A sua app Android › descarregar `google-services.json`.
- Pôr o ficheiro em `src/app/google-services.json`. Está no `.gitignore`: **não enviar para o Git**.

**2. Regras do Firestore**
- As regras estão em `firebase/firestore.rules`. Para as mudar, copiar o texto todo para Firestore Database › Regras e carregar em «Publicar» (combinar com a equipa antes).
- Cada utente só lê e escreve os seus dados, em `users/{uid}/...`: `medicacoes`, `tomas`, `perguntas`, `cuidadores` e `checklist`. O catálogo `medicamentos/{código}` é só de leitura.

**3. Correr os testes** (dentro de `src/`, com um emulador ligado para os do emulador)

```bash
./gradlew :app:testDebugUnitTest            # testes unitários (sem emulador)
./gradlew :app:connectedDebugAndroidTest    # testes no emulador
```

Os testes no emulador que usam a base de dados criam um Firestore à parte, **sem internet**, com contas de teste novas: não mexem nos dados de ninguém.

**4. Contas para demonstração**
- Criar a conta na própria app («Criar conta») com um email de teste. Não usar dados de utentes reais.

**Limitações conhecidas (a ver no ROADMAP)**
- O catálogo de medicamentos ainda está vazio (M4.1–M4.3): ler a caixa reconhece o código, mas não encontra a ficha.
- Os lembretes ainda não foram testados num telemóvel real (M6.3).
- Os textos de quizzes, checklist e cartões vêm do Figma e estão marcados no código como demonstração, a validar pela ULSBE.
