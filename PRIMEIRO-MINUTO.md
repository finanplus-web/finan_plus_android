# Primeiro minuto

Na primeira abertura, quando ainda não há lançamentos, o Finan+ não abre mais o Início zerado. Ele faz três perguntas
e monta o mês antes do primeiro lançamento:

1. **Quanto você tem hoje?** Vira o saldo inicial da Conta principal.
2. **Quando cai o seu salário?** Valor e dia. Vira uma receita recorrente (categoria Salário).
3. **Quais contas se repetem todo mês?** Sugestões marcáveis (Aluguel, Condomínio, Luz, Água, Internet, Celular,
   Streaming) e **Outra conta**, cada uma com valor e dia. Cada uma vira uma despesa recorrente.

Embaixo das perguntas, o **Previsto em 31/12** (o mesmo número do Início) muda a cada resposta.

## Regras

- Tudo é opcional. **Pular** abre o app vazio, como antes. Campo em branco é pulado: sem salário, nenhuma receita é
  criada. Uma conta marcada sem valor é o único erro, para a pessoa não achar que ela entrou na previsão.
- As recorrências começam hoje. O que já caiu neste mês está no saldo de hoje, então um salário ou uma conta cujo dia
  já passou só aparece no mês que vem; o que ainda vai cair fica pendente neste mês.
- Nada é gravado até **Ver meu mês**. Depois, tudo é dado comum do app: dá para editar em Meu dinheiro › Contas e
  Meu dinheiro › Recorrências.
- **Já tenho um backup** continua levando para Ajustes, para restaurar.
- A apresentação dos recursos continua em Ajustes › Sobre › Ver apresentação.

Código: `core/FirstSetup.kt` (regras, testado em `FirstSetupTest`) e `ui/screens/FirstSetupScreen.kt` (tela).
