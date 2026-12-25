# Estorno no cartão

Registra um valor devolvido na fatura do cartão de crédito, por exemplo um produto que veio com defeito numa compra online ou uma cobrança cancelada. Antes, a única saída era editar a compra e subtrair o valor, o que perdia o histórico ([issue #39](https://github.com/finanplus-web/finan_plus_android/issues/39)).

## Onde fica

- **Meu dinheiro › Contas e cartões ›** um cartão **› Lançar estorno neste cartão**: abre a tela de lançamento já no cartão e marcada como estorno.
- **Nova despesa ›** Mais opções **›** Pagar com: um cartão **› Estorno no cartão** (interruptor).
- Na lista, tocar no estorno abre a mesma tela para editar ou excluir. Desligar o interruptor transforma o estorno de volta em compra.

## Como funciona

O estorno é uma **compra no cartão com valor negativo**, como aparece na fatura do banco ("− R$ 50,00 ESTORNO"):

| | Compra | Estorno |
|---|---|---|
| Tipo | `expense` | `expense` |
| `cardId` | o cartão | o cartão |
| Valor | positivo | **negativo** |
| Categoria | a da compra | a da compra que foi devolvida |

`Tx.isRefund` = despesa no cartão com valor negativo.

### O que muda

- **Fatura:** o estorno entra na fatura do mês em que aconteceu (mesma regra de fechamento das compras) e abate o total. Se o estorno for maior que as compras dessa fatura, o crédito que sobra passa para a fatura seguinte, como no banco. Uma fatura nunca fica negativa.
- **Limite do cartão:** o valor volta para o limite disponível.
- **Despesas e categorias:** o estorno abate o gasto da categoria escolhida (Resumo, despesas por categoria, limites, relatórios em PDF e assistente). Um estorno sem compra da mesma categoria no período não aparece como gasto negativo.
- **Saldo das contas:** não muda. O dinheiro volta para a fatura, não para a conta. Para estorno que caiu na conta, lance uma receita comum.

### Cores

Segue a regra do app (verde = entrou): na lista, o estorno aparece como **"Estorno no cartão"** com **"+ R$"** em verde. Na lista de compras da fatura, aparece com **"− R$"** em verde, como na fatura do banco.

## Regras

- Só no **cartão de crédito**. Trocar "Pagar com" para uma conta, ou o tipo para Receita, desliga o estorno.
- **Sem parcelas e sem repetição.** Lance cada estorno no dia em que ele apareceu na fatura.
- Sempre realizado (como toda compra no cartão).
- Um cartão com estorno não pode ser excluído (mesma regra das compras).

## Backup, CSV e acesso pela rede

- **Backup JSON:** o estorno vai como despesa com `value` negativo e `cardId`. Ao restaurar, valor negativo só é aceito numa despesa de um cartão que existe e sem parcela; qualquer outro valor negativo é descartado (conta como item recusado). Versões anteriores à 1.14.0 descartam o estorno ao restaurar: a fatura volta a mostrar o valor sem o estorno, mas nenhum saldo fica errado.
- **CSV:** tipo `estorno no cartão`, com o valor negativo.
- **Acesso pela rede (Finan+ web embutido):** o Finan+ web ainda não aceita valor negativo. O celular não manda os estornos para o navegador (lá a fatura aparece sem eles) e, ao gravar, mantém os estornos como estão (`RemoteSave.forWeb` e `RemoteSave.keepCardRefunds`). Criar, alterar e excluir estorno continua sendo feito no celular. Excluir pelo navegador um cartão que tem estorno é recusado.

## Código

- `core/Model.kt`: `Tx.isRefund`.
- `core/Ops.kt`: `TxDraft.refund` e validação em `saveTx` (grava o valor negativo).
- `core/Finance.kt`: `cardStatus` (crédito que passa para a fatura seguinte), `categoryTotals` e CSV.
- `core/SummaryView.kt`, `core/report/Report.kt`, `core/assist/Insights.kt`, `core/TxForm.kt`: sem gasto negativo nas categorias; estorno fora de duplicados, mensalidades, gastos pequenos e sugestões de descrição.
- `core/Backup.kt`, `core/RemoteSave.kt`, `lan/LanApi.kt`: formato do backup e gravação pela rede.
- `ui/screens/TxScreen.kt`: interruptor "Estorno no cartão". `ui/Root.kt` (`TxRow`): como aparece na lista. `ui/screens/MoneySheets.kt`: botão no cartão e lista da fatura. `export/PdfReport.kt`: relatório.
- Testes: `app/src/test/java/com/finanplus/core/RefundTest.kt`.
