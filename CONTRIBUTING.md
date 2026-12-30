# ULS+ — Trabalhar em conjunto na main

A equipa usa uma única branch de trabalho, `main`. Cada pessoa trabalha no seu clone e passa a vez à seguinte depois de publicar e testar. O projeto Android está em `src/`. A [proposta](docs/Proposta_de_Sistema_G11.pdf) define o comportamento e o [Figma](https://www.figma.com/make/WdL0lsEWqSfLzA0SZEwAVH/Literacia-ULSBE-para-Todos?preview-route=%2Flogin) orienta os ecrãs.

## Primeira sincronização

Para um clone novo, executar na pasta que o vai conter.

```powershell
git clone https://github.com/wpaulosilva/ULSPLUS.git
cd ULSPLUS
git status -sb
```

Para um clone antigo, verificar primeiro todas as alterações. Guardar os ficheiros locais e ignorados importantes, incluindo a configuração Firebase, numa cópia privada. Se houver alterações, guardar o trabalho num commit com os ficheiros escolhidos ou num stash com `git stash push -u -m "Antes da integração"`. Guardar o nome da branch e o identificador do commit. Depois:

```powershell
git fetch origin
git branch -vv
git log --oneline origin/main..HEAD
git switch main
git pull --ff-only origin main
git status -sb
```

Se a lista mostrar commits locais, rever as diferenças antes de aplicar apenas os commits necessários com `git cherry-pick <commit>`. Para recuperar um stash, usar `git stash list` e `git stash apply 'stash@{0}'` após confirmar a entrada. Conservar a cópia até validar. Se o pull falhar, parar e comparar o histórico com o colega. As branches antigas estão no histórico de `main`.

## Cada sessão

1. Escolher uma tarefa do [roadmap](ROADMAP.md), indicar quem está a trabalhar e combinar a passagem de vez. Confirmar `git status -sb` e atualizar antes de abrir o Android Studio.
2. Editar o projeto partilhado. Reutilizar os componentes Compose, repositórios e modelos existentes. Manter textos em português de Portugal e validar letra grande, contraste, toque, áudio e estados de erro.
3. Executar os testes abaixo e verificar o percurso alterado no Android. Atualizar a tarefa com o que foi testado, o que falta e o commit.
4. Selecionar os ficheiros com `git add <ficheiros>`, rever `git diff --cached` e executar `git diff --cached --check`. Publicar uma alteração coerente de cada vez.

```powershell
git commit -m "M5.2 Comparar substâncias ativas no catálogo"
git pull --rebase origin main
git push origin main
git status -sb
```

Se o rebase integrar alterações de outro colega, repetir os testes antes do push. Se houver conflitos, resolver e executar `git rebase --continue`, ou voltar ao estado anterior com `git rebase --abort`. Um push recusado exige nova sincronização. Evitar `push --force`, `reset --hard`, `clean -fdx` e pastas duplicadas. Uma regressão publicada resolve-se com `git revert <commit>` e novo push após teste.

## Testes e dados

```powershell
cd src
.\gradlew.bat :app:assembleDemo :app:testDemoUnitTest :app:assembleDemoAndroidTest -PulsTestBuild=demo
.\gradlew.bat :app:connectedDemoAndroidTest -PulsTestBuild=demo
```

O último comando exige um Android ligado. Para testar o importador, instalar as dependências em `dados/medicamentos/requirements.txt` e executar `python -m unittest` nessa pasta. Seguir o [guião da demonstração](docs/TESTAR.md).

Usar contas e dados fictícios. Manter `src/app/google-services.json`, chaves, credenciais e dados locais fora do Git. O JSON em `src/app/src/demo/` é uma configuração fictícia exclusiva da demo. Rever regras e dados com duas contas e o proprietário do Firebase antes de qualquer publicação. Nunca publicar credenciais nem recolher dados pessoais em capturas, testes ou logs.

**Passagem de vez** — indicar na tarefa o commit em `main`, os testes e o dispositivo, as limitações e a próxima ação. Fechar apenas com os critérios do roadmap verificados.

**Assistentes de IA** — pedir uma alteração delimitada e rever o diff antes de publicar. Exemplo de pedido.

> Implementa M5.2 no projeto Android existente em src/. Lê a proposta e o roadmap. Reutiliza o modelo e o repositório, testa as associações e explica os casos que ficam por validar. Mantém o trabalho local até à revisão. Não publiques regras, dados ou credenciais.
