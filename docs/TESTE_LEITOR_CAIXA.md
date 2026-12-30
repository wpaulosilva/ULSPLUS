# Testar o leitor do código da caixa (ROADMAP M4.4)

Demora cerca de 10 minutos. É preciso um telemóvel Android com Google Play, com sessão iniciada na app e internet.
Na primeira vez, o telemóvel pode ainda estar a descarregar o leitor: espere um minuto e tente outra vez.

## 1. Códigos de demonstração

Abra [`codigos-demonstracao.png`](codigos-demonstracao.png) no computador (ou imprima). No telemóvel: **Medicação → Adicionar medicamento → Ler o código da caixa**.
O código tem de ficar todo dentro da moldura. São inventados, por isso a app diz que não estão na lista de medicamentos.

| Código | Deve aparecer |
|---|---|
| 1. Completo | Lote DEMO1, validade 12/2029 |
| 2. Sem número nacional | Lote DEMO2, validade 06/2029 |
| 3. Validade passada | Lote DEMO3, validade 01/2024 e o aviso de que já passou |
| 4. Não é medicamento | «Este código não parece ser o de um medicamento…» |

## 2. Caixas reais

Use 3 ou 4 caixas de laboratórios diferentes. O código é o quadrado pequeno (DataMatrix), não o código de barras.

- [ ] A câmara abre e lê o código em poucos segundos.
- [ ] O lote e a validade são iguais aos impressos na caixa.
- [ ] «Ler outra vez» com outra caixa apaga o nome da primeira.
- [ ] Fechar o leitor no X ou com «Voltar» não mostra erro.
- [ ] Com pouca luz, ou com a caixa curva ou amachucada: anotar o que acontece.

Anotar para cada caixa: medicamento e dosagem, telemóvel, se leu, e se a caixa tem número nacional (`NN` impresso).
Para o catálogo (M4.2), copie o `GTIN`/`PC` e o `NN` impressos para `dados/medicamentos/correspondencias_pt.csv`.

**Não pôr no git** fotografias das caixas nem o número de série (`SN`): identificam a embalagem de uma pessoa.

Ler o código não prova que a embalagem é autêntica. Essa verificação é feita na farmácia.
