# Navegação: barra com o + no centro

> **Desde a 1.24.0 o visual é outro:** veja [Hoje em um relance](../design/HOJE-EM-UM-RELANCE.md) e, em teste, [Saldo gigante](../design/SALDO-GIGANTE.md). As regras e as contas abaixo continuam valendo; as partes sobre posição, cores e formato contam como era antes.

A barra inferior tem **4 abas e o + no centro**: Início, Lançamentos, **+**, Meu dinheiro e Resumo. Mockup no canvas "Finan+ · navegação lateral direita" (artboards C, D e E).

## O que mudou

- **Ajustes saiu da barra.** Abre pela **engrenagem no topo do Início**, ao lado de "Ocultar valores". O deslize lateral passa só pelas 4 abas da barra e para em Resumo; Ajustes abre por cima das abas, como um círculo que cresce a partir da engrenagem (e encolhe de volta até ela), e "Voltar" leva ao Início, como antes.
- **O + fica no centro da barra**, centralizado na mesma linha das abas, e não flutua mais por cima do conteúdo da lista.
  - **Tocar:** abre o menu **Adicionar movimentação** (Despesa, Receita, Transferência entre contas, Estorno no cartão, Ler boleto ou fatura, Nova recorrência e Despesa compartilhada). "Estorno no cartão" só aparece com um cartão cadastrado e abre no primeiro cartão (dá para trocar em "Pagar com").
  - **Segurar:** abre direto uma **despesa nova**, com vibração curta.
- **A barra recolhe ao rolar.** Rolando qualquer lista para baixo, a barra vira uma pílula com a **aba atual**, o **+** e, no Início e em Lançamentos, **voltar ao topo**. Ela volta inteira ao rolar para cima, ao tocar na aba da pílula ou ao trocar de aba. O deslize horizontal entre abas não mexe nela.
- **Sem faixa de fundo atrás da barra:** ela flutua sobre o fundo do app, inteira ou recolhida.
- **Respiro no fim de toda lista:** o mesmo espaço em todas as abas, para o último item sempre poder rolar até ficar acima da barra.
- O aviso "Despesa salva · Desfazer" fica centralizado acima da barra (antes ficava à esquerda, para não ficar sob o + flutuante).

## Código

- `ui/Root.kt`: `BottomNav` (barra inteira e recolhida, com `AnimatedContent`), `CollapsedNav`, `AddButton` (`combinedClickable`: toque e segurar), `NavItem`; a barra recolhe por um `NestedScrollConnection` no pager (só o movimento vertical); `bottomSpace()` igual para todas as abas.
- `ui/screens/HomeScreen.kt`: engrenagem de Ajustes no topo.
- `ui/screens/Sheets.kt` (`AddChoiceEditor`): Estorno no cartão e Ler boleto ou fatura no menu do +.
- Testes de tela: Ajustes abre pela engrenagem (`ScreenshotTest`, `RedesignVisualTest`, `LicensesScreenTest`); `TabSwipeTest` confere que o deslize para em Resumo, sem página de Ajustes.
