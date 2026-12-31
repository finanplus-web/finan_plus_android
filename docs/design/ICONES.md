# Ícones: Phosphor Icons

Todos os ícones do Finan+ Android passaram de **Material Symbols** para **Phosphor Icons** (https://phosphoricons.com), licença MIT. A troca foi feita primeiro no repositório de desenvolvimento, para testes. Só o desenho mudou: telas, textos, tamanhos e cálculos são os mesmos.

## Como os pesos são usados

| Peso | Onde | Como pedir no código |
|---|---|---|
| **Regular** | Padrão: listas, botões, setas, filtros, barra inferior (abas inativas) | `AppIcon(Ico.X, cor)` |
| **Fill** | Aba ativa da barra inferior, ícones dentro dos círculos (`IconTile` e `CategoryTile`) e títulos dos blocos | `AppIcon(Ico.X, cor, filled = true)` |

O peso Duotone foi usado até a 1.23.0 e saiu na 1.24.0, junto com os quadradinhos de ícone.

## Onde ficam

- Desenhos: `app/src/main/res/drawable/ph_<nome>.xml` (Regular), e `ph_<nome>_fill.xml`, convertidos do pacote `@phosphor-icons/core` 2.1.1 (viewport 256×256, cor branca para receber a cor do tema).
- Mapa conceito → ícone: enum `Ico` em `ui/components/AppIcon.kt`. Uma tela nunca aponta para um arquivo de ícone direto: sempre usa `Ico`, então trocar um desenho é mudar uma linha.
- Licença e créditos: `third_party/phosphor/`, `THIRD_PARTY_NOTICES.md` e *Ajustes › Sobre › Componentes de terceiros* (`assets/licenca/TERCEIROS.txt`).
- Os ícones do Finan+ web servido pelo *Acesso pela rede* (`assets/lan/pwa`) continuam Material Symbols até o PWA ser atualizado.

Receita e Despesa usam as setas simples (`Ico.UP` e `Ico.DOWN`).

## Mapa completo

| `Ico` | Antes (Material Symbols) | Agora (Phosphor) | Fill |
|---|---|---|---|
| `HOME` | `home` | `house` | sim |
| `MOVES` | `swap_horiz` | `arrows-left-right` | sim |
| `REPORTS` | `pie_chart` | `chart-pie-slice` | sim |
| `SETTINGS` | `settings` | `gear-six` | sim |
| `ADD` | `add` | `plus` |  |
| `REMOVE` | `remove` | `minus` |  |
| `GOAL` | `flag` | `flag` |  |
| `PEAK` | `mountains` | `mountains` | Cume |
| `CHECK` | `check` | `check` |  |
| `CARD` | `credit_card` | `credit-card` |  |
| `INFO` | `info` | `info` |  |
| `DONATE` | (novo) | `hand-heart` |  |
| `EDIT` | `edit` | `pencil-simple` |  |
| `GAMES` | `sports_esports` | `game-controller` |  |
| `TREND` | `trending_up` | `trend-up` |  |
| `EXPAND` | `expand_more` | `caret-down` |  |
| `PALETTE` | `palette` | `palette` |  |
| `BELL` | `notifications` | `bell` |  |
| `CALC` | `calculate` | `calculator` |  |
| `WIFI` | `wifi` | `wifi-high` |  |
| `DATABASE` | `database` | `database` |  |
| `SCIENCE` | `science` | `flask` |  |
| `DEBT` | `request_quote` | `invoice` |  |
| `TAG` | `sell` | `tag` |  |
| `SPEED` | `speed` | `gauge` |  |
| `DRAG` | `drag_indicator` | `dots-six-vertical` |  |
| `ARCHIVE` | `archive` | `archive` |  |
| `LOCK` | `lock` | `lock-simple` |  |
| `ASSIST` | `auto_awesome` | `sparkle` | sim |
| `FINGERPRINT` | `fingerprint` | `fingerprint-simple` |  |
| `UP` | `arrow_upward` | `arrow-up` |  |
| `DOWN` | `arrow_downward` | `arrow-down` |  |
| `BACKSPACE` | `backspace` | `backspace` |  |
| `DROPDOWN` | `arrow_drop_down` | `caret-down` |  |
| `WARNING` | `warning` | `warning` |  |
| `SHIELD` | `shield` | `shield` |  |
| `CALENDAR` | `calendar_month` | `calendar-dots` |  |
| `LIST` | `view_list` | `list-bullets` |  |
| `PREV` | `chevron_left` | `caret-left` |  |
| `NEXT` | `chevron_right` | `caret-right` |  |
| `SEARCH` | `search` | `magnifying-glass` |  |
| `CLOSE` | `close` | `x` |  |
| `RECEIPT` | `receipt_long` | `receipt` |  |
| `TUNE` | `tune` | `sliders-horizontal` |  |
| `WALLET` | `account_balance_wallet` | `wallet` | sim |
| `FORECAST` | `bar_chart` | `chart-bar` |  |
| `INCOME` | `arrow_upward` | `arrow-circle-up` |  |
| `EXPENSE` | `arrow_downward` | `arrow-circle-down` |  |
| `LIMIT` | `track_changes` | `target` |  |
| `GROUP` | `group` | `users-three` |  |
| `SHARE` | `share` | `share-network` |  |
| `ATTACH` | `attach_file` | `paperclip` |  |
| `FOOD` | `shopping_cart` | `shopping-cart` |  |
| `RESTAURANT` | `restaurant` | `fork-knife` |  |
| `TRANSPORT` | `directions_car` | `car` |  |
| `FUEL` | `local_gas_station` | `gas-pump` |  |
| `HEALTH` | `favorite` | `heart` |  |
| `FITNESS` | `fitness_center` | `barbell` |  |
| `LEISURE` | `theaters` | `film-slate` |  |
| `SUBSCRIPTIONS` | `subscriptions` | `monitor-play` |  |
| `EDUCATION` | `school` | `graduation-cap` |  |
| `OTHER` | `more_horiz` | `dots-three` |  |
| `SALARY` | `payments` | `money` |  |
| `EXTRA` | `attach_money` | `coins` |  |
| `INVEST` | `savings` | `piggy-bank` |  |
| `PETS` | `pets` | `paw-print` |  |
| `CLOTHES` | `checkroom` | `t-shirt` |  |
| `SHOPPING` | `shopping_bag` | `shopping-bag` |  |
| `BEAUTY` | `spa` | `flower-lotus` |  |
| `TAXES` | `receipt_long` | `receipt` |  |
| `GIFTS` | `redeem` | `gift` |  |
| `BANK` | `account_balance` | `bank` |  |
| `WORK` | `work` | `briefcase` |  |
| `REPEAT` | `repeat` | `repeat` |  |
| `TRANSFER` | `swap_horiz` | `swap` |  |
