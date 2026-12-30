# Redesenho do Finan+

> **Desde a 1.24.0 o visual é outro:** veja [Hoje em um relance](HOJE-EM-UM-RELANCE.md). As regras e as contas abaixo continuam valendo; as partes sobre posição, cores e formato contam como era antes.

Proposta visual (protótipo navegável): https://claude.ai/artifact/JwB3XzYrwSNUysFotuVWDy

**Regra principal: só o visual muda.** Todas as funções, nomes, textos e caminhos que o app já tem continuam. O redesenho é feito na branch `redesenho`, em partes; cada parte é um PR para essa branch, e o `main` só recebe o resultado quando ele estiver pronto e aprovado.

## Princípios

1. **Uma pergunta por tela.** Cada tela responde uma dúvida; o resto fica a um toque.
2. **Palavras do dia a dia.** Os nomes atuais ficam (Saldo atual, Falta receber, Falta pagar, Próximos vencimentos…); o visual só deixa cada um mais fácil de achar.
3. **Cor com significado fixo, nunca sozinha.** Verde entrou, vermelho saiu, lilás cartão, âmbar metas, azul ação. Todo valor tem sinal (+ ou −) e cada tipo tem seu ícone.
4. **Um número grande por bloco**, com o contexto em letra menor embaixo.
5. **O mais usado na mão.** Atalhos redondos no Início para as ações do menu do +; o + segue no centro da barra.
6. **Nada sai do lugar.** As funções continuam nos mesmos caminhos.

## Base visual (parte 1)

| Elemento | Como fica |
|---|---|
| Cartões (`Glass`) | cantos de 28 dp (`FinRadius.card`); o efeito vidro continua opcional em Ajustes › Aparência |
| Botão principal (`PrimaryButton`) | 56 dp de altura, em pílula, com sombra suave na cor de ação |
| Pílulas e filtros (`Pill`, `SegmentedChoice`) | totalmente arredondados |
| Quadradinho de ícone (`IconTile`) | raio proporcional ao tamanho (`FinRadius.tileRatio`) |
| Atalho redondo (`ShortcutButton`) | círculo de vidro de 60 dp com ícone colorido e nome embaixo; área de toque ≥ 72 dp |
| Barra inferior | flutuante, cantos de 32 dp, sombra na cor de ação; o + continua no centro |

Todos os temas (claro, escuros, OLED, Gruvbox…) usam os mesmos componentes; as cores vêm da paleta de cada tema.

## Início (parte 2)

- **Topo na cor de ação**, com cantos de 32 dp: "Finan+", a data, "Ocultar valores", Ajustes, o **Saldo atual** em destaque e o **Previsto** (com o ⓘ e a comparação com o mês anterior) num bloco translúcido. A barra "Despesas equivalem a …% das receitas" continua no mesmo lugar. Texto branco sobre o azul (contraste ≥ 4,5:1); nos temas escuros o topo usa o tom suave do destaque.
- **Atalhos redondos** logo abaixo: Despesa, Receita, Transferir e Ler boleto, que abrem as mesmas telas do menu do +.
- O resto do Início não muda: Falta receber / Falta pagar, Assistente, avisos de atualização e Próximos vencimentos.
- O menu do + ("Adicionar movimentação") já segue a base visual da parte 1 e não muda.

## Nova despesa/receita e Lançamentos (parte 3)

- **Despesa | Receita** em pílula, cada lado com o ícone do seu significado (seta para baixo vermelha, seta para cima verde). O fundo continua neutro; a cor forte fica no valor, como antes.
- **Categoria** em quadradinhos com ícone e nome embaixo: as mesmas 4 mais usadas e "Todas", que abre a lista completa como antes.
- O resto do formulário (data, descrição e sugestões, anotações, Mais opções, Salvar) e a tela de Lançamentos já seguem a base visual da parte 1 e não mudam.

## Meu dinheiro, Contas e cartões e Metas (parte 4)

- Todos os cartões dessas telas (e de Despesas compartilhadas e Categorias) usam o mesmo canto de 28 dp (`FinRadius.card`), no lugar dos 18–26 dp variados de antes: a mesma "família" visual do Início.
- Os quadradinhos de ícone dos itens de Meu dinheiro passam a 44 dp, como na proposta.
- A ordem, os textos e o que cada item abre não mudam.

## Resumo, Ajustes, Boas-vindas e o resto (parte 5)

- O mesmo canto de 28 dp em todos os cartões que ainda tinham raios próprios: Resumo, resumo do mês, Ajustes, Boas-vindas, Lançamentos e calendário, Assistente, aviso de atualização, Início (Próximos vencimentos e Falta receber/pagar) e as telas de lançamento, transferência e leitura de boleto.
- Com isso, o app inteiro usa uma só forma de cartão, como na proposta. Textos, ordem e funções não mudam.

## Partes

1. Base visual (este documento)
2. Início e menu do +
3. Nova despesa/receita e Lançamentos
4. Meu dinheiro, Contas e cartões e Metas
5. Resumo, Ajustes e Boas-vindas
