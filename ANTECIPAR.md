# Antecipar parcelas do cartão

Pedido na issue #76. Quem antecipa parcelas no app do banco (Nubank, Itaú e outros) precisa registrar isso no Finan+ sem apagar e relançar a compra.

## Como funciona no banco

- As parcelas antecipadas são sempre as **últimas**, então o parcelamento acaba antes.
- As parcelas antecipadas e o desconto entram na **fatura aberta**.
- O desconto depende da taxa do banco e de quanto falta para cada parcela vencer. O app do banco mostra o valor, e o Finan+ só pede esse número, sem tentar calcular.

## No Finan+

Abra uma parcela da compra no cartão (Lançamentos › toque na parcela). Se a compra tiver parcelas em faturas futuras, aparece **Antecipar parcelas**:

- **Parcelas a antecipar:** de 1 até todas as que ainda estão em faturas futuras. As escolhidas são as últimas.
- **Desconto recebido (R$):** opcional. É o valor que o app do banco mostrou.
- O resumo mostra quanto entra na fatura aberta: as parcelas menos o desconto.

Ao confirmar:

- As parcelas escolhidas passam para a data de hoje e entram na fatura aberta. Elas mantêm a descrição ("Notebook (10/10)"), a categoria e o grupo da compra.
- O desconto vira um **estorno** ([ESTORNOS.md](ESTORNOS.md)) no mesmo cartão e na mesma categoria, com a descrição "Desconto da antecipação · Notebook". Ele abate a fatura, o limite usado e o gasto da categoria.
- O simulador "E se…?" e a lista de dívidas passam a contar só as parcelas que sobraram.

Para desfazer, exclua o estorno do desconto e edite a data das parcelas antecipadas.

Código: `Ops.futureParcels` e `Ops.anticipateParcels` (`core/Ops.kt`), tela `AnticipateParcelsEditor` (`ui/screens/Sheets.kt`), testes em `AnticipateTest.kt`.
