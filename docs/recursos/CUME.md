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

O que já foi para cada parte sai dos lançamentos **realizados** do mês:

- **despesas**, pela categoria. O Cume sugere a parte pelo nome, e a pessoa troca em "Onde entra cada coisa";
- **metas**, pelo que foi guardado menos o que foi retirado. Entram em Sonhos, até a pessoa trocar;
- **transferências** para uma conta marcada (corretora, poupança). O que sai dessa conta depois não conta de novo.

## O que muda nos dados

Nada além das escolhas da pessoa. Saldo, metas e lançamentos ficam iguais. O backup ganha o campo `cume` quando há alguma escolha. O Finan+ web não conhece o campo, e o celular mantém o que tinha (`RemoteSave.keepPlans`).

## Código

- `core/Cume.kt`: contas, sem Android. Testes em `CumeTest`.
- `ui/screens/CumeScreen.kt`: telas e a montanha.
- Fotos das telas: `RelanceTest` (`cume…`).
