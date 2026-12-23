# IA externa (experimental)

Em Ajustes › Assistente › **IA externa**, o Finan+ pode mandar perguntas livres para um serviço de IA que você escolher. Vem **desligado** e só funciona com internet. O resto do assistente continua 100% no aparelho.

## Regra principal: o app calcula, a IA só explica

Testes com modelos pequenos (LFM2.5 1.2B, Qwen3.5 0.8B e 2B, rodando no celular) mostraram que eles erram contas simples, esquecem a fatura e inventam regras de banco quando recebem os dados crus. Por isso:

- a IA **nunca** recebe a lista de lançamentos;
- o Finan+ calcula tudo e manda só um **resumo pronto** (`core/assist/AiContext.kt`);
- as instruções pedem para usar só esses números e não inventar taxas nem regras.

## O que é enviado

Só o resumo do mês, que você vê inteiro em **Ver o que é enviado**:

- data de hoje, saldo atual e previsto no fim do mês (visão do Início: contas fora do Saldo atual entram só como um total de "reserva");
- entradas e saídas do mês, contas a pagar e a receber até o fim do mês;
- faturas em aberto (com o nome do cartão) e o total de parcelas futuras;
- gastos por categoria no mês e a média dos 3 meses anteriores, limites por categoria;
- metas como "Meta 1, Meta 2" (sem o nome), recorrências somadas e os últimos meses.

**Não vai:** descrição de lançamentos, observações, nomes de contas e de metas.

## Serviços

Qualquer serviço no formato de chat da OpenAI (`/chat/completions`): OpenAI, Google Gemini (endpoint compatível), OpenRouter, ou **Ollama no seu próprio servidor**. Informe:

- **Endereço:** a base, ex.: `https://api.openai.com/v1`. Só HTTPS: para o Ollama, coloque-o atrás do HTTPS do seu servidor (proxy reverso).
- **Modelo:** ex.: `gpt-4o-mini`, `gemini-2.5-flash`, `qwen3.5:9b`.
- **Chave:** opcional no Ollama.

Endereço, modelo e chave ficam só neste aparelho, num arquivo separado das configurações, e não entram no backup (o app tem `allowBackup=false`). **Apagar configuração da IA** limpa tudo.

A resposta aparece com o aviso de que foi gerada por IA. O pedido usa temperatura 0,3 e o raciocínio entre `<think>` e `</think>` é removido.
