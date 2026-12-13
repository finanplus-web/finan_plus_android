# Redesenho do Finan+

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

## Partes

1. Base visual (este documento)
2. Início e menu do +
3. Nova despesa/receita e Lançamentos
4. Meu dinheiro, Contas e cartões e Metas
5. Resumo, Ajustes e Boas-vindas
