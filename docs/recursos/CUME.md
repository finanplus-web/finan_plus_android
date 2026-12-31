# Cume

Mostra em que fase está o seu dinheiro, qual é o próximo passo e como dividir o mês em seis partes. Fica em **Meu dinheiro › Cume**.

É o único recurso que **começa desligado**. Liga em **Ajustes › Recursos do app › Cume**.

O método é inspirado no livro *Fator de Enriquecimento*, de Paulo Vieira (Editora Gente, 2016). Os textos são do Finan+, e não há vínculo com o autor ou a editora. O crédito aparece no fim da tela.

## O fator

`fator = (renda ÷ R$ 10 mil) × (% investido ÷ 10) × (% que rende ao ano)`

A renda aparece nos dois primeiros termos, então a conta é o mesmo que `valor investido por mês ÷ R$ 1.000 × rendimento`. Um deles em zero zera tudo.

| Fase | A partir de |
|---|---|
| Perdido | 0 |
| Sobrevivente | acima de 0 |
| Não serei rico | 1 |
| Zona de conforto | 5 |
| Começando a jornada | 15 |
| Na jornada | 30 |
| Focado | 60 |
| Milionário | 100 |
| Multimilionário | 240 |
| Megamilionário | 500 |
| Ultramilionário | 1.000 |
| Bilionário | 5.000 |

- **Renda e investimento:** média dos 3 meses completos anteriores, a mesma base do [simulador](SIMULADOR.md). Dá para digitar outro número em "Ajustar números".
- **Rendimento:** a pessoa digita, já sem a inflação. A tela faz a conta para quem só sabe a taxa cheia.
- **Em 10 anos:** só o que for investido daqui em diante, em dinheiro de hoje, sem impostos.

## As seis partes

| Nível | A si mesmo | Doar | Contas | Investir | Sonhos | Livre |
|---|---|---|---|---|---|---|
| Iniciante | 5 | 10 | 60 | 10 | 10 | 5 |
| Discípulo | 3 | 15 | 50 | 17 | 10 | 5 |
| Candidato a rico | 2 | 15 | 45 | 33 | 5 | 0 |
| Rico | 0 | 15 | 35 | 50 | 0 | 0 |
| Sob medida | a pessoa escolhe, de 5 em 5% | | | | | |

## O mês inteiro, um de cada vez

As setas passam do mês atual até 12 meses à frente. Cada mês tem os próprios valores:

- **Entra no mês:** o que já foi recebido, o que está a receber e as recorrências previstas. Sem nenhuma entrada no mês, usa a renda digitada ou a de um mês típico, e a tela avisa.
- **Sai no mês:** o que já saiu, as contas pendentes, as parcelas, as recorrências previstas e o que falta guardar nas metas. No mês atual, também as contas atrasadas.
- **Compra no cartão** conta no mês da compra, pela categoria. O pagamento da fatura não conta de novo. Por isso o "Sai no mês" pode ser diferente do que o Resumo mostra.

Cada valor vai para uma parte assim:

- **despesas**, pela categoria. O Cume sugere a parte pelo nome, e a pessoa troca em "Onde entra cada coisa";
- **metas** entram em Sonhos, até a pessoa trocar;
- **transferências** para uma conta marcada (corretora, poupança). O que sai dessa conta depois não conta de novo.

## Alocar

**Alocar pelo cálculo** dá a cada parte o que falta para o valor dela. Se o que está livre não cobre tudo, divide na mesma proporção. Tocar em uma parte permite escolher outro valor.

A alocação é um plano do mês. O dinheiro continua na conta até a pessoa pagar, guardar na meta ou transferir. Quando ela lança, o valor passa de "alocado a usar" para "já saiu".

## O que muda nos dados

Nada além das escolhas da pessoa. Saldo, metas e lançamentos ficam iguais. O backup ganha o campo `cume` quando há alguma escolha. O Finan+ web não conhece o campo, e o celular mantém o que tinha (`RemoteSave.keepPlans`).

## Código

- `core/Cume.kt`: contas, sem Android. Testes em `CumeTest`.
- `ui/screens/CumeScreen.kt`: telas e a montanha.
- Fotos das telas: `RelanceTest` (`cume…`).
