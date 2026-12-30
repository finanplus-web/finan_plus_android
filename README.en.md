# Finan+ for Android

**Português:** [README.md](README.md)

Finan+ is a personal finance app focused on simplicity, privacy, a light footprint and working offline.

This is the native Android version, written in **Kotlin + Jetpack Compose**: data encrypted on the device, home screen widgets, due-date notifications, PIN and fingerprint unlock, an assistant that works without internet, PDF reports, backups compatible with the other versions and **local network access** (use Finan+ in a computer's browser while the data stays on the phone).

**Download:** from [F-Droid](https://f-droid.org/packages/com.finanplus/) or the [signed APK on GitHub](../../releases/latest) · **Other versions:** [Finan+ web](https://finanplus-web.github.io/finan_plus/) ([source](https://github.com/finanplus-web/finan_plus)) · [Finan+ for Linux](https://github.com/finanplus-web/finan_plus_linux/releases/latest) ([source](https://github.com/finanplus-web/finan_plus_linux))

The app itself is in Brazilian Portuguese and uses the Brazilian real (R$). The detailed feature documents are in Portuguese.

## What's new in 1.25.0

- **Ten home screen widgets:** balance, panel, next bills, card bill, goal, limits, shortcuts to add a transaction and more. They use the app theme and show more when you make them bigger. See [WIDGETS.md](docs/recursos/WIDGETS.md).
- **Hidden amounts in the widget:** after you remove the PIN or fingerprint, the widget shows amounts again if it did before. If they are hidden, tapping the widget asks whether to show them.
- **PDF report and shared expenses:** the report, the receipt and the image you send have the new look. See [EXPORTACOES.md](docs/design/EXPORTACOES.md).
- **Network access:** the page opened in another device's browser is now Finan+ web 1.10.0. Saving from the browser no longer adds an account you left out back to the current balance.

## What's new in 1.24.0

- **New look on every screen:** one block per subject, large numbers and a color for each thing. All 11 themes and the glass effect are still there. See [HOJE-EM-UM-RELANCE.md](docs/design/HOJE-EM-UM-RELANCE.md).
- **Home:** the next bill due comes first, with **Já paguei** (paid) or **Pagar fatura** (pay the card bill) right there.
- **Goals month by month:** *Metas* starts with what is left to save this month. Tap **Guardar** (save) and the amount leaves the account and goes to the goal; tap again to undo. Money kept elsewhere can be tracked without changing the balance. See [METAS.md](docs/recursos/METAS.md).
- **Saved simulations:** a what-if can start from the free part of your balance, be saved for later and become a goal.
- **What moved:** Home shortcuts are now in the **+**; amounts still to receive and to pay are in *Lançamentos*; installments, refunds and notes are in *Mais opções* (more options).

## What's new in 1.23.0

- **Choose the bill a card purchase goes to:** when the bank closes the bill on another day, mid-morning, or posts a purchase late, you can now say which bill it belongs to. When adding a card purchase, **Mais opções › Fatura** (more options › bill) shows the previous one, the one by date and the next one. In *Meu dinheiro*, open the card: the arrows go from bill to bill, and tapping a purchase lets you move it to the previous or next bill, with later installments moving along. The purchase date doesn't change. See [FATURA-DA-COMPRA.md](docs/recursos/FATURA-DA-COMPRA.md).

## What's new in 1.22.0

- **Account left out of the current balance:** in *Meu dinheiro*, tap an account and turn off **Contar no Saldo atual** (count in the current balance) to keep its balance (savings, investments, meal voucher) out of the Home balance, forecast and widget. The account stays in *Meu dinheiro*, and Home shows the amount left out in a strip. Turning it back on adds it again, with no transaction changed. See [SALDO-ISOLADO.md](docs/recursos/SALDO-ISOLADO.md).

## What's new in 1.21.0

- **Pay card installments early:** open an installment of a card purchase and tap **Antecipar parcelas** (pay installments early). Pick how many (always the last ones, as banks do) and, optionally, the discount your bank app showed. With **Pagar agora com o saldo da conta** (pay now from the account balance) the amount leaves the account right away and the limit comes back, as at Nubank; off, it goes to the open bill, as at Itaú, Inter and Banco do Brasil. See [ANTECIPAR.md](docs/recursos/ANTECIPAR.md).
- **Itaú bills read correctly:** bills whose payment code has no amount no longer show an amount in the millions. The amount and due date come from the bill text.
- **Lançamentos title on a single line**, even on narrow screens.

## What's new in 1.20.0

- **Pastel themes:** Gruvbox, Tokyo Night and Nord were replaced by Lavanda, Sálvia, Pêssego and Céu e manteiga, each in a light and an OLED version. If you used a removed theme, the app switches to OLED Cinza.
- **Pill-shaped Transactions screen:** search, list and calendar are pills next to the title, the month sits in a pill with the arrows inside, and the filter is now **Filtros**, all in the theme color.
- **Network access:** the page opened in another device's browser is now Finan+ web 1.9.0.

## What's new in 1.19.0

- **New look:** rounder cards, pill-shaped buttons and a Home screen with the current balance (*Saldo atual*) on a glass card, plus round shortcuts for expense, income, transfer and reading a bill. No feature moved. See [REDESENHO.md](docs/design/REDESENHO.md).
- **Create a category without losing the transaction:** in the category list on the expense and income screen, create a new category right there; what you already filled in stays.
- **Animated Settings:** the gear on Home opens Settings (*Ajustes*) as a circle growing from it, and swiping between tabs stops at *Resumo* (Summary).
- **Support Finan+:** the Pix donation is now its own item in *Ajustes › Aplicativo*.

## What's new in 1.18.0

- **Notes on transactions:** an *Anotações (opcional)* (notes) field on the expense and income screen, for multi-line remarks. The first line shows in the list, and search and CSV include notes. Works together with Finan+ web. See [ANOTACOES.md](docs/recursos/ANOTACOES.md).
- **Icon shortcuts:** long-press the Finan+ icon to jump straight to *Nova despesa* (new expense), *Nova receita* (new income), *Transferência entre contas* (transfer) or *Ler boleto ou fatura* (read a bill). See [ATALHOS.md](docs/recursos/ATALHOS.md).
- **Updates that don't get stuck:** the *Baixar* (Download) button in the new-version notice now uses Android's download manager, with progress in the notifications. When it finishes, tap the notification to install.
- **Support Finan+:** in *Ajustes › Aplicativo › Sobre* (About), a low-key section to donate any amount via Pix. See [DOACAO.md](docs/DOACAO.md).
- **Network access updated:** the browser now gets Finan+ web 1.8.0.

## What's new in 1.17.0

- **Due-date alerts your way:** in *Ajustes › Notificações e widget*, choose what to be alerted about (bills, overdue bills, income, card bills), how early (on the day, or 1 to 7 days before) and on which days of the week. On other days, the app still alerts about anything due that same day. Details: [NOTIFICACOES.md](docs/recursos/NOTIFICACOES.md).
- **Cleaner look:** the dotted grid is gone from the background, and the *Sobre* (About) text is shorter.

## What's new in 1.16.0

- **Optional features:** in *Ajustes › Personalização › Recursos do app*, hide what you don't use (goals, limits, recurring entries, debts, cards, shared expenses, assistant, calendar, simulator and network access). Hiding only removes it from the screen: nothing is deleted and the numbers stay the same. Details: [RECURSOS.md](docs/recursos/RECURSOS.md).
- **Update check on GitHub:** an option in *Ajustes › Aplicativo › Atualizações*, off by default. When on, the app checks once a day for a new version and shows a notice on Início. Nothing is downloaded or installed on its own, and no data is sent. Details: [ATUALIZACOES.md](docs/recursos/ATUALIZACOES.md).

## What's new in 1.15.0

- **Navigation with the + in the center:** the bottom bar now has Início, Lançamentos, the **+** in the center, Meu dinheiro and Resumo. Settings (Ajustes) moved to the gear at the top of Início. Tap the + for the add menu (now with card refund and bill reading); hold it to start a new expense right away. Scrolling a list down collapses the bar; scrolling up brings it back. Details: [NAVEGACAO.md](docs/recursos/NAVEGACAO.md).

## What's new in 1.14.0

- **Credit card refunds:** record an amount refunded on the card bill (e.g. a defective product) with the "Lançar estorno neste cartão" button in the card details, or the "Estorno no cartão" switch in a new expense. The refund lowers the bill, frees up the limit and lowers the spending of its category, without changing account balances. Details: [ESTORNOS.md](docs/recursos/ESTORNOS.md).

## What's new in 1.13.0

- **Transfer between accounts:** a new "Transferir entre contas" option in the + button and in My money › Accounts and cards. The amount leaves one account and enters the other on the same day, without counting as income or expense (it stays out of the Summary, limits, reports and the assistant). The list shows both sides in a neutral color; editing or deleting one side changes both. Backup, CSV and network access keep the transfer. Details: [TRANSFERENCIAS.md](docs/recursos/TRANSFERENCIAS.md).

## What's new in 1.12.0

- **New icons:** every icon in the app is now from Phosphor Icons (MIT license), lighter and rounder: Regular strokes in lists and buttons, the filled version on the active bottom tab and Duotone for icons inside squares (categories, My money, Settings). "To receive" and "To pay" use arrows in a circle. Only the drawings changed. Details: [ICONES.md](docs/design/ICONES.md).
- **Network access with Finan+ web 1.5.0:** the computer's browser shows the same look and rules as the app, including goal reserves and shared expenses.
- No calculation rule or saved data changed. Full list in [CHANGELOG.md](CHANGELOG.md).

## What's new in 1.11.0

- **One number, one name, one rule:** Home, Transactions (list and calendar), Summary and the widget share the same calculation for To receive, To pay, Reserved for goals and Forecast. Money already saved in a goal is no longer subtracted twice, and overdue items show up in "To pay".
- **My money** with a summary at the top, an alert when a goal will miss its deadline, and dedicated screens for Accounts and cards, Debts (new), Limits, Goals and Categories.
- **New expense** with category and date chips, a collapsed "More options" with a summary, and "Undo" after saving.
- **Categories** on their own screen (drag to reorder, swipe to archive). Credit card and overdraft are no longer categories; Loan becomes Debts.
- Regrouped **Settings**, redesigned **Shared expense** and **What if…?**; correct plurals, one icon per concept and dedicated colors for goals (amber) and cards (lilac). Details: [REDESIGN-COERENCIA.md](docs/design/REDESIGN-COERENCIA.md).

## What's new in 1.10.0

- **Home:** current balance and end-of-month forecast in a single card (an "info" button explains the forecast), "Still to receive" and "Still to pay" with the next amount, one Assistant warning when the balance does not cover the upcoming bills, and upcoming due dates grouped by day. Details: [INICIO.md](docs/recursos/INICIO.md).
- **Summary:** month badge, result with the forecast balance and the amount saved in goals, comparison only when the previous month has data, an "In" / "Out or on the card" flow, up to 5 categories plus "Others", and history only for months with data. Details: [RESUMO.md](docs/recursos/RESUMO.md).
- **New transaction screen:** full-screen Expense / Income form with a large amount formatted as you type, "Pay with" / "Receive in", the native date picker, a category drawer with search and recent picks, description suggestions and a fixed "Save" button with a confirmation. Details: [LANCAMENTO.md](docs/recursos/LANCAMENTO.md).
- **My money:** overview (In accounts, In goals, Open bills), tappable accounts and cards, the bill inside each card with limit usage and alerts, a Planning card with goals and monthly limits, and collapsible Accounts / Cards sections that remember their state. Details: [MEU-DINHEIRO.md](docs/recursos/MEU-DINHEIRO.md).
- No calculation rule and no saved data changed. Full list: [CHANGELOG.md](CHANGELOG.md).

## Features

| Area | What it does |
|---|---|
| Navigation | Bottom bar with Home, Transactions, My money, Summary and Settings; swipe sideways to move between tabs. The **+** button adds an expense, income, recurrence or shared expense |
| Home | Balance and forecast, what is still to receive and pay, Assistant warning, upcoming due dates, limits and goals |
| Transactions | **List** by month with custom period, search, quick filters, daily balance and mark as paid. **Calendar** with the balance of each day, bills on their due date and upcoming recurrences shown as "Forecast" |
| My money | Accounts, credit cards with the current bill and limit usage, card details with purchases and bill history, goals (saving into a goal takes money out of the account without counting as an expense), monthly limits per category, categories, shared expenses and the "What if…?" simulator |
| Summary | Result, income and expenses, money flow, expenses by category and monthly history, plus PDF export |
| Bill reader | Amount and due date from a PDF bill (including password-protected ones), a boleto line or a Pix copy-and-paste code, all on the device |
| Shared expenses | Split a bill equally or by amount, see who owes what, record partial payments, attach the receipt and share a PDF or image |
| Assistant | On the device, no internet: category suggestion, month summary, tips and quick questions, each with a "Why?" |
| Settings | 11 themes (System, Light, OLED Gray and the pastel Lavender, Sage, Peach and Sky & Butter, each in a light and an OLED version) with optional glass effect, PIN, biometrics, hide values, auto-lock, screenshot blocking, notifications, widget, CSV, backup, encrypted **automatic backup** to a folder, restore |
| Network access | Optional: the phone serves Finan+ web to a browser on the same Wi-Fi over HTTPS, with a 6-digit code and approval on the phone; data never leaves the phone |
| Widgets and notifications | Ten widgets with balance, bills, card bill, goals, limits and shortcuts; a daily reminder of overdue and upcoming bills, discreet when the app is protected |

## Privacy and security

- Data encrypted with AES-256-GCM, key kept in the Android Keystore.
- PIN and/or strong biometrics, automatic lock, screenshots blocked by default and "hide values".
- No ads, no trackers, no account. The network permission is used only for the optional local network access.

## Building and testing

Open the project in a recent stable **Android Studio** and press **Run**. Requirements: Android 8.0 (API 26) or newer; target SDK 35.

```bash
./gradlew test   # business rules (JUnit)
```

GitHub Actions builds and tests every push to `main`, every pull request and every tag. The "Capturas de tela" workflow renders the screens with Robolectric.

## License

Finan+ is free software under the **GNU GPL v3 or later**. Third-party components and their licenses: [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
