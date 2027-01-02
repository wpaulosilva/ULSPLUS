# Privacidade e segurança (M10.2)

Verificação de 02/01/2027 para RF30, RNF06 e RNF09, organizada pelos grupos da norma OWASP MASVS. Foi uma revisão do código com testes no emulador. Não é uma auditoria externa.

## Resultado

| Grupo | O que se verificou | Estado |
| --- | --- | --- |
| Dados no telemóvel | Medicação, tomas, perguntas e cuidadores só na área privada da app. Cópias de segurança e passagem para outro telemóvel excluem estes dados | Certo |
| Sair da conta | Saem a cópia local do Firestore, os alarmes, a fila de avisos, as notificações, a foto da caixa e o PDF | Corrigido: a cópia local ficava |
| Apagar a conta | Saem os dados e a conta no servidor e tudo o que está no telemóvel | Corrigido: ver abaixo |
| Registos (logs) | Sem nomes, medicamentos, emails ou palavras-passe | Certo |
| Ligação | Só HTTPS na versão final. O acesso sem cifra a `127.0.0.1` existe apenas em `debug` e `demo` | Certo |
| Entrada | Palavra-passe gerida pelo Firebase, nunca guardada pela app, e pedida outra vez para apagar a conta | Certo |
| Acesso aos dados | Com duas contas: a segunda não lê, não lista, não muda e não apaga nada da primeira. Sem sessão também não | Certo no emulador |
| Componentes da app | Só o ecrã principal da ULS+ está aberto a outras aplicações, e sem sessão não mostra dados | Certo |
| Publicidade | Sem identificador de publicidade | Certo |
| Segredos no Git | O `google-services.json` que existe no histórico é o de demonstração, com chave inventada | Certo |

## O que mudou ao apagar a conta

- Os cuidadores saem primeiro, para desligar logo os avisos.
- Os dados são lidos do servidor, e não da cópia do telemóvel, que pode estar incompleta.
- As tomas são apagadas duas vezes, porque outro ecrã podia renová-las a meio.
- Se a rede falhar a meio, a app responde com um erro em vez de ficar à espera. Repetir acaba o que faltava.

## Sair da conta sem internet

Se houver tomas por enviar, a cópia local fica no telemóvel, na área privada da app. Apagá-la perdia essas tomas. Sai quando a pessoa voltar a entrar e sair com internet.

## Por fazer

| O quê | Quem |
| --- | --- |
| Publicar as regras do Firestore e repetir o teste das duas contas no projeto de teste | Responsável pelo Firebase |
| Confirmar na consola que o Firestore e as funções estão em `europe-west1` | Responsável pelo Firebase |
| Ativar o App Check com Play Integrity e exigi-lo no Firestore, na autenticação e nas funções | Responsável pelo Firebase, depois a app |
| Limitar a chave da API ao identificador e à assinatura da app | Responsável pelo Firebase |
| Decidir se a palavra-passe passa de 6 para 8 caracteres no registo | Equipa |
| Atualizar o `cheerio` quando sair uma versão corrigida e repetir `npm audit` (ver abaixo) | Quem mantém a função |
| Percorrer a versão final, já assinada, num telemóvel real | Antes de publicar |
| Repetir num telemóvel real: sair, apagar a conta e apagar sem rede | Equipa |

## Versão final reduzida

A variante `release` tira o código que a app não usa e troca os nomes das classes. O APK passou de 81,8 para 68,4 MB. Os modelos do Firestore ficam de fora, em `src/app/regras-release.pro`, porque são lidos pelo nome dos campos: um modelo novo tem de ficar na pasta `models`.

A `medicao` é reduzida da mesma forma e usa os emuladores. Serve para experimentar antes de publicar. Foi percorrida no emulador Android 17: criar conta, medicação, catálogo, lembrete, histórico, lista em PDF, cuidadores, perguntas, notícias e apagar a conta. A câmara abriu e o leitor arrancou, mas falta ler uma caixa real nesta versão.

Em cada publicação, guardar `src/app/build/outputs/mapping/release/mapping.txt`. Sem ele não se percebem os erros que vierem dos telemóveis.

## Dependências das funções

Em 02/01/2027 passaram para `firebase-admin` 14.7, `firebase-functions` 7.4 e `cheerio` 1.2. O `npm audit` desceu de 17 para 9 avisos (8 graves e 1 moderado), todos do `cheerio` e das bibliotecas que ele traz. Ainda não há versão corrigida.

São avisos de páginas feitas de propósito para gastar tempo ou memória. A função só lê a página do Infomed, por HTTPS, sem seguir para outros sites, com limite de tempo e no máximo duas cópias a correr. Não usar `npm audit fix --force`: instala um `cheerio` muito antigo.

## Repetir os testes

Regras, com duas contas:

```powershell
npx firebase-tools emulators:exec --project demo-ulsplus --config firebase/demo.json --only firestore "node firebase/regras.test.cjs"
```

Leitura do Infomed, com uma página inventada e sem contactar o site:

```powershell
node --test functions/infomed.test.js
```

No Android, com a app instalada: `CopiaLocalTest`, `LimpezaECancelarTest` e `PreferenciasUtenteTest`.
