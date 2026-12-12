# Notificações de vencimento

Em *Ajustes › Notificações e widget*, o interruptor **Avisar vencimentos** liga um aviso por dia, por volta das 9h. Ele só aparece quando há algo para avisar. Com ele ligado, dá para escolher:

- **Avisar sobre:** contas a pagar, contas atrasadas, valores a receber e faturas do cartão. Cada tipo liga e desliga separado.
- **Avisar com antecedência:** só no dia do vencimento, ou 1, 2 (padrão), 3, 5 ou 7 dias antes.
- **Dias da semana:** em quais dias o aviso sai (padrão: todos). Embaixo dos dias aparece o resumo ("Dias úteis", "Fins de semana", "Seg, Qua, Sex"…).
- **Nos outros dias, avisar o que vence hoje:** aparece quando nem todos os dias estão marcados. Ligado (padrão), fora dos dias escolhidos o aviso sai mesmo assim se alguma conta, fatura ou receita vencer no próprio dia, para nada vencer sem aviso. Desligado, nos outros dias não sai aviso nenhum.

Com bloqueio do app (PIN ou digital) ou com *Ocultar valores*, a notificação não mostra títulos nem valores, como antes.

As escolhas ficam neste aparelho e não vão para o backup. Quem já usava o app continua recebendo o mesmo aviso de antes (todos os tipos, 2 dias antes, todos os dias).

Regra: `core/NotifyRules.kt` (testes em `NotifyRulesTest`); tela: `NotifySettings` em `SettingsScreen.kt`.
