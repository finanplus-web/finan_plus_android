# Visual "Hoje em um relance" (1.24.0)

O visual do app desde a versão 1.24.0. As funções e as contas são as mesmas; mudou a forma de mostrar. Este documento vale mais do que as partes de desenho de [REDESENHO.md](REDESENHO.md) e dos documentos de cada recurso, que contam como era antes.

> **Em teste:** o número gigante e os fundos coloridos estão descritos em [Saldo gigante](SALDO-GIGANTE.md), que vale mais do que este documento nas partes de desenho.

## A ideia

1. O que pede atenção vem primeiro e já se resolve ali.
2. Cada assunto tem o seu bloco, com o número que importa grande.
3. Listas ficam em um painel só, com um fio entre as linhas.
4. Cada assunto tem uma cor, e a cor nunca é a única pista: sempre há texto ou ícone.

| Cor | Assunto |
|---|---|
| Azul | contas, ações e a aba ativa |
| Verde | o que entrou |
| Vermelho | o que saiu, atraso e exclusão |
| Lilás | cartão |
| Âmbar | metas |

## Onde cada coisa está

| Tela | O que tem |
|---|---|
| **Início** | A conta mais urgente com "Já paguei" ou "Pagar fatura", o saldo atual com o previsto, fatura, limites, metas, Assistente e próximos vencimentos |
| **Lançamentos** | Lista ou Calendário, resumo do mês (com o que falta receber e pagar), filtros e um painel com os dias |
| **Dinheiro** | Saldo das contas, cartões com "Pagar fatura", metas, limites, dívidas, compartilhadas, "E se…?" e categorias |
| **Resumo** | Se sobrou ou faltou, o que entrou e o que foi gasto, para onde foi, metas, cartão e os últimos meses |
| **+** | Despesa, Receita, Transferir, Ler boleto, Pagar fatura, Estorno no cartão, Nova recorrência e Despesa compartilhada |

O **+** fica ao lado da barra. Tocar abre o menu; segurar abre uma despesa nova.

## O que mudou de lugar

- Os atalhos do Início e "Falta receber" e "Falta pagar" saíram de lá: os atalhos estão no **+**, e os totais em Lançamentos.
- No formulário, parcelas, fatura, estorno, repetição, situação e anotações ficam em **Mais opções**.
- Só o que está pendente mostra o círculo para marcar como pago. Para voltar a pendente, abra o lançamento e use Mais opções.
- A conta do previsto e a comparação com o mês anterior estão no "i" ao lado de "Previsto em".
- O Resumo não tem mais o "Fluxo do dinheiro" nem o saldo previsto, que continua no Início.

## No código

- `ui/theme/Theme.kt`: cores. `wash…` são os fundos suaves de cada assunto; `ink` é o botão escuro dos blocos; `solid` e `sheet` são os fundos das folhas. Os temas pastel usam as próprias cores.
- `ui/components/Components.kt`: `Glass` (bloco), `Panel` e `PanelRow` (lista), `PanelSlice` (lista longa), `Tile` e `TilePair` (dois por linha), `BlockButton`, `TopActions`, `SheetSurface`.
- `ui/components/AppIcon.kt`: `categoryTone` dá a cor de cada categoria, sempre a mesma.
- Com a letra do sistema acima de 130%, o que fica lado a lado passa para baixo (`bigText()`).

`RelanceTest` fotografa todas as telas nos temas claro, OLED, pastel e vidro, com valores ocultos, sem dados e com a letra em 200%.
