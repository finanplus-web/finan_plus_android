# Visual "Saldo gigante" (em teste)

Evolução do [Hoje em um relance](HOJE-EM-UM-RELANCE.md), na ramificação `teste/saldo-gigante`. Os assuntos e as cores continuam os mesmos, e onde os dois documentos discordam sobre desenho, vale este. Nenhum cálculo que já existia mudou.

## A ideia

1. Cada tela tem um número principal, grande e solto, sem bloco em volta.
2. O fundo do topo tem a cor do assunto e vai sumindo até a cor do tema.
3. Os valores de apoio ficam em blocos claros que deixam a cor do fundo aparecer.
4. As listas continuam em um painel só, com um fio entre as linhas.
5. Os botões têm cor cheia, sem degradê.

## Fundo de cada tela

| Fundo | Onde |
|---|---|
| Do tema | Início, Ajustes, menu do +, Assistente e bloqueio |
| Azul | Lançamentos, Meu dinheiro, contas, limites, transferência e recorrência |
| Verde | Resumo, receita e compartilhadas |
| Rosa | Despesa, dívidas e apoio ao projeto |
| Lilás | Cartão, fatura e estorno |
| Âmbar | Metas |
| Cinza | Leitura de boleto |

As páginas de "E se…?", de Ajustes e de boas-vindas têm cada uma a sua cor.

A cor nunca é a única pista: o rótulo em cima do número diz o que ele é.

## O que mudou nas telas

- **Início:** saldo atual gigante com a linha do previsto. A conta que vence primeiro vem logo abaixo. Fatura, limite e metas passam para o lado, com um anel de progresso.
- **Meu dinheiro:** saldo das contas gigante, com o valor de cada conta em um bloco claro.
- **Limites:** total novo, "Livres neste mês" (ou "Passou neste mês"). É a soma dos limites menos o que já foi usado nessas categorias (`MoneyView.limitsTotal`).
- **Lançamentos:** o saldo do mês é o número principal. No calendário, os totais ficam acima dos dias.
- **Resumo:** o resultado fica no centro do topo.
- **Formulários:** o valor fica solto no topo, e o fundo segue o tipo do lançamento.
- **"E se…?":** a resposta aparece antes das perguntas.
- **Ajustes:** blocos com título e uma cor discreta.

## No código

- `ui/theme/Theme.kt`: `Ground` é o assunto do fundo e `Palette.back()` dá as cores dele. `Palette.onGround()` troca os textos pelas versões mais fortes, para ler sobre cor.
- `ui/components/Fundo.kt`: `ScreenBackdrop` (tela inteira), `SheetSurface(ground)` (folhas) e `OnGround`.
- `ui/components/Gigante.kt`: `Giant` (número principal), `GiantWord`, `InsetStat` (valor em bloco claro), `Ring`, `Percent` e `Carousel`.
- Dentro de um bloco branco, a paleta volta a ser a do tema (`LocalPlain`).

`PaletteContrastTest` confere o contraste de 4,5:1 em todos os temas e fundos, com e sem vidro. `RelanceTest` fotografa as telas.
