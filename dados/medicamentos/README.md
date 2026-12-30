# Dados de medicamentos (ROADMAP M4.2)

Script que cria o catálogo da app a partir de dados públicos. Os campos estão em [`docs/MODELO_MEDICAMENTO.md`](../../docs/MODELO_MEDICAMENTO.md).

## Fontes e condições

Consultadas em 30/12/2026.

| Fonte | Podemos copiar? | Como usamos |
|---|---|---|
| **EMA** (Agência Europeia de Medicamentos) | Sim, também para fins comerciais, **se a EMA for sempre indicada como fonte** ([condições](https://www.ema.europa.eu/en/about-us/about-website/legal-notice)). Não inclui fotografias nem textos de terceiros | Importação automática |
| **Infomed** (Infarmed) | **Não**, sem autorização escrita pedida a cimi@infarmed.pt ([condições](https://extranet.infarmed.pt/INFOMED-fo/guia-condicoes-utilizacao.xhtml)). O site também recusa acesso automático (`robots.txt`) | Não usamos |
| **Caixas portuguesas** | Dados lidos na própria caixa | À mão, em `correspondencias_pt.csv` |

A EMA só tem medicamentos com autorização europeia. **Os que têm só autorização nacional, como a maioria dos genéricos, não aparecem lá.** Entram pelas caixas portuguesas ou com a autorização do Infarmed.

## Ficheiros

| Ficheiro | O que é |
|---|---|
| `lista_ema.txt` | Medicamentos a importar. **Lista de demonstração, a equipa e a ULSBE decidem** |
| `correspondencias_pt.csv` | Caixas portuguesas confirmadas à mão (ainda vazio) |
| `importar.py` | Cria `medicamentos.json` e `relatorio.md` |
| `medicamentos.json` | O catálogo. Não se edita à mão |
| `relatorio.md` | O que entrou, o que ficou de fora e porquê |
| `enviar.py` | Envia o catálogo para o Firestore |
| `test_importar.py` | Testes, com dados inventados e sem internet |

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
