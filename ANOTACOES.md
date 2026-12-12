# Anotações nos lançamentos

Cada despesa ou receita pode ter uma **anotação**: um texto livre, de várias linhas, para o que não cabe na descrição (ex.: "troca combinada com a loja até 20/12", "ver garantia", "dividir com a Ana").

- **Onde:** na tela de lançamento, logo abaixo da descrição, em **Anotações (opcional)**. Até 1000 caracteres; o contador aparece perto do limite.
- **Na lista:** a primeira linha da anotação aparece em itálico, abaixo da categoria.
- **Na busca:** a busca de Lançamentos também procura nas anotações.
- **No CSV:** coluna `anotacoes`.
- **No backup e no Acesso pela rede:** campo `note` de cada lançamento, igual ao Finan+ web. A anotação vai junto quando o backup é aberto no web ou no Linux, e volta sem perder nada.
- **Parcelas:** a anotação escrita ao criar o lançamento vai para todas as parcelas.
- Não entra em nenhum cálculo (saldo, fatura, limites, metas ou assistente).

## Para quem mantém o código

- `Tx.note`, `Tx.NOTE_MAX` e `Tx.cleanNote` (`core/Model.kt`) seguem o `cleanNote` do web: quebras de linha do Windows viram `\n`, sem espaços nas pontas, no máximo 1000 caracteres (contando emoji como um).
- `TxDraft.note = null` mantém a anotação ao editar; `""` apaga.
- Testes: `TxNoteTest`.
