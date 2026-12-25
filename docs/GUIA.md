# Guia do Finan+ para Android

Tudo o que o app faz, tela por tela, e onde ler mais sobre cada parte.

## O que tem

| Área | Recursos |
|---|---|
| Navegação | Barra inferior com Início, Lançamentos, o **+** no centro, Meu dinheiro e Resumo; Ajustes fica na engrenagem no topo do Início. Também dá para **deslizar para o lado** e passar à aba vizinha. Tocar no + abre o menu de movimentações; segurar abre direto uma despesa nova. A barra recolhe ao rolar para baixo ([NAVEGACAO.md](recursos/NAVEGACAO.md)) |
| Primeira abertura | Apresentação em 4 páginas (o que o app faz, contas e cartões, planejamento, privacidade e backup), com **Pular** e **Já tenho um backup**. Dá para rever em *Ajustes › Sobre › Ver apresentação* |
| Meu dinheiro | Visão geral (Na conta, Em metas, Faturas abertas); contas em linhas tocáveis com "+ R$ X guardados em metas"; um card por cartão com a fatura dentro (vencimento, "daqui a N dias", uso do limite com alerta a partir de 70% e 90%, "Pagar fatura") e detalhe do cartão com compras e histórico; Planejamento com metas ([METAS.md](recursos/METAS.md)) e limites mensais; Contas e Cartões recolhíveis com resumo e alertas; categorias, despesas compartilhadas e simulador. Detalhes em [MEU-DINHEIRO.md](recursos/MEU-DINHEIRO.md) |
| Início | Saldo atual e saldo previsto no fim do mês num cartão só (com "info" explicando a conta), "Falta receber" e "Falta pagar" com o próximo valor e atalho para Lançamentos filtrado, um aviso do Assistente quando o saldo não cobre as próximas contas, próximos vencimentos agrupados por data, limites e metas. Detalhes em [INICIO.md](recursos/INICIO.md) |
| Lançamentos | **Lista**: ‹ mês › com período livre e situação no botão de ajuste, busca, filtros de um toque (Todos, Receitas, Despesas, Pendentes), resumo do período com o que falta receber e pagar, lançamentos agrupados por dia com o saldo de cada dia, marcar como pago. **Calendário**: o mês em grade com o saldo de cada dia, receitas, despesas e faturas no vencimento, atrasos em destaque, totais do mês, lançamentos do dia escolhido, saldo previsto ao fim do dia e Receita/Despesa já com a data (ou tocar de novo no dia). Nos próximos meses, as recorrências aparecem como **Previsto** ([RECORRENCIAS.md](recursos/RECORRENCIAS.md)). Detalhes em [CALENDARIO.md](recursos/CALENDARIO.md) |
| Resumo (relatórios) | Mesmo ‹ mês › da aba Lançamentos, selo "Mês em andamento" ou "Mês encerrado", resultado com saldo previsto e guardado em metas, Receitas e Despesas com comparação só quando há dados, fluxo "Entrou" e "Saiu ou foi para o cartão", até 5 categorias com "Outras", evolução dos meses com dados (toque abre o detalhe) e botão PDF. Detalhes em [RESUMO.md](recursos/RESUMO.md) |
| Simulador "E se…?" | Economizar por mês, quanto tempo para comprar, mudança na renda e antecipar dívida parcelada, a partir da média dos últimos 3 meses. Nada é gravado; dá para transformar em meta. Detalhes em [SIMULADOR.md](recursos/SIMULADOR.md) |
| Editores | **Lançamento** em tela cheia (Despesa/Receita, valor em destaque, categoria em gaveta com busca e recentes, "Pagar com" conta ou cartão, data, descrição com sugestões; parcelas, repetição e situação em "Mais opções", ver [LANCAMENTO.md](recursos/LANCAMENTO.md)), meta, conta, cartão, recorrência (com início, pausa e edição), limite, pagamento de fatura |
| Ler fatura ou boleto | Valor e vencimento de uma fatura em PDF (inclusive com senha, que pode ser lembrada por cartão), da linha digitável do boleto ou do Pix copia e cola. Também por **Compartilhar › Finan+**. Fatura de cartão é comparada com a calculada pelo app. Tudo no aparelho; você confere antes de salvar. Detalhes em [FATURAS.md](recursos/FATURAS.md) |
| Despesas compartilhadas | Em **Meu dinheiro** e no botão **+**: divida uma despesa igualmente ou pelo valor de cada um, diga quem pagou e veja quem deve e quanto. Registre pagamentos totais ou parciais, anexe a nota fiscal (cifrada, só no aparelho), filtre o histórico e gere o comprovante em PDF para baixar ou enviar pelo WhatsApp. Não mexe no saldo. Detalhes em [DESPESAS-COMPARTILHADAS.md](recursos/DESPESAS-COMPARTILHADAS.md) |
| Ajustes | 11 temas (Sistema, Claro, OLED Cinza e os pastel Lavanda, Sálvia, Pêssego e Céu e manteiga, cada um em versão clara e OLED) com **efeito vidro** opcional, saldo acumulado entre os meses em Lançamentos (opcional), PIN, biometria, ocultar valores, bloqueio automático, bloqueio de capturas de tela, notificações, widget, contas/cartões, recorrências, limites, categorias (com renomear), CSV, backup, **backup automático** diário criptografado numa pasta ([BACKUP-AUTOMATICO.md](recursos/BACKUP-AUTOMATICO.md)), restauração, apagar tudo, **busca de atualizações no GitHub** (opcional, desligada por padrão; [ATUALIZACOES.md](recursos/ATUALIZACOES.md)) |
| Relatório em PDF | Qualquer período (atalhos ou datas): resumo com comparação ao período anterior, gastos por categoria (gráfico e tabela com limites), evolução mensal, maiores despesas, contas, metas e lista de lançamentos, com páginas numeradas. Em *Relatórios* ou *Ajustes › Dados* |
| Assistente | No aparelho, sem internet: sugestão de categoria pela descrição, resumo do mês, dicas (duplicados, aumento de preço, ritmo do limite, acima da média, pequenos gastos, gastos fixos) e perguntas rápidas. Cada resultado tem “Por quê?”. Detalhes em [ASSISTENTE.md](recursos/ASSISTENTE.md) |
| Acesso pela rede | Opcional, em *Ajustes › Acesso pela rede*: o celular serve o Finan+ web completo para o navegador de outro aparelho **na mesma rede Wi-Fi**, por HTTPS com certificado próprio do celular. Código de 6 dígitos + "Permitir" no celular. Os dados continuam só no celular. Detalhes em [ACESSO-PELA-REDE.md](recursos/ACESSO-PELA-REDE.md) |
| Widget | Saldo atual, previsto e próximo vencimento. Respeita "Ocultar valores" e a opção "Mostrar valores no widget" |
| Notificações | Uma vez por dia (~9h): contas atrasadas ou vencendo, valores a receber e faturas a vencer. Com PIN, digital ou "Ocultar valores", mostra só "N lançamentos pedem atenção" |

## Levar os dados do Finan+ web para o app

1. No Finan+ web: *Ajustes › Dados › Backup JSON*.
2. Envie o arquivo para o celular.
3. No app: *Ajustes › Dados › Restaurar* e escolha o arquivo.

O formato é o mesmo nos dois sentidos. Itens inválidos são ignorados e informados.

## Documentos de cada recurso

- O que mudou em cada versão: [CHANGELOG.md](../CHANGELOG.md)
- Calendário de lançamentos (como ler e o que entra na conta): [CALENDARIO.md](recursos/CALENDARIO.md)
- Simulador "E se…?" (as contas e o que não considera): [SIMULADOR.md](recursos/SIMULADOR.md)
- Backup automático criptografado numa pasta: [BACKUP-AUTOMATICO.md](recursos/BACKUP-AUTOMATICO.md)
- Metas e reserva para meta (guardar tira da conta sem ser despesa): [METAS.md](recursos/METAS.md)
- Recorrências nos próximos meses ("Previsto"): [RECORRENCIAS.md](recursos/RECORRENCIAS.md)
- Ler fatura ou boleto (PDF com senha, linha digitável e Pix): [FATURAS.md](recursos/FATURAS.md)
- Lançamentos: reservas para meta como "guardado" e busca recolhível: [LANCAMENTOS-METAS-E-BUSCA.md](recursos/LANCAMENTOS-METAS-E-BUSCA.md)
- Início: saldo e previsto num cartão, aviso de risco do Assistente e próximos vencimentos agrupados: [INICIO.md](recursos/INICIO.md)
- Resumo: resultado com previsto, fluxo "Entrou/Saiu", categorias e evolução: [RESUMO.md](recursos/RESUMO.md)
- Nova tela de lançamento (Receita e Despesa): [LANCAMENTO.md](recursos/LANCAMENTO.md)
- Meu dinheiro: visão geral, cartões com fatura e seções recolhíveis: [MEU-DINHEIRO.md](recursos/MEU-DINHEIRO.md)
- Redesign premium e coerente (glossário único de valores, ícones, cores e componentes): [REDESIGN-COERENCIA.md](design/REDESIGN-COERENCIA.md)
- Despesas compartilhadas (divisão, quem deve a quem, pagamentos e comprovante em PDF): [DESPESAS-COMPARTILHADAS.md](recursos/DESPESAS-COMPARTILHADAS.md)
- Como o assistente decide cada coisa: [ASSISTENTE.md](recursos/ASSISTENTE.md)
- Acesso pela rede (uso, certificado, segurança): [ACESSO-PELA-REDE.md](recursos/ACESSO-PELA-REDE.md) · auditoria: [AUDITORIA-LAN.md](auditorias/AUDITORIA-LAN.md)
- Auditoria de outubro de 2026 e o que foi corrigido: [docs/AUDITORIA-2026-10.md](auditorias/AUDITORIA-2026-10.md)
- Componentes de terceiros e licenças: [THIRD_PARTY_NOTICES.md](../THIRD_PARTY_NOTICES.md) · auditoria de licenças: [docs/OPEN_SOURCE_COMPLIANCE_AUDIT.md](OPEN_SOURCE_COMPLIANCE_AUDIT.md)
