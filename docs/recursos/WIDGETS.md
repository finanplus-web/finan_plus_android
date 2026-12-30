# Widgets da tela inicial

Segure um espaço vazio da tela inicial, toque em **Widgets** e procure o Finan+.

| Widget | Tamanho inicial | Mostra | Ao tocar |
|---|---|---|---|
| Saldo | 2 x 2 | Saldo atual e previsto | Início |
| Saldo em linha | 4 x 1 | O mesmo, em uma faixa | Início |
| Saldo e mês | 4 x 2 | Também Recebidos e Gastos | Início |
| Painel | 4 x 4 | Também as próximas contas e o **+** | Início; o **+** abre uma despesa |
| Próximas contas | 4 x 3 | Falta pagar no mês e a lista | Lançamentos |
| Próxima conta | 2 x 2 | A conta que vence primeiro | Lançamentos |
| Fatura | 2 x 2 | A fatura que vence primeiro e o uso do limite | O cartão |
| Meta | 2 x 2 | A primeira meta da lista ainda não completada | A meta |
| Limites | 4 x 2 | Quanto ainda está livre e os limites mais apertados | Limites |
| Lançar | 4 x 1 | Despesa, Receita, Transferir e Boleto | A tela de cada um |

Para mudar o tamanho, segure o widget e arraste as bordas. O conteúdo muda junto: o Saldo aumentado vira o Painel. Com a letra do celular aumentada, o widget mostra menos coisas para não cortar nenhum valor.

## Cores

Os widgets usam o tema de *Ajustes › Aparência*, com o fundo na cor do assunto ([SALDO-GIGANTE.md](../design/SALDO-GIGANTE.md)). No tema automático, seguem o claro ou escuro do celular: na hora, a partir do Android 12; antes dele, na próxima atualização. O efeito vidro não vale para os widgets.

## Valores ocultos

O widget fica fora do bloqueio do app. Por isso, ativar o PIN ou a digital desliga **Mostrar valores no widget**, em *Ajustes › Notificações e widget*. Ao tirar o bloqueio, a opção volta a ficar como estava antes. O olho do Início também oculta os valores.

Oculto, o widget não mostra valores, porcentagens nem o nome de contas, cartões, metas e categorias. Tocar nele abre o app, pede o desbloqueio e pergunta se quer mostrar.

## Quando atualiza

A cada mudança salva no app, à meia-noite, no aviso diário das 9h e a cada 6 horas. O Android pode atrasar um pouco as três últimas para poupar bateria.

## Como funciona (para quem mantém o código)

- `core/WidgetView.kt` monta os textos, sem conta nova. `WidgetViewTest` confere que os números são os do Início e que nada escapa com os valores ocultos.
- `widget/WidgetBody.kt` desenha, `widget/Look.kt` traz as cores do tema e `widget/BalanceWidget.kt` tem os receivers e `Widgets.refresh`.
- Os dados são lidos dentro de `provideContent`. O Glance mantém a sessão aberta por cerca de um minuto, e nesse tempo `update` só redesenha: o que for lido antes dele fica velho.
- **Não renomeie os receivers.** A tela inicial guarda o nome deles.
- O toque leva um `WidgetLink`, tratado pela `MainActivity` e aberto pelo `Root` depois do desbloqueio, como em [ATALHOS.md](ATALHOS.md).
- Widget novo: receiver no manifesto, XML em `res/xml`, prévia em `res/drawable-nodpi` e uma linha em `Widgets.all`.
- `WidgetsTest` (`-PfinanScreenshots=true`) fotografa todos nos temas, ocultos, sem dados, em vários tamanhos e com letra em 200%.
