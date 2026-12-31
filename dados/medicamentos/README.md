# Dados de medicamentos (ROADMAP M4.2)

Script que cria o catálogo da app a partir de dados públicos. Os campos estão em [`docs/MODELO_MEDICAMENTO.md`](../../docs/MODELO_MEDICAMENTO.md).

## Fontes e condições

Consultadas em 30/12/2026.

| Fonte | Como usamos |
|---|---|
| **EMA** (Agência Europeia de Medicamentos) | Importação automática |
| **Infomed** (Infarmed) | Consulta da [pesquisa avançada](https://extranet.infarmed.pt/INFOMED-fo/pesquisa-avancada.xhtml) prevista em [M4](../../ROADMAP.md#m4--catálogo-e-identificação). A equipa recebeu resposta positiva do CIMI. Confirmar o âmbito em M4.0 antes de automatizar a consulta. |
| **Caixas portuguesas** | À mão, em `correspondencias_pt.csv` |

O importador atual usa dados da EMA. Para apresentações com autorização nacional, obter os dados de uma fonte autorizada ou confirmar a identificação pela embalagem.

## Ficheiros

| Ficheiro | O que é |
|---|---|
| `lista_ema.txt` | Medicamentos a importar. A equipa e a ULSBE definem a seleção para o catálogo local. |
| `correspondencias_pt.csv` | Caixas portuguesas confirmadas à mão (ainda vazio) |
| `importar.py` | Cria `medicamentos.json` e `relatorio.md` |
| `medicamentos.json` | O catálogo. Não se edita à mão |
| `relatorio.md` | O que entrou, o que ficou de fora e porquê |
| `enviar.py` | Envia o catálogo para o Firestore |
| `test_importar.py` | Testes unitários do importador, executados sem internet |
| `infomed.py` | Busca as fichas do Infomed e cria `infomed/medicamentos_infomed.json` |
| `pesquisa.py` | Texto de pesquisa (`nomePesquisa`, `substanciaPesquisa`), igual ao da app |
| `test_infomed.py` | Testes do importador do Infomed, sem internet |
| `infomed/` | Fichas e catálogo do Infomed. **Fica fora do Git** |

## Como usar

Precisa do Python 3.11 ou mais recente. Nesta pasta:

```powershell
python -m pip install -r requirements.txt
python importar.py
python -m unittest
```

A primeira vez demora uns minutos, porque a EMA recusa muitos pedidos seguidos. Os documentos ficam em `cache/`; para ir buscar dados novos, apaga-se essa pasta.

### Enviar para o Firestore

Só depois de a equipa concordar. Precisa da chave de uma conta de serviço (consola do Firebase → Definições do projeto → Contas de serviço). **A chave dá acesso total ao projeto: guarda-se fora do repositório e nunca vai para o Git.**

```powershell
$env:GOOGLE_APPLICATION_CREDENTIALS = "C:\caminho\fora\do\repositorio\chave.json"
python enviar.py ID-DO-PROJETO
python enviar.py ID-DO-PROJETO --confirmar
```

Sem `--confirmar` só mostra o que ia fazer. Não apaga nada: avisa se houver fichas no Firestore que já não estão no ficheiro.

## Catálogo do Infomed

Para a leitura da caixa e a pesquisa terem os medicamentos vendidos em Portugal. Só usa a biblioteca do Python. Nesta pasta:

```powershell
python infomed.py buscar
python infomed.py preparar
python -m unittest
```

- `buscar` abre a pesquisa avançada com os medicamentos **com autorização em vigor e comercializados** e lê a ficha de cada um, um pedido de cada vez e com uma pausa. Demora horas. Se parar ou faltar a internet, volta-se a correr e continua onde ficou.
- `preparar` cria um documento por embalagem **comercializada** (ou temporariamente indisponível), com o número de registo (o `(714)` da caixa) como id. Tem o nome, as substâncias ativas, a forma, a dosagem, a embalagem e o titular. O Infomed não tem «para que serve» nem «como tomar»: esses campos ficam vazios.
- `apresentacaoPt` fica `true`, porque o número de registo vem do Infarmed. `verificado` fica `false`.
- Para enviar: `python enviar.py ID-DO-PROJETO --ficheiro infomed/medicamentos_infomed.json` (primeiro sem `--confirmar`). São cerca de 11 mil escritas; o plano gratuito deixa 20 mil por dia.
- Os dados **não vão para o Git**, porque o repositório é público e os termos do Infomed pedem autorização para os reproduzir. Ficam em `infomed/` e no Firestore. O âmbito da resposta do CIMI fica registado em M4.0.
- Fonte a citar: «Infomed – base de dados de medicamentos do Infarmed, consultada em extranet.infarmed.pt/INFOMED-fo/index.xhtml (acedida em dia/mês/ano)».

### Atualizar o catálogo (ROADMAP M4.7)

Uma vez por mês, ou quando o Infarmed avisar de mudanças, quem tem a chave da conta de serviço faz:

1. Guarda a pasta `infomed/` antiga com a data no nome (por exemplo, `infomed_2026-12-31/`). É a versão anterior, para comparar ou voltar atrás.
2. Corre `python infomed.py buscar` e `python infomed.py preparar`. Cada ficha fica com a data da consulta em `atualizadoEm`.
3. Corre `python enviar.py ID-DO-PROJETO --ficheiro infomed/medicamentos_infomed.json` **sem** `--confirmar`. Mostra quantas fichas são novas, quantas vão ser substituídas e quais estão no Firestore mas já não estão no ficheiro.
4. Se os números fizerem sentido, corre outra vez com `--confirmar`.

- O envio **não apaga** fichas: uma caixa que deixou de se vender continua no Firestore, para quem já a tem na lista. A lista do passo 3 diz quais são.
- Cada campo vem de uma só origem, escrita em `fonte` e `fonteUrl`: o Infomed para as caixas portuguesas e a EMA para as europeias. A app mostra a fonte e a data na ficha.
- Ninguém muda fichas à mão no Firestore. Uma correção faz-se na origem (aqui ou em `correspondencias_pt.csv`) e volta a enviar-se, para não se perder na próxima atualização.

## Verificações

- Uma apresentação só entra se os números da dosagem e da embalagem forem iguais na versão portuguesa e na inglesa da EMA.
- Se a tabela do PDF estiver desalinhada, o medicamento inteiro fica de fora.
- Os textos são os do resumo da EMA em português, sem alterações nossas.
- `atualizadoEm` é a data mais antiga dos documentos usados. **Há textos e tabelas com mais de dez anos**: a app tem de mostrar a data.
- `verificado` fica sempre `false`: só um profissional da ULSBE o pode mudar.

`comoTomar` descreve as doses habituais do medicamento, **não a dose do utente**. A app tem de o dizer (M4.3).

## Juntar uma caixa portuguesa

Uma linha por caixa em `correspondencias_pt.csv` (separado por `;`), **com a caixa na mão**:

| Coluna | O que escrever |
|---|---|
| `codigo` | Número de registo da caixa, 7 algarismos |
| `gtin` | GTIN da caixa, se tiver |
| `numero_ue` | Número `EU/…` da caixa, se tiver e estiver em `medicamentos.json`. O resto vem da EMA |
| `nome`, `substancias`, `forma`, `dosagem`, `fonte` | Obrigatórios se não houver `numero_ue`. Se houver várias substâncias, escrevem-se entre aspas com `;` no meio: `"X;Y"` |
| `apresentacao`, `laboratorio` | Opcionais |
| `verificado_por`, `verificado_em` | Quem confirmou (as iniciais chegam) e a data `AAAA-MM-DD`. Não vão para a app |

O Excel pode apagar os zeros à esquerda: formatar as colunas dos números como texto. Um GTIN com um algarismo trocado para a importação.
