# Testar o leitor do código da caixa (ROADMAP M4.4)

Demora cerca de 10 minutos. Use um telemóvel Android com sessão iniciada na app e internet para consultar o Infomed. Autorize o acesso à câmara quando a app o pedir.

## 1. Caixas reais

No telemóvel, abra **Medicação → Adicionar medicamento → Ler o código da caixa**. Centre o código completo na moldura. O leitor usa CameraX e ML Kit no telemóvel. Escolha pelo menos uma caixa que ainda não esteja no catálogo.

Use 3 ou 4 caixas de laboratórios diferentes. Leia o quadrado pequeno (DataMatrix) e, numa leitura separada, o código de barras quando existir.

- [ ] A câmara abre e lê o código em poucos segundos.
- [ ] No DataMatrix, o lote e a validade são iguais aos impressos na caixa, quando disponíveis.
- [ ] Na leitura do código de barras, o GTIN corresponde ao impresso na caixa, com zeros à esquerda até perfazer 14 algarismos.
- [ ] «Ler outra vez» com outra caixa apaga o nome da primeira.
- [ ] Fechar o leitor com «Cancelar» ou «Voltar» mantém o formulário e liberta a câmara.
- [ ] Repetir com **Fotografar o código**. Centrar o código na fotografia e confirmar que o resultado é igual ao da leitura em direto.
- [ ] Com pouca luz, ou com a caixa curva ou amachucada: anotar o que acontece.

## 2. Consulta do Infomed (M4.5, M4.6 e M4.8)

Executar estes passos quando a consulta remota e a leitura de texto estiverem disponíveis.

- [ ] Comparar o resultado com a embalagem e o Infomed. Confirmar o número de registo, o nome, a dosagem, a forma e a apresentação.
- [ ] Se houver apenas GTIN, verificar a correspondência com o número nacional ou ler o texto da caixa. Confirmar a apresentação antes de guardar.
- [ ] Repetir com o número de registo introduzido manualmente.
- [ ] Desligar a rede e repetir com uma ficha já consultada e outra ausente da cache. Verificar a origem dos dados ou o estado «Ainda não verificado». Voltar a ligar a rede e confirmar a nova pesquisa.

Anotar para cada caixa: medicamento e dosagem, telemóvel, se leu, e se a caixa tem número nacional (`NN` impresso).
Para o catálogo (M4.2), copie o `GTIN`/`PC` e o `NN` impressos para `dados/medicamentos/correspondencias_pt.csv`.

**Não pôr no git** fotografias das caixas nem o número de série (`SN`): identificam a embalagem de uma pessoa.

Ler o código não prova que a embalagem é autêntica. Essa verificação é feita na farmácia.

## 3. Fotografia da caixa (M4.6)

Em **Medicação → Adicionar medicamento → Fotografar a caixa**, use uma caixa real com o nome e a dosagem visíveis. Evite reflexos e confirme que o texto está focado.

- [ ] Fotografe a frente sem o NN. Reveja o nome, a dosagem e a forma, corrija os campos necessários e toque em **Pesquisar**. Selecione a ficha que corresponde à embalagem e confirme a fonte.
- [ ] Se houver várias apresentações, compare a dosagem e a forma antes de escolher. Use **Corrigir pesquisa** se nenhuma corresponder. Para identificar a embalagem pelo número nacional, indique o NN impresso.
- [ ] Fotografe a zona com o NN identificado e verifique se a pesquisa pelo número devolve a mesma ficha que a introdução manual.
- [ ] Cancele a câmara e depois a revisão do texto. Confirme que o formulário conserva a informação que já tinha.
