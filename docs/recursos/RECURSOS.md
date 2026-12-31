# Recursos opcionais

O usuário escolhe o que aparece no Finan+ em **Ajustes › Personalização › Recursos do app**. Mockup no canvas "Finan+ · recursos opcionais".

## Regra principal

**Ocultar só tira da tela. Nada é apagado e nenhum cálculo muda.** Uma fatura em aberto continua no "Falta pagar", no saldo previsto e em Próximos vencimentos mesmo com Cartões oculto; o dinheiro reservado em metas continua fora do saldo; recorrências continuam sendo lançadas. A busca de Lançamentos continua achando tudo.

## Recursos

| Recurso | O que some |
|---|---|
| Metas | card Metas e alerta de meta atrasada em Meu dinheiro; o quadro "Guardado em metas" some se estiver zerado |
| Limites por categoria | card Limites em Meu dinheiro; dica "ritmo do limite" do Assistente |
| Recorrências | "Nova recorrência" no menu do +; grupo Recorrências em Ajustes |
| Dívidas | card Dívidas em Meu dinheiro |
| Cume | card Cume em Meu dinheiro. É o único que começa desligado ([CUME.md](CUME.md)) |
| Cartões de crédito | seção Cartões em Contas e cartões; cartão em "Pagar com" (menos ao editar uma compra que já é no cartão); "Estorno no cartão" no menu do +; o quadro "Fatura aberta" some se estiver zerado |
| Despesas compartilhadas | card em Meu dinheiro; item do menu do + |
| Assistente | card do Início e grupo Assistente em Ajustes |
| Calendário | seletor lista/calendário em Lançamentos; "Ver no calendário" no Resumo |
| Simulador "E se...?" | card em Meu dinheiro |
| Acesso pela rede | grupo em Ajustes (continua visível enquanto estiver ligado, para poder desligar) |

Não podem ser ocultados: contas, despesas, receitas, transferências, Lançamentos, Resumo, categorias e "Ler boleto ou fatura" (vale também para boletos).

## Como ocultar e mostrar

- **Ajustes › Recursos do app:** um interruptor por recurso, em três grupos (Planejamento, Cartões e contas, Extras). Ocultar um recurso que tem dados pede confirmação, com um aviso do que continua valendo (ex.: "Você tem 2 faturas em aberto. Elas continuam no Falta pagar…").
- **No card do Início:** o botão de opções do card do Assistente tem "Ocultar Assistente do app"; o aviso embaixo tem **Desfazer** e diz onde reativar.
- **Fim de Meu dinheiro:** "Escolher o que aparece no app" abre direto a página de Ajustes.

## Dados

- Campo `hiddenFeatures` do `AppState`: lista de ids (`metas`, `limites`, `recorrencias`, `dividas`, `cartoes`, `compartilhadas`, `assistente`, `calendario`, `simulador`, `rede`). Os ids são estáveis: vão no backup e são lidos pelo Finan+ web.
- **Backup:** grava `hiddenFeatures` só quando há algo oculto; ao restaurar, ignora ids que esta versão não conhece. Backup sem o campo = tudo visível.
- **Acesso pela rede:** o Finan+ web anterior à 1.8 não conhece o campo. Gravação sem o campo mantém a escolha do celular (`RemoteSave.keepHiddenFeatures`).

## Código

- `core/Features.kt`: `Feature` (id, nome, descrição, grupo), `Features.visible`, `set`, `sanitize` e `hideWarning`.
- `ui/screens/FeaturesUi.kt`: página de Ajustes (`FeaturesSettings`), atalho de Meu dinheiro (`FeaturesHint`) e menu do card (`FeatureCardMenu`).
- Pontos de entrada: `AccountsScreen.kt`, `Assistant.kt`, `Sheets.kt` (menu do +), `TxScreen.kt` ("Pagar com"), `MovesScreen.kt` e `ReportsScreen.kt` (calendário), `SettingsScreen.kt`.
- Testes: `FeaturesTest`.
