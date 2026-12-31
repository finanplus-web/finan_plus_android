# Changelog

## Não lançado

- **Adiantar fatura** ([ADIANTAR-FATURA.md](docs/recursos/ADIANTAR-FATURA.md)): em **Pagar fatura**, agora dá para escolher a fatura, inclusive a dos próximos meses, e pagar o valor integral ou outro valor. O valor sai da conta, o limite volta na hora e o fechamento não muda. O pagamento fica na fatura escolhida: uma compra nova em janeiro não reabre a de fevereiro que já foi paga. O detalhe do cartão mostra quando a fatura está paga, e editar um pagamento permite trocar a fatura.
- **Acesso pela rede com o Finan+ web 1.11.0** ([ACESSO-PELA-REDE.md](docs/recursos/ACESSO-PELA-REDE.md)): a página que o celular abre no navegador também deixa adiantar fatura.

## 1.25.0 — Widgets e exportações no visual novo (30/12/2026)

- **Dez widgets no visual novo** ([WIDGETS.md](docs/recursos/WIDGETS.md)): Saldo, Saldo em linha, Saldo e mês, Painel, Próximas contas, Próxima conta, Fatura, Meta, Limites e Lançar. Eles usam o tema escolhido no app e mostram mais conteúdo quando você aumenta o tamanho.
- **Widget com "R$ ••••" mesmo sem senha:** ao tirar o PIN ou a digital, o widget volta a mostrar os valores, se já mostrava antes. Com os valores ocultos, tocar no widget pergunta se você quer mostrar.
- **Widget com dados antigos:** duas mudanças seguidas no app podiam deixar o widget com o valor da primeira.
- **Relatório em PDF e despesas compartilhadas** ([EXPORTACOES.md](docs/design/EXPORTACOES.md)): os arquivos que saem do app seguem o visual novo. O relatório abre com o saldo do período gigante, cada categoria tem ícone e barra com a média e o limite, e os lançamentos ficam separados por mês. A imagem e o comprovante das compartilhadas destacam quanto falta receber, e um anel mostra quanto cada pessoa já devolveu.
- **Acesso pela rede com o Finan+ web 1.10.0** ([ACESSO-PELA-REDE.md](docs/recursos/ACESSO-PELA-REDE.md)): a página que o celular abre no navegador de outro aparelho passa da 1.9.0 para a 1.10.0. Ela vem com o visual novo, metas mês a mês, simulações salvas e antecipar parcelas. Desfazer ou pular o mês de uma meta e guardar só uma parte continuam no celular.
- **Conta fora do Saldo atual pela rede:** a página antiga não conhecia essa opção, e gravar pelo navegador fazia a conta voltar a somar no Saldo atual. Se isso aconteceu com você, desligue de novo **Contar no Saldo atual** na conta.

## 1.24.0 — Hoje em um relance (30/12/2026)

- **Visual novo em todas as telas** ([HOJE-EM-UM-RELANCE.md](docs/design/HOJE-EM-UM-RELANCE.md)): blocos por assunto, números grandes e uma cor para cada coisa (azul nas contas, lilás no cartão, âmbar nas metas). Os 11 temas e o efeito vidro continuam.
- **Número principal gigante** ([SALDO-GIGANTE.md](docs/design/SALDO-GIGANTE.md)): em cada tela ele fica solto sobre um fundo na cor do assunto. Folhas, formulários, Ajustes, boas-vindas e bloqueio seguem o mesmo desenho.
- **Início:** o saldo atual abre a tela, com o previsto logo embaixo. Depois vem a conta que vence primeiro, com **Já paguei** ou **Pagar fatura** ali mesmo. Fatura, limite e metas passam para o lado.
- **Limites:** a página mostra quanto ainda está livre no mês, somando todos.
- **Menu do +:** reúne tudo o que dá para lançar, agora com **Pagar fatura**. O + fica ao lado da barra, e segurar nele continua abrindo uma despesa direto.
- **Lançamentos:** os dias ficam em um painel só, e o resumo do mês mostra o que falta receber e pagar.
- **Despesa e receita:** o valor fica em destaque, e parcelas, fatura, estorno, repetição e anotações foram para **Mais opções**.
- **Meu dinheiro:** cada bloco já mostra o número que importa, sem precisar abrir.
- **Metas mês a mês** ([METAS.md](docs/recursos/METAS.md)): a tela de Metas abre com o que falta guardar no mês. Toque em **Guardar** e o valor sai da conta e vai para a meta; toque de novo para desfazer. Se não couber no que sobra depois das contas, dá para guardar uma parte ou pular o mês. Quem guarda em cofrinho ou outro banco escolhe **Guardo por fora**, e o saldo não muda.
- **Simulações salvas** ([SIMULADOR.md](docs/recursos/SIMULADOR.md)): o "E se…?" pode começar com o que está livre no saldo, ser salvo para rever e virar meta. Ao rever, ele diz se o plano ainda cabe no seu mês.
- **Resumo:** começa dizendo se sobrou ou faltou, e cada categoria tem a sua cor. O "Fluxo do dinheiro" saiu.
- **O que mudou de lugar:** os atalhos do Início estão no **+**, e "Falta receber" e "Falta pagar" estão em Lançamentos. Para uma conta paga voltar a ficar pendente, abra o lançamento e use Mais opções.
- **Letra grande:** com a letra do celular bem aumentada, nomes e valores passam para a linha de baixo em vez de ficarem cortados.

## 1.23.0 — Escolher a fatura da compra no cartão (26/12/2026)

- **Escolher a fatura da compra no cartão** ([FATURA-DA-COMPRA.md](docs/recursos/FATURA-DA-COMPRA.md)): quando o banco fecha a fatura em outro dia, no meio da manhã ou lança a compra com atraso, agora dá para dizer em qual fatura a compra entra. Ao lançar no cartão, **Mais opções › Fatura** mostra a anterior, a da data e a seguinte. Em Meu dinheiro, no cartão, as setas passam de fatura em fatura e tocar numa compra deixa mover para a anterior ou a seguinte, com as parcelas seguintes junto. A data da compra não muda.

## 1.22.0 — Conta fora do Saldo atual (23/12/2026)

- **Conta fora do Saldo atual** ([SALDO-ISOLADO.md](docs/recursos/SALDO-ISOLADO.md)): ao editar uma conta em Meu dinheiro, desligue **Contar no Saldo atual** para isolar o saldo dela (reserva, investimento, vale-refeição) do Saldo atual e do Previsto do Início e do widget. A conta continua em Meu dinheiro com a marca "Fora do Saldo atual", e o Início mostra o total isolado numa faixa que leva até ela. É só um isolamento: ligar de novo volta a somar, sem mudar nenhum lançamento.

## 1.21.0 — Antecipar parcelas do cartão e fatura do Itaú lida certo (23/12/2026)

- **Antecipar parcelas do cartão** (issue #76, [ANTECIPAR.md](docs/recursos/ANTECIPAR.md)): ao abrir uma parcela de compra no cartão que ainda tem parcelas em faturas futuras, aparece **Antecipar parcelas**. Você escolhe quantas antecipar (sempre as últimas, como no app do banco) e, se quiser, informa o desconto recebido. As parcelas ficam marcadas como antecipadas e o desconto entra como estorno no mesmo cartão e categoria. Com **Pagar agora com o saldo da conta**, o valor sai da conta na hora e o limite do cartão volta (como no Nubank); desligado, ele fica na fatura aberta (como no Itaú, Inter e Banco do Brasil). O Finan+ lembra a última escolha em cada cartão.
- **Acesso pela rede com a correção da fatura:** a cópia do Finan+ web que o celular serve no navegador de outro aparelho agora tem a mesma correção da leitura de fatura com código sem valor.
- **Fatura com código sem valor lida errado:** em faturas de cartão como a do Itaú, a linha digitável vem sem valor e sem vencimento (termina em `00000000000000`). O Finan+ seguia procurando outro código nos números grudados ao lado (o "341-7" do banco) e, por acaso, aceitava um trecho que virava um valor de milhões com vencimento em 2018. Agora uma linha digitável válida sem valor é aceita como está, e o valor e o vencimento vêm do texto da fatura ("Total desta fatura", "Vencimento"). O código de barras de 44 números só vale quando aparece sozinho.
- **Título de Lançamentos numa linha só:** com a lupa da busca e o seletor de lista e calendário ao lado, em telas mais estreitas o "s" final de **Lançamentos** descia para a linha de baixo. Agora o título fica sempre numa linha e, se faltar espaço, a letra diminui um pouco.

## 1.20.0 — Temas pastel e Lançamentos em pílula (14/12/2026)

- **Temas pastel:** Gruvbox, Gruvbox OLED, Tokyo Night e Nord saíram. No lugar entraram quatro temas pastel, cada um em versão clara e OLED: **Lavanda**, **Sálvia**, **Pêssego** e **Céu e manteiga**. No claro, o topo do Início fica num tom suave com texto escuro, os cartões de "Falta receber" e "Falta pagar" ganham verde e rosa suaves, e o + da barra fica em pastel. No OLED, o fundo é preto puro, os cartões ficam num escuro tingido com a cor do tema e o pastel vira o destaque. Claro, OLED Cinza e Sistema continuam iguais. Quem usava um dos temas que saíram passa para OLED Cinza, inclusive ao restaurar um backup antigo.
- **Lançamentos em pílula, nas cores do tema:** busca, lista e calendário viraram pílulas ao lado do título; o mês fica numa pílula larga com as setas dentro, e o filtro virou a pílula **Filtros**. A opção ativa usa a cor do tema: antes, o seletor de lista e calendário tinha um azul fixo, que aparecia até nos temas pastel. Vale também para o período em Resumo.
- **Acesso pela rede com o Finan+ web 1.9.0** ([ACESSO-PELA-REDE.md](docs/recursos/ACESSO-PELA-REDE.md)): a página que o celular abre no navegador de outro aparelho passa da 1.8.0 para a 1.9.0, com o mesmo visual novo da 1.19, criar categoria sem perder o lançamento, Ajustes com animação e a doação por Pix como item próprio.

## 1.19.0 — Visual novo, criar categoria no lançamento e Ajustes com animação (13/12/2026)

- **Visual novo** ([REDESENHO.md](docs/design/REDESENHO.md)): o app ficou mais claro e fácil de usar, sem mudar nenhuma função, nome ou caminho. Cartões com cantos mais arredondados, botões e filtros em pílula, e a barra inferior flutuante com o + no centro.
- **Início redesenhado:** o topo ganhou um cartão de vidro na cor de ação com o **Saldo atual** em destaque, o **Previsto** (com o ⓘ e a comparação com o mês anterior) e a barra de despesas sobre receitas. Logo abaixo, atalhos redondos para **Despesa**, **Receita**, **Transferir** e **Ler boleto**, as mesmas telas do menu do +.
- **Tela de despesa e receita:** **Despesa | Receita** em pílula, com seta vermelha para baixo e verde para cima; as categorias mais usadas viraram quadradinhos com ícone e nome.
- **Ajustes abre com animação:** tocar na engrenagem do Início abre Ajustes como um círculo que cresce a partir dela; ao voltar, o círculo encolhe até a engrenagem.
- **Deslize entre abas para em Resumo:** deslizar para o lado passava de Resumo e abria Ajustes, como se ainda houvesse uma aba ali. Agora o deslize fica nas 4 abas da barra; Ajustes abre só pela engrenagem do Início.
- **Criar categoria sem perder o lançamento:** na lista de categorias da tela de despesa e receita, ao buscar um nome que não existe aparece **Criar categoria “nome”**; o botão **Nova categoria**, no topo da lista, leva direto ao campo do nome, e uma dica embaixo das categorias avisa que dá para criar por ali. A categoria é criada ali mesmo, já fica escolhida, e o valor, a data e o resto do que você preencheu continuam. Antes, era preciso ir em Gerenciar categorias, e o formulário se perdia.
- **Apoiar o Finan+ mais à vista** ([DOACAO.md](docs/DOACAO.md)): a doação por Pix saiu de dentro de *Sobre* e virou um item próprio em *Ajustes › Aplicativo*, logo abaixo de **Atualizações**, com o ícone de mão com coração. A tela é a mesma (**Copiar Pix copia e cola** e **Copiar chave Pix**), e continua sem lembretes nem pedidos em outras telas.

## 1.18.0 — Anotações, atalhos no ícone, atualização sem travar e doação por Pix (12/12/2026)

- **Atalhos no ícone do app** ([ATALHOS.md](docs/recursos/ATALHOS.md)): segurar o ícone do Finan+ na tela inicial ou na gaveta de apps mostra **Nova despesa**, **Nova receita**, **Transferência entre contas** e **Ler boleto ou fatura**. Cada atalho abre a tela direto; com PIN ou digital ligados, o app pede o desbloqueio antes. Os atalhos também podem ser arrastados para a tela inicial como ícones próprios (no launcher que permitir).
- **Baixar a atualização sem travar** ([ATUALIZACOES.md](docs/recursos/ATUALIZACOES.md)): o botão **Baixar** do aviso de versão nova agora usa o gerenciador de downloads do Android, com o progresso nas notificações. Quando termina, tocar na notificação abre o instalador. Antes, o download abria no navegador, e alguns (como o Brave) ficavam parados em "Fazendo o download…" mesmo com o arquivo completo.
- **Apoiar o Finan+** ([DOACAO.md](docs/DOACAO.md)): em *Ajustes › Aplicativo › Sobre*, uma seção discreta para doar por Pix, de qualquer valor, com **Copiar Pix copia e cola** e **Copiar chave Pix**. O código é montado no próprio app, sem internet, com chave aleatória. Sem lembretes nem pedidos em outras telas.
- **Acesso pela rede com o Finan+ web 1.8.0** ([ACESSO-PELA-REDE.md](docs/recursos/ACESSO-PELA-REDE.md)): a página que o celular abre no navegador de outro aparelho estava na versão 1.5.0 do web. Agora é a 1.8.0, com estorno no cartão, anotações nos lançamentos, a barra com o + no centro, recursos opcionais e doação por Pix. O GitHub Actions passa a avisar quando essa cópia ficar mais velha que o web publicado.
- **Anotações nos lançamentos** ([ANOTACOES.md](docs/recursos/ANOTACOES.md)): a tela de despesa e receita ganhou o campo **Anotações (opcional)**, para observações de várias linhas além da descrição, como no Finan+ web. A primeira linha aparece na lista, a busca procura nas anotações, o CSV ganhou a coluna `anotacoes`, e o backup e o Acesso pela rede levam o campo `note`, o mesmo do web (antes o app descartava as anotações criadas lá).

## 1.17.0 — Avisos de vencimento sob medida (12/12/2026)

- **Sobre mais curto:** o texto de *Ajustes › Aplicativo › Sobre* foi enxugado para o essencial (o que o app faz, privacidade e quem desenvolve). Saíram a lista de temas, detalhes técnicos e recursos que já têm tela própria em Ajustes.
- **Fundo sem pontinhos:** a grade pontilhada do fundo saiu, em todos os temas. Os brilhos suaves do fundo continuam iguais.
- **Escolher os avisos de vencimento** ([NOTIFICACOES.md](docs/recursos/NOTIFICACOES.md)): em *Ajustes › Notificações e widget*, dá para escolher o que avisar (contas a pagar, atrasadas, valores a receber, faturas do cartão), com quanta antecedência (no dia, ou de 1 a 7 dias antes) e em quais dias da semana. Fora dos dias escolhidos, o app ainda avisa o que vence no próprio dia (dá para desligar). O padrão continua igual ao aviso de antes.

## 1.16.0 — Recursos opcionais e busca de atualizações (12/12/2026)

- **Recursos opcionais** ([RECURSOS.md](docs/recursos/RECURSOS.md)): em *Ajustes › Personalização › Recursos do app*, dá para ocultar o que não usa: Metas, Limites, Recorrências, Dívidas, Cartões de crédito, Despesas compartilhadas, Assistente, Calendário, Simulador e Acesso pela rede. Ocultar só tira da tela: nada é apagado e as contas continuam iguais. Ocultar um recurso com dados pede confirmação e explica o que continua valendo. O card do Assistente ganhou "Ocultar do app" (com Desfazer), e o fim de Meu dinheiro tem o atalho "Escolher o que aparece no app". A escolha vai no backup.
- **Busca de atualizações no GitHub** ([ATUALIZACOES.md](docs/recursos/ATUALIZACOES.md)): nova opção em *Ajustes › Aplicativo › Atualizações*, **desligada por padrão**. Ligada, o app consulta uma vez por dia, ao abrir, a última versão publicada no GitHub e avisa no Início quando houver uma nova, com **Baixar** (abre o APK no navegador), **Novidades** e **Agora não**. Também dá para **Verificar agora**. Nada é baixado nem instalado sozinho, e nenhum dado do usuário é enviado. Uma única vez, o Início lembra que dá para ligar a busca (não aparece para quem instalou pelo F-Droid ou por outra loja que já atualiza o app).

## 1.15.0 — Navegação com o + no centro (11/12/2026)

- **Navegação com o + no centro** ([NAVEGACAO.md](docs/recursos/NAVEGACAO.md)): a barra inferior passa a ter Início, Lançamentos, o **+** no centro, Meu dinheiro e Resumo. Ajustes vai para a engrenagem no topo do Início. Tocar no + abre o menu de movimentações (agora com Estorno no cartão e Ler boleto ou fatura); segurar abre direto uma despesa nova. Ao rolar uma lista para baixo, a barra recolhe numa pílula com a aba atual, o + e "voltar ao topo", e volta inteira ao rolar para cima. O + deixa de flutuar por cima da lista, e toda aba tem o mesmo respiro no fim, para o último item nunca ficar atrás da barra.

## 1.14.0 — Estorno no cartão (10/12/2026)

- **Estorno no cartão** ([#39](https://github.com/finanplus-web/finan_plus_android/issues/39)): novo botão "Lançar estorno neste cartão" no detalhe do cartão e interruptor "Estorno no cartão" na nova despesa (com o cartão em "Pagar com"). O valor devolvido abate a fatura do mês em que aconteceu (o que sobrar passa para a fatura seguinte), volta para o limite e abate o gasto da categoria no Resumo, nos limites, nos relatórios e no assistente. O saldo das contas não muda. Na lista aparece como "Estorno no cartão", com "+" em verde. Backup e CSV preservam o estorno; no acesso pela rede ele continua só no celular. Detalhes em [ESTORNOS.md](docs/recursos/ESTORNOS.md).
- **Correção — categoria de despesa que "não salvava":** criar ou renomear uma categoria de despesa com nome de dívida ("Empréstimo", "Financiamento", "Dívida") ou de forma de pagamento ("Cartão", "Cartão de crédito", "Limite especial", "Cheque especial") parecia funcionar, mas a migração de categorias da 1.11.0 (`TxForm.migrate`) apagava o nome logo em seguida, sem aviso. Agora o app recusa esses nomes na hora e explica o motivo: "Use a categoria Dívidas para empréstimos e financiamentos." ou "Cartão e limite especial agora são formas de pagamento. Escolha o cartão em “Pagar com” na hora do lançamento." Categorias de receita não mudam (não passam pela migração). Regra em `Ops.reservedCategoryName`, teste em `CoreTest.reservedExpenseCategoryNamesAreBlockedWithMessage`.

## 1.13.0 — Transferência entre contas (11/11/2026)

- **Transferência entre contas:** nova opção "Transferir entre contas" no botão + e em Meu dinheiro › Contas e cartões. O valor sai de uma conta e entra na outra no mesmo dia, sem contar como receita ou despesa (fica fora do Resumo, dos limites, dos relatórios e do assistente). Na lista aparecem os dois lados em cor neutra ("Enviada para…" e "Recebida de…"); editar ou excluir um lado mexe nos dois. Backup, CSV e acesso pela rede preservam a transferência. Detalhes em [TRANSFERENCIAS.md](docs/recursos/TRANSFERENCIAS.md).

## 1.12.0 — Ícones Phosphor e Finan+ web 1.5.0 no Acesso pela rede (11/11/2026)

- **Ícones Phosphor:** todos os ícones do app trocados de Material Symbols para Phosphor Icons (MIT): peso Regular nas listas e botões, Fill na aba ativa da barra inferior e no Assistente, Duotone nos ícones dentro de quadrados (categorias, Meu dinheiro, Ajustes). A aba Meu dinheiro ganhou a versão preenchida da carteira quando está ativa. Só o desenho mudou: telas, textos e cálculos são os mesmos. As setas de "Falta receber", "Falta pagar" e "Adicionar movimentação" ficam no círculo (`arrow-circle-up` / `arrow-circle-down`). Mapa completo em [ICONES.md](docs/design/ICONES.md).
- **Acesso pela rede com o Finan+ web 1.5.0:** a cópia do PWA dentro do app (`app/src/main/assets/lan/pwa`) foi atualizada com `tools/sync-pwa.sh` a partir do Finan+ web 1.5.0, com o mesmo visual e as mesmas regras desta versão (cálculo único, Meu dinheiro com páginas, nova tela de lançamento, reservas para meta e despesas compartilhadas). O navegador do computador passa a mostrar e editar as reservas para meta e as despesas compartilhadas.

## 1.11.0 — Redesign premium e coerente: um número, um nome, uma regra (03/11/2026)

### Redesign premium e coerente

- **Um número, um nome, uma regra:** Início, Lançamentos (lista e calendário), Resumo e widget usam o mesmo cálculo de A receber, A pagar, Reservado para metas e Previsto. A meta já guardada não é descontada duas vezes; os aportes mensais planejados que faltam no mês passam a entrar no previsto; atrasados aparecem no "A pagar".
- **Meu dinheiro** com resumo no topo, alerta de meta fora do prazo e telas próprias para Contas e cartões, Dívidas (nova), Limites, Metas e Categorias.
- **Nova despesa** com categorias e data em chips, "Mais opções" recolhido com resumo e aviso com "Desfazer" ao salvar.
- **Categorias** em tela própria (arrastar para ordenar, deslizar para arquivar). Cartão de Crédito e Limite Especial deixam de ser categorias; Empréstimo vira Dívidas.
- **Ajustes** agrupado, com cada item abrindo a sua tela; **Despesa compartilhada** e **E se…?** redesenhados.
- Plurais corretos, sinal de menos tipográfico, ícones distintos por conceito e cores próprias para metas (âmbar) e cartão (lilás). Detalhes em [REDESIGN-COERENCIA.md](docs/design/REDESIGN-COERENCIA.md).

## 1.10.0 — Início, Resumo, Meu dinheiro e tela de lançamento redesenhados (03/11/2026)

### Início

- **Cartão do saldo mais simples:** "Saldo atual" e, abaixo de um divisor, "Previsto em 30/11" com o chip "vs. outubro". O cartão interno do previsto e a linha fixa "Hoje … a receber − … a pagar" saíram. A conta agora fica no botão "info", ao lado do previsto. O slogan saiu do Início e continua na tela de boas-vindas.
- **"Falta receber" e "Falta pagar":** mostram "Próximo: R$ X em dd/MM" e "N contas até dd/MM". A barra de recebido só aparece quando algo já entrou. Tocar no cartão abre Lançamentos já filtrado.
- **Assistente logo abaixo, com um aviso só:** se o saldo de hoje não cobre as contas do próximo dia com vencimentos, o aviso diz quanto faltaria e se algum recebimento cai até lá. Sem risco, mostra a frase mais útil do resumo sem repetir os cartões.
- **Próximos vencimentos num cartão só:** agrupados por data, com divisórias, linha inteira clicável e "Ver todos". Contas do mês seguinte aparecem em cor neutra.
- **Ícones por tipo (Início e Lançamentos):** despesa em vermelho, receita em verde, meta na cor primária e itens do mês seguinte em cor neutra. Os ícones de letra viraram ícones de categoria.
- Nenhum cálculo mudou. Detalhes e testes (`HomeAdviceTest`, `InicioVisualTest`) em [INICIO.md](docs/recursos/INICIO.md).

### Resumo

- **Frase fixa virou botão "info":** explica o que entra no resumo. Novo selo "Mês em andamento · dia X de Y" ou "Mês encerrado".
- **Resultado com o previsto:** "Resultado até agora" em destaque (verde ou vermelho), "Saldo previsto em dd/MM" ao lado (o mesmo cálculo do Início) e "Guardado em metas" com a legenda "Não entra nas despesas".
- **Receitas e Despesas:** a comparação "+R$ X vs. mês anterior" só aparece se o mês anterior tiver dados. Sem recebimento, mostra a próxima entrada. Com compras no cartão, "Inclui R$ X no cartão · fatura em dd/MM".
- **Fluxo do dinheiro:** "Entrou" e "Saiu ou foi para o cartão". A barra de saída divide Despesas e Guardado em metas, com percentuais que somam 100%.
- **Despesas por categoria:** até 5 categorias com ícone e "Outras" que abre a lista completa. O cartão virou subtítulo, e compra sem categoria vai para "Sem categoria".
- **Evolução:** só meses com lançamentos, valor sobre cada barra, toque abre o detalhe do mês, verde escuro e vermelho claro, e "até dia X" no mês em andamento.
- Nenhum cálculo mudou. Detalhes, decisões em aberto e testes em [RESUMO.md](docs/recursos/RESUMO.md).

### Nova tela de lançamento

- **Tela cheia para Receita e Despesa:** seletor em duas metades com a cor do tipo, valor grande com formatação pt-BR enquanto digita e erro discreto para valor zero.
- **Campos num cartão só:** Categoria, Pagar com (contas e cartões) ou Receber em, e Data com o seletor nativo.
- **Gaveta de categorias:** busca, "Usadas recentemente" e grade de 3 colunas com ícones. "Cartão de Crédito" saiu da lista; lançamentos antigos com ela aparecem como "Outros", sem mudar o dado.
- **Descrição com sugestões** das mais usadas e botão Salvar fixo no rodapé com snackbar "Despesa salva"/"Receita salva".
- Nenhum cálculo nem dado salvo mudou. Detalhes e decisões em [LANCAMENTO.md](docs/recursos/LANCAMENTO.md).

### Meu dinheiro

- **Visão geral em três colunas:** Na conta, Em metas e Faturas abertas. Saiu o subtítulo e o "1 conta(s) · 3 cartão(ões)".
- **Contas e cartões em linhas e cards tocáveis**, com "+ Conta" e "+ Cartão". A conta mostra "+ R$ X guardados em metas" quando houver reserva.
- **Fatura dentro do cartão:** vencimento ("· daqui a N dias" com 15 dias ou menos), barra de uso do limite com faixas de alerta, "Pagar fatura" em destaque só no que vence primeiro. Tocar abre o detalhe do cartão.
- **Planejamento:** Metas e Limites mensais num card só.
- **Contas e Cartões recolhíveis**, com resumo, alertas visíveis e estado salvo.
- Nenhum cálculo mudou. Detalhes e a investigação das diferenças entre telas em [MEU-DINHEIRO.md](docs/recursos/MEU-DINHEIRO.md).

## 1.9.0 — Despesa compartilhada como imagem, metas como "guardado" em Lançamentos e busca recolhível (02/11/2026)

`versionCode 18`.

### Lançamentos

- **Reservas para meta como "guardado":** na lista, a reserva aparece sem o sinal "−", na cor primária do tema, e sai do total do dia. Se o dia tem reservas, aparece embaixo do total a linha "R$ X em metas". O calendário segue a mesma regra. A retirada da meta aparece em verde, porque o dinheiro volta para a conta. Só apresentação: saldos, previsto, "falta pagar", Receitas/Despesas e Resumo não mudaram.
- **Busca recolhível:** o campo fixo virou um botão de lupa no cabeçalho. O campo abre com foco e teclado, o "X" limpa e recolhe, e o Voltar só recolhe. Com texto buscado, a lupa fica destacada. Sem resultado, aparece "Nenhum lançamento encontrado".
- Detalhes e testes (`DayTotalTest`, `LancamentosVisualTest`) em [LANCAMENTOS-METAS-E-BUSCA.md](docs/recursos/LANCAMENTOS-METAS-E-BUSCA.md).

### Também nesta versão

- **Despesas compartilhadas › Compartilhar como imagem:** gera uma imagem bonita, na identidade do Finan+ (ícone e nome do app, fundo azul-claro com brilhos suaves, cartão com o total, quem pagou, recebido, pendente e quem deve e quanto), pronta para mandar no WhatsApp, Telegram ou e-mail. No rodapé, "Feito com Finan+" e o endereço do site. O PDF continua disponível ("Baixar PDF" e "PDF pelo WhatsApp").
- **Meu dinheiro mais limpo:** as seções viram itens recolhíveis, como em Ajustes. Contas e cartões, Limites mensais, Metas e Categorias abrem e fecham com um toque (seta ao lado), e fechadas mostram um resumo: quantas contas e o saldo, limites estourados, quanto está guardado nas metas. Despesas compartilhadas e Simular meu dinheiro viram atalhos com seta, que abrem a tela deles. Contas e cartões começa aberta.
- **Saldo acumulado no Resumo e no relatório em PDF:** com **Ajustes › Lançamentos › Acumular saldo entre os meses** ligada, o Resumo mostra o **saldo acumulado** do período e quanto veio dos meses anteriores. O PDF ganha os cartões **Saldo anterior** e **Saldo acumulado**, e a tabela mensal uma coluna **Acumulado**, com o saldo de cada mês levado para o seguinte. Desligada, nada muda. Testes em `AccumulatedReportTest`.
- **Início:** com mais de um vencimento, os cartões de **Próximos vencimentos** ficavam colados um no outro. Agora têm espaço entre eles.

**English:** in Transactions, goal reserves now show as *saved* (no minus sign, primary color, kept out of the daily total, with an "in goals" line) and search is a collapsible button in the header. Also a cleaner *My money* tab, with collapsible sections like in Settings. Shared expenses can now be shared as a branded image (Finan+ icon, total, who paid and who owes what). With *carry the balance over between months* turned on, the Summary and the PDF report now show the balance brought forward from previous months and the accumulated balance (including a per-month column in the PDF). Also fixes the spacing between the cards in *Upcoming bills* on the Home screen.

## 1.8.0 — Despesas compartilhadas, saldo acumulado e efeito vidro (02/11/2026)

Mescla do trabalho feito no repositório de desenvolvimento ([finan_plus_android_desenvolvimento](https://github.com/juscelino25bezerra-art/finan_plus_android_desenvolvimento), PRs #21 a #25). `versionCode 17`.

### Destaques

- **Despesas compartilhadas:** divida uma conta com amigos ou família, veja quem deve a quem, registre pagamentos parciais e envie o comprovante em PDF pelo WhatsApp.
- **Saldo acumulado entre os meses (opcional):** em Lançamentos, cada mês pode mostrar o saldo que vem dos meses anteriores.
- **Efeito vidro (opcional):** cartões translúcidos sobre brilhos suaves, em todas as telas e todos os temas.

### Highlights (English)

- **Shared expenses:** split a bill with friends or family, see who owes whom, record partial payments and send a PDF statement via WhatsApp.
- **Carry the balance over between months (optional):** in Transactions, each month can show the balance coming from previous months.
- **Glass effect (optional):** translucent cards over soft glows, on every screen and every theme.
- Plus an updated welcome tour and a fix for the List/Calendar switch. The app interface is in Brazilian Portuguese.

### Despesas compartilhadas

- **Novo módulo** em **Meu dinheiro › Despesas compartilhadas** e no botão **+ › Despesa compartilhada**: nome, valor total, data, quem pagou, participantes pelo nome, observação e nota fiscal ou comprovante anexado (foto ou PDF, criptografado e só no aparelho).
- **Divisão igual ou pelo valor de cada um**, com o cálculo de quanto cada pessoa deve devolver a quem pagou. O formulário mostra a parte de cada um, ou quanto falta para as partes somarem o total.
- **Acompanhamento:** total, recebido e pendente, situação de cada pessoa e pagamentos **totais ou parciais**, com data. Também dá para quitar com um toque ou excluir um pagamento.
- **Histórico** com busca, situação, período e participante.
- **Comprovante em PDF** para baixar ou **enviar pelo WhatsApp**.
- **Backup:** campo novo `shared`, que só aparece quando há despesas. O Acesso pela rede preserva as despesas quando o Finan+ web grava sem o campo.
- Não mexe no saldo, nos lançamentos nem nos relatórios. Detalhes e testes (`SharedTest`) em [DESPESAS-COMPARTILHADAS.md](docs/recursos/DESPESAS-COMPARTILHADAS.md).

### Acumular saldo entre os meses

- **Ajustes › Lançamentos › Acumular saldo entre os meses** (desligada por padrão; fica só neste aparelho, fora do backup). Ligada, a coluna **Saldo** do resumo em Lançamentos mostra o saldo das contas **ao fim do período**, somando o saldo inicial e o que sobrou dos meses anteriores, e o **previsto** soma as pendências, faturas e recorrências até lá. Receitas e despesas continuam sendo só as do período.
- Desligada, tudo fica como antes: cada mês mostra só o que entrou e saiu nele (visão isolada).
- Com filtro de tipo, situação ou busca, o saldo volta a ser só o do período (um aviso explica). Testes em `AccumulatedBalanceTest`.

### Efeito vidro (opcional)

- **Ajustes › Aparência › Efeito vidro** (desligado por padrão; fica só neste aparelho, fora do backup). Ligado, os cartões de todas as telas ficam mais translúcidos, com uma borda clara em cima, sobre um fundo com brilhos suaves nas cores do tema. A barra inferior e a faixa da barra de status deixam os brilhos continuarem até as bordas.
- Vale para **todos os temas**, sem excesso: nos escuros os brilhos e a translucidez são menores, para o texto continuar legível; nos temas OLED (preto puro) os brilhos ficam quase apagados.
- Desligado, o visual é exatamente o de antes. Nenhuma biblioteca nova.

### Boas-vindas

- A apresentação mostra as novidades: **saldo acumulado entre os meses** (página inicial), **despesas compartilhadas** (Planejamento) e o **efeito vidro** (página Privacidade). Quem já usa o app pode rever em Ajustes › Sobre › Ver apresentação.

### Correções

- **Lançamentos:** ao tocar nos botões Lista/Calendário no topo, o efeito de toque aparecia como um quadrado. Agora acompanha o formato arredondado do botão.

### Finan+ web e Linux

- As **despesas compartilhadas** são só do Android por enquanto. O Finan+ web e o Finan+ para Linux ignoram o campo `shared` ao restaurar um backup; se o backup for salvo de novo por eles, as despesas compartilhadas não vão junto. Restaure no Android a partir de um backup feito no próprio Android.
- O **saldo acumulado** e o **efeito vidro** são opções do aparelho e não entram no backup.

## 1.7.0 — Reserva para metas, backup automático e boas-vindas (25/10/2026)

Mescla do trabalho feito no repositório de desenvolvimento ([finan_plus_android_desenvolvimento](https://github.com/juscelino25bezerra-art/finan_plus_android_desenvolvimento), PRs #11 a #20, sem o Radar, que continua em teste). `versionCode 16`.

### Reserva para metas

- **Guardar numa meta tira o dinheiro da conta:** ao guardar, o Finan+ cria o lançamento **"Meta › nome da meta"** (categoria **Metas**), que sai do saldo da conta escolhida e aparece em Lançamentos e no calendário. Ao retirar, **"Retirada da meta › nome"** devolve o valor. A opção **Tirar da conta** vem ligada; desligada, fica como antes (só o valor da meta muda).
- **Não é despesa:** como o pagamento de fatura, a reserva fica fora das despesas, dos limites, do % economizado e do assistente. O **Resumo** mostra **Guardado em metas** e, no fluxo do dinheiro, "Para onde foi › Metas".
- **Excluir** o lançamento desfaz o valor na meta; **excluir a meta** devolve à conta o que saiu dela pelo Finan+.
- **Backup:** campo novo `goalId` nos lançamentos. Detalhes, regras e testes em [METAS.md](docs/recursos/METAS.md).

### Backup automático

- **Ajustes › Dados › Backup automático:** uma cópia por dia, criptografada com senha (AES-256-GCM, PBKDF2), numa pasta escolhida (celular, cartão SD, Google Drive, Syncthing, Nextcloud). Guarda as últimas 7 a 60 cópias, mostra a última cópia e avisa se falhar.
- **Restaurar** abre também essas cópias (pede a senha). Formato e regras em [BACKUP-AUTOMATICO.md](docs/recursos/BACKUP-AUTOMATICO.md).

### Boas-vindas

- **Apresentação na primeira abertura:** 4 páginas no estilo do app (o que o Finan+ faz, contas e cartões, planejamento, privacidade e backup), com **Pular**, **Continuar**, **Começar** e **Já tenho um backup** (abre Ajustes para restaurar). Quem já tem lançamentos não vê; dá para rever em **Ajustes › Sobre › Ver apresentação**. Só no Android.

### Interface

- **Botão +** fica mais discreto enquanto a tela rola em Início e Lançamentos, e o saldo do Início ficou mais direto (a comparação com o mês anterior só aparece quando há histórico).
- **Meu dinheiro** mais compacto: saldos na mesma linha da conta, cartões menores e o simulador como ação secundária.
- **Lançamentos:** a troca entre Lista e Calendário virou um seletor de ícones ao lado do título (com nome para leitores de tela), e os filtros ficaram mais compactos.

### Acesso pela rede e reservas para meta

- O Finan+ web embutido (que o navegador usa no acesso pela rede) ainda não conhece o campo `goalId`. Ao gravar pelo navegador, o celular **restaura as reservas para meta** a partir dos próprios dados, em vez de gravá-las como despesas comuns.
- Pelo navegador **não dá para alterar ou excluir** uma reserva para meta, nem excluir uma meta que tenha dinheiro guardado pelo Finan+: o celular recusa e avisa, sem gravar nada. Essas ações continuam no celular. Código em `core/RemoteSave.kt`, testes em `RemoteSaveTest` e `LanRemoteTest`.
- **Paridade:** o Finan+ web e o Finan+ para Linux ainda mostram as reservas de um backup do Android como despesas da categoria "Metas" (ver [METAS.md](docs/recursos/METAS.md)).

## 1.6.0 — Visual renovado, nova aba Meu dinheiro e datas reais de pagamento (17/10/2026)

Mescla do trabalho feito no repositório de desenvolvimento ([finan_plus_android_desenvolvimento](https://github.com/juscelino25bezerra-art/finan_plus_android_desenvolvimento), PRs #1 a #10). `versionCode 15`. Notas de design em [docs/REDESIGN-UXUI.md](docs/design/REDESIGN-UXUI.md).

### Para quem usa

- **Navegação nova:** a barra inferior tem Início, Lançamentos, **Meu dinheiro** (nova), **Resumo** (antes Relatórios) e Ajustes. O botão **+** saiu do meio da barra: agora é um botão redondo no canto, só em Início e Lançamentos, e abre **Despesa**, **Receita** ou **Nova recorrência**.
- **Meu dinheiro:** contas e cartões (com fatura e "Pagar fatura"), metas, limites mensais e categorias, que saíram de Ajustes. A lista de categorias começa minimizada. Quando uma parte está vazia, ela explica o que fazer e oferece um atalho.
- **Ajustes** reorganizado em grupos (Personalização, Planejamento e automação, Privacidade e segurança, Dados, Aplicativo), sem remover opções.
- **Formulário de lançamento:** valor em destaque; categoria, data e descrição logo abaixo; conta, situação, parcelas e repetição em **Mais opções**. A **descrição é opcional**: em branco, o lançamento usa o nome da categoria.
- **Pendente ou realizado:** lançamento novo só vem como pago/recebido se a data for hoje; nas outras datas começa pendente (dá para trocar). Ao confirmar um lançamento pendente, a data passa a ser a do dia da confirmação e a **data prevista** original fica guardada ("previsto 10/10"); se voltar para pendente, a data prevista é restaurada.
- **Confirmar pagamento** pede confirmação e mostra **Desfazer** logo depois. A situação aparece por escrito (Paga, A pagar, Vencida · a pagar, No cartão, Prevista · recorrência).
- **Início:** os próximos 3 vencimentos (contas e faturas) e o saldo previsto explicado.
- **Resumo:** visualização do **fluxo do dinheiro** (quanto entrou, saiu e sobrou) e frases mais diretas ("sobraram R$ X" / "gastou R$ X a mais").
- Fundo pontilhado discreto que acompanha o tema; mais contraste no vermelho dos temas Gruvbox (de 3,8:1 para 5,4:1).

### Dados e segurança

- **Valores exatos:** números do backup e do acesso pela rede são lidos como texto e convertidos direto para centavos, sem passar por número de ponto flutuante (antes, valores com muitas casas podiam perder centavos).
- **Teto de segurança:** a soma de todos os valores não pode passar do maior inteiro exato do Finan+ web; salvar, restaurar e gerar recorrências recusam o que passaria disso.
- **Limites de tamanho no backup externo:** 50.000 lançamentos, 100 contas, 100 cartões, 1.000 recorrências, 1.000 metas e 500 categorias por tipo. O app também não deixa **criar** além desses números, para que todo backup gerado por ele possa ser restaurado. Os dados que o app já tem salvos nunca passam por esses limites: quem já tinha mais itens continua abrindo e editando tudo normalmente.
- O backup ganhou o campo opcional `scheduledDate` (data prevista). Versões anteriores ignoram o campo sem erro.
- **Acesso pela rede com o Finan+ web 1.4.0:** a cópia do PWA dentro do app (`app/src/main/assets/lan/pwa`) foi atualizada com `tools/sync-pwa.sh` a partir do Finan+ web 1.4.0 ([PR #19 do finan_plus](https://github.com/finanplus-web/finan_plus/pull/19)), com o mesmo visual desta versão e que preserva a data prevista. A cópia anterior descartava esse campo, e salvar pelo navegador apagaria as datas previstas do celular.
- **Acesso pela rede e limites:** salvar pelo navegador não passa mais pelos limites de quantidade do backup externo; como no app, só é recusado o que **cria** itens além dos limites (quem já tinha mais itens continua editando).
- Mensagens que mandavam ir em Ajustes para cadastrar cartão e limites agora apontam para **Meu dinheiro**.

| Arquivo | Mudança |
|---|---|
| `core/Json.kt`, `core/Money.kt`, `core/Backup.kt`, `lan/LanApi.kt` | Números preservados como texto (`Json.NumberToken`), centavos sem ponto flutuante, limites do backup externo, `scheduledDate` |
| `core/Model.kt` | `Tx.scheduledDate`, `AppState.hasSafeMoneyTotals()`, `AppState.Limits` e `growthError()` |
| `core/Ops.kt`, `core/Finance.kt` | Data efetiva/prevista ao confirmar, pendente por padrão fora de hoje, descrição opcional, limites na criação, `upcomingDues()` |
| `data/Repo.kt` | Os dados do próprio app abrem sem limite de quantidade |
| `lan/LanApi.kt`, `assets/lan/pwa/` | Acesso pela rede: limite só para crescimento; PWA 1.4.0 embutido |
| `ui/Root.kt`, `ui/screens/*` | Nova navegação, aba `AccountsScreen`, escolha Despesa/Receita/Recorrência, formulário, Resumo, Ajustes |
| `ui/theme/Theme.kt` | Cores de apoio (sucesso, perigo, aviso), espaçamentos e vermelho Gruvbox mais legível |
| Testes | `SettlementDateTest`, `LimitsTest` e novos casos em `RegressionTest` |

## 1.5.2 — Licenças de terceiros e atualização de segurança (13/10/2026)

- **Avisos de terceiros no app:** *Ajustes › Sobre* ganhou "Componentes de terceiros" e o botão **Ver avisos de terceiros**, com os avisos de copyright e as licenças de todas as bibliotecas que vão dentro do app (AndroidX, Kotlin, PdfBox-Android, Bouncy Castle, Protocol Buffers, fontes e dados usados na leitura de PDF, ícones Material Symbols). Funciona sem internet. Lista completa em [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
- **Segurança:** Bouncy Castle atualizado da 1.72 para a 1.83 (biblioteca de criptografia que acompanha a leitura de PDF), com as correções de segurança publicadas desde então.
- **Sobre:** a lista de temas agora mostra os temas atuais.
- **Por dentro:** auditoria de licenças e SBOM a cada pull request, Actions do GitHub fixadas por versão exata e testes automáticos da tela de licenças e da leitura de faturas em PDF com senha. Detalhes em [docs/OPEN_SOURCE_COMPLIANCE_AUDIT.md](docs/OPEN_SOURCE_COMPLIANCE_AUDIT.md).

## 1.5.1 — Ajustes na leitura de faturas (13/10/2026)

- **Ler fatura ou boleto, ajustes na tela de conferência:** quando o valor e o vencimento vêm do mesmo código do boleto, o trecho aparece uma vez só ("Valor e vencimento do código do boleto"); a categoria começa em **Outros** (ou Moradia para conta de consumo, ou a sugerida pelo assistente) em vez de Alimentação; na fatura de cartão sem nenhuma compra lançada, o aviso diz "Nenhuma compra deste cartão lançada nesta fatura no Finan+" em vez de "Faltam R$ X em compras".

## 1.5.0 — Ler fatura ou boleto, temas Gruvbox e Início renovado (13/10/2026)

- **Ler fatura ou boleto:** valor e vencimento de uma fatura em PDF (inclusive com senha), da linha digitável do boleto ou do Pix copia e cola, tudo no aparelho. Também por *Compartilhar › Finan+*.
- **Temas Gruvbox e Gruvbox OLED** no lugar do Material You (quem usava passa para Claro).
- **Tela Início renovada.**
- `versionCode 12`. Detalhes de cada parte abaixo.

### Ler fatura ou boleto

Novo: o Finan+ lê o **valor** e o **vencimento** de uma fatura em PDF, de uma **linha digitável de boleto** ou de um **Pix copia e cola**, e preenche o lançamento para você conferir. Tudo no aparelho, sem internet e sem permissão nova. Detalhes em [FATURAS.md](docs/recursos/FATURAS.md). O mesmo foi feito no Finan+ web (PWA) e no Linux.

- **Onde:** Novo lançamento (despesa) › **Ler fatura ou boleto**; no cartão › **Ler a fatura deste cartão (PDF)**; e **Compartilhar › Finan+** com um PDF (abre depois do desbloqueio).
- **Boleto e Pix:** a linha digitável (bancário, 47 números, e arrecadação, 48) e o Pix copia e cola têm os dígitos verificadores e o CRC conferidos; o valor e o vencimento saem do próprio código. O fator de vencimento considera a virada de 22/02/2025.
- **Texto da fatura:** rótulos como "Total desta fatura" e "Vencimento", ignorando pagamento mínimo, limite, fatura anterior e próximo vencimento. Embaixo de cada valor aparece o trecho de onde ele saiu.
- **PDF com senha:** o app pede a senha e abre o arquivo só na memória; nunca tenta adivinhar. PDF com proteção só contra cópia abre sem senha. A senha pode ser **lembrada por cartão** (desligado por padrão), cifrada por uma chave própria do Android Keystore, fora do backup e do acesso pela rede; dá para esquecer no cartão, e excluir o cartão ou "Apagar todos os dados" apagam junto.
- **Boleto ou conta** vira despesa pendente no vencimento (ou já paga). **Fatura de cartão** é comparada com a fatura calculada pelo Finan+ e a diferença pode ser lançada no cartão.
- PDF só imagem (escaneado) mostra o aviso "PDF sem texto": a leitura de imagens (OCR) fica para uma próxima etapa.
- Nova dependência: **PdfBox-Android 2.0.27.0** (Apache 2.0), do Maven Central. Em *Ajustes › Sobre* o aviso de terceiros passou a citar a biblioteca.

| Arquivo | Mudança |
|---|---|
| `core/bill/Bill.kt` | Novo: boleto, Pix, leitura do texto (`BillReader`) e comparação com a fatura do cartão (`BillMatch`) |
| `data/BillPdf.kt` | Novo: abre o PDF com o PdfBox-Android (com senha), só na memória |
| `data/BillPasswords.kt` | Novo: senhas lembradas, cifradas no Keystore |
| `ui/screens/BillImportSheet.kt` | Novo: a tela "Ler fatura ou boleto" |
| `ui/screens/Sheets.kt`, `ui/Root.kt` | Atalho no novo lançamento; no cartão, "Ler a fatura" e "Esquecer senha"; `Sheet.BillImport` |
| `MainActivity.kt`, `AndroidManifest.xml` | Receber PDF por "Compartilhar" |
| `data/Repo.kt` | "Apagar todos os dados" apaga as senhas lembradas |
| `ui/screens/SettingsScreen.kt` | Aviso de terceiros com o PdfBox-Android |
| `app/build.gradle.kts`, `gradle/libs.versions.toml`, `proguard-rules.pro` | Dependência e regra do R8 (`-dontwarn com.gemalto.jp2.**`) |
| `BillTest.kt` | 15 testes do núcleo |

### Temas Gruvbox e Gruvbox OLED no lugar do Material You

- **Novos temas:** **Gruvbox** (fundo `#282828`, cartões `#32302F`, texto creme `#EBDBB2`, destaque azul `#83A598`, verde `#B8BB26`, vermelho `#FB4934`) e **Gruvbox OLED** (as mesmas cores sobre preto puro, com cartões quase pretos e borda fina, para economizar bateria em telas OLED).
- **Material You removido.** Quem usava o tema (`materialBlue`), ou restaura um backup antigo com ele, passa para **Claro**, o mais parecido, em vez de cair em "Sistema" e poder ficar escuro de repente.
- Ordem no seletor: Sistema, Claro, Gruvbox, OLED Cinza, Gruvbox OLED, Tokyo Night, Nord.
- O mesmo foi feito no Finan+ web (PWA).

| Arquivo | Mudança |
|---|---|
| `core/Model.kt` | `ThemeId.GRUVBOX` e `GRUVBOX_OLED`; `MATERIAL_YOU` removido; `"materialBlue"` → `LIGHT` |
| `ui/theme/Theme.kt` | Paletas `Gruvbox` e `GruvboxOled`; removidos `MaterialBlue` e as cores dinâmicas (`fromScheme`) |
| `ui/screens/SettingsScreen.kt` | Amostras de cor dos novos temas no seletor |
| `CoreTest.kt` | Teste da troca de Material You para Claro |

### Novo visual da tela Início

Só aparência: os dados, os cálculos e as ações da tela são os mesmos. O mesmo visual foi aplicado ao Finan+ web (PWA).

- **Saldo atual** em destaque, com o ícone de carteira; o **saldo previsto no fim do mês** virou uma faixa logo abaixo, com ícone de gráfico.
- **Receitas** e **Despesas do mês** saíram do cartão do saldo e viraram dois cartões próprios (`FlowCard`), em verde e vermelho claros. Quando há algo pendente, mostram "a receber/a pagar" e uma barra com quanto do total do mês já entrou ou saiu ("X% recebido", "X% pago"); a porcentagem some com "Ocultar valores" e a barra fica desfocada.
- **Assistente**: título maior e cada frase numa faixa com ícone; tocar na faixa abre o assistente (o mesmo que o link de baixo).
- **Contas e cartões**: o botão "Gerenciar" ganhou o ícone de engrenagem (`SectionHead` aceita `actionIcon`).
- **Comece por aqui**: quando os dois atalhos aparecem, ficam lado a lado em cartões (`StartCard`); com um só, a linha de antes.
- **Botão +** da barra inferior: redondo e centralizado na barra.
  - Correção (12/10/2026): na primeira versão ele subia 14dp acima da barra e aparecia cortado em cima. Agora fica centralizado (sem deslocamento e sem anel), então nada passa da borda. A barra também deixou de recortar o conteúdo (`shadow(clip = false)`).
- Segunda etapa (12/10/2026), a partir do novo conceito:
  - **Ondas** ao lado do saldo atual (`BalanceWaves`, desenhadas em `Canvas`). São decoração: suaves, sem ponto, eixo ou valor, e ignoradas pelo leitor de tela.
  - **Saldo previsto no fim do mês** continua, agora com a comparação com o fim do mês anterior ("+R$ X vs. fim de setembro", verde ou vermelho). Sem lançamentos antes do mês atual, mostra "1º mês · sem comparação". O saldo do fim do mês anterior é o saldo atual menos o que foi realizado nas contas a partir do dia 1º.
  - Abaixo da faixa do previsto, a conta que leva a ele ("Hoje R$ X + R$ Y a receber − R$ Z a pagar"). Só aparece quando a soma bate exatamente com o previsto (por exemplo, não aparece com pendências de meses anteriores).
  - A comparação e a conta somem com "Ocultar valores".
  - **Receitas** e **Despesas do mês**: ícones de seta para cima (receitas) e para baixo (despesas), no lugar das setas diagonais, iguais aos de Relatórios; os cartões ganharam a seta › e, ao tocar, abrem a aba Lançamentos.
  - **Botão +**: ocupa a coluna do meio da barra, com a mesma largura das abas (`weight(1f)`), então fica sempre no centro exato.
- Novo componente `IconTile` (quadradinho arredondado com ícone) em `Components.kt`.
- Ícones novos (Material Symbols Rounded, peso 300): `ms_account_balance_wallet`, `ms_bar_chart`, `ms_south_west`, `ms_north_east`, `ms_track_changes` (`Ico.WALLET`, `FORECAST`, `INCOME`, `EXPENSE`, `LIMIT`).

| Arquivo | Mudança |
|---|---|
| `ui/screens/HomeScreen.kt` | Cartão do saldo, `FlowCard`, `StartCard`; `StatBox` removido |
| `ui/screens/Assistant.kt` | Cabeçalho e frases do cartão do assistente na Início |
| `ui/components/Components.kt` | `IconTile`; `SectionHead(actionIcon)` |
| `ui/components/AppIcon.kt` | 5 ícones novos |
| `ui/Root.kt` | Botão + redondo |
| `res/drawable/ms_*.xml` | 5 ícones novos |

## 1.4.1 — Recorrências aparecem nos próximos meses (10/10/2026)

**Problema (relatado pelo autor, 10/10/2026):** a receita fixa "Adiantamento Quinzenal" (todo dia 15) não aparecia em novembro e dezembro no calendário, enquanto uma despesa parcelada aparecia. Causa: toda recorrência (receita ou despesa) só vira lançamento quando o mês chega; as parcelas são criadas todas de uma vez, por isso pareciam "fixar".

**Agora:** nos meses que ainda não chegaram, as recorrências ativas aparecem como **Previsto** no calendário, na Lista (quando o período chega lá), nas pendências do mês e no saldo previsto ao fim do dia. Tocar num previsto abre a recorrência; mudar ou pausar a recorrência muda os previstos na hora. **Nada é gravado**: o lançamento real continua sendo criado quando o mês chega. Mês atual, Relatórios, PDF e backup não mudam. Detalhes em [RECORRENCIAS.md](docs/recursos/RECORRENCIAS.md).

| Arquivo | Mudança |
|---|---|
| `core/Projection.kt` (novo) | Ocorrências previstas das recorrências (`Projection.between`, `Tx.isProjected`) |
| `core/MonthCalendar.kt`, `core/Period.kt`, `core/Finance.kt` | Calendário, pendências do mês e `futureBalance` contam os previstos |
| `core/Ops.kt` | Previsto não alterna pago/pendente |
| `ui/Root.kt` (`TxRow`) | "Previsto · recorrência", ícone de repetir, toque abre a recorrência |
| `ui/screens/MovesScreen.kt`, `CalendarView.kt` | Lista inclui os previstos do período; nota dos totais do calendário |
| `test/.../ProjectionTest.kt` (novo) | 4 testes (93 no núcleo) |

## 1.4.0 — Simulador "E se…?", Relatórios renovados e correção das abas (10/10/2026)

> Estas mudanças eram para a 1.3.0, mas ficaram de fora dela.

Detalhes e contas em [SIMULADOR.md](docs/recursos/SIMULADOR.md).

- **E se…?** (em Relatórios): quatro perguntas — economizar por mês, quanto tempo para comprar algo, mudança na renda e antecipar uma dívida parcelada. Parte da média dos 3 meses completos anteriores (só realizados), que dá para ajustar. **Nada é gravado.** "Transformar em meta" abre o formulário de meta já preenchido.
- **Relatórios:** mesmo ‹ mês › da aba Lançamentos (período compartilhado), botão **PDF** no título, resumo de Receitas e Despesas com comparação justa (mês atual contra os mesmos dias do mês anterior), cartão "Nada realizado… ainda" com o que falta receber e pagar e o link para o calendário, e texto no lugar do gráfico vazio. Saiu o cartão "Este mês × mês anterior".
- **Tema:** nada mudou nas cores; tudo usa a paleta do tema escolhido.

| Arquivo | Mudança |
|---|---|
| `core/Simulator.kt` (novo) | Base, economizar, comprar, renda, dívidas e quitação |
| `core/Period.kt` | `PeriodCompare`: período de referência e texto da variação |
| `ui/screens/SimulatorSheet.kt` (novo) | Folha "E se…?" |
| `ui/screens/ReportsScreen.kt` | Relatórios renovados |
| `ui/Root.kt`, `ui/screens/Sheets.kt` | `Sheet.Simulator`; formulário de meta aceita valores iniciais |
| `test/.../SimulatorTest.kt` (novo) | Testes das contas e da comparação |
- **Acesso pela rede:** o PWA servido pelo celular foi atualizado para o Finan+ web 1.3.0, que já tem o simulador.

**Também nesta versão — correção ao trocar de aba deslizando rápido** (relatada pelo autor no aparelho, 09/10/2026; o gesto de trocar de aba chegou na 1.3.0): com gestos muito rápidos em sequência, o conteúdo ficava numa aba e a barra inferior marcava outra (ex.: Início na tela e Ajustes marcado), e o app às vezes tentava voltar para a aba antiga. Causa: a aba atual só era atualizada quando a página "parava", mas observando só a página essa parada se perdia quando o próximo gesto já tinha começado. Agora o app observa juntos "está rolando?" e "em que página parou" (nunca perde a parada final), só leva o pager até a aba quando ele está parado numa página diferente, e a barra marca na hora a página para onde o gesto está indo. Movendo devagar, nada muda. (`ui/Root.kt`)

## 1.3.0 — Calendário de lançamentos e ícone novo (10/10/2026)

Recurso novo na aba **Lançamentos**: a chave **Lista | Calendário** no alto da tela. O calendário mostra o mês em grade, com o que entra e o que sai em cada dia. Como ler e o que entra na conta: [CALENDARIO.md](docs/recursos/CALENDARIO.md).

- **Cada dia** mostra o saldo do dia, abreviado para caber ("+5,2 mil", "−120"), e pontinhos de receita (verde), despesa (vermelho) e cartão (roxo). Contas pendentes com data passada e faturas vencidas ganham o ícone de alerta. Hoje tem contorno; o dia escolhido fica preenchido.
- **Faturas no vencimento:** a fatura em aberto aparece no dia em que vence, com o valor que falta pagar. Tocar nela abre **Pagar fatura**. Compras no cartão aparecem no dia da compra, mas só contam no saldo pela fatura, para nada ser contado duas vezes.
- **Dia escolhido:** os lançamentos do dia (tocar edita, o círculo marca como pago), o saldo do dia e, de hoje em diante, o **saldo previsto ao fim do dia**.
- **Lançar num dia:** tocar de novo no dia escolhido ou tocar e segurar qualquer dia abre o formulário já com a data; os botões **Receita** e **Despesa** do dia abrem já no tipo certo. Numa data futura, o lançamento começa como pendente.
- **Totais do mês:** Entradas, Saídas e Resultado, incluindo pendências e faturas.
- **Navegação:** setas ou deslizar para o lado trocam de mês; "Voltar para hoje" fora do mês atual. A visão, o mês e o dia sobrevivem a girar a tela e ao bloqueio, e acompanham a virada do dia com o app aberto.
- **Privacidade e acessibilidade:** com "Ocultar valores" ficam só os pontinhos. O TalkBack lê cada dia como frase completa ("6 de outubro, terça-feira, 1 lançamento, saldo do dia menos R$ 119,90, em atraso"), sem valores quando estão ocultos. Alvos de toque de 48dp ou mais; o valor do dia nunca é cortado com "…".
- **Dados:** nada mudou no modelo nem no formato do backup.

**Também nesta versão — ícone novo (F+).** O ícone do app passou a ser o monograma **F+**: o F em azul (`#4269d8`) com o "+" num círculo, sobre o fundo claro do app (`#eef4ff`, com os brilhos azul e rosa). É o mesmo ícone do Finan+ web e do Finan+ para Linux.
- **Ícone adaptável** (Android 8+): camadas de fundo e de primeiro plano em todas as densidades (`mipmap-*`), com o símbolo dentro da zona segura, então qualquer formato de ícone do aparelho (círculo, gota, squircle) mostra o F+ inteiro.
- **Ícone temático** (Android 13+): camada `monochrome` em vetor (`drawable/ic_launcher_monochrome.xml`), que o sistema pinta com as cores do papel de parede.
- **Notificações:** o ícone pequeno (`ic_stat_finan`) virou a silhueta do F+.
- **F-Droid e Acesso pela rede:** `fastlane/.../icon.png` e os ícones do PWA servido pelo celular foram trocados também.
- **Fontes:** os SVGs (com e sem sombra, só o símbolo e uma cor) estão em [`docs/icone/`](docs/icone/).

**Também nesta versão — Início e Lista mais enxutos.** As duas telas tinham muita coisa repetida e cartões vazios ocupando espaço; agora o principal aparece logo de cara.

*Início:*
- **Topo:** saiu a engrenagem (a aba Ajustes faz o mesmo). Fica o nome, a data ("Quinta, 8 de outubro") e o selo "Privado".
- **Saldo:** embaixo de Receitas e Despesas do mês aparece o que ainda falta, "a receber" e "a pagar" (contas pendentes fora do cartão e faturas em aberto que vencem no mês), para o R$ 0,00 não esconder o que vem. A barra de uso das receitas só aparece quando já entrou alguma receita.
- **Botões Receita, Despesa e Meta:** saíram. O **+** da barra inferior faz o mesmo em qualquer aba, e o calendário tem Receita/Despesa no dia.
- **Assistente:** cartão compacto, com as 2 frases mais úteis do mês, a dica principal (se houver) e um link só ("Abrir assistente" ou "Ver as N dicas"). O resumo completo, o "Por quê?" e as perguntas ficam na folha do assistente. Regra das frases em [ASSISTENTE.md](docs/recursos/ASSISTENTE.md).
- **Seções:** um título só em cada uma ("Contas e cartões", sem "Patrimônio"). Com uma conta só e nenhum cartão, ela ocupa a linha inteira.
- **Limites e Metas:** cada seção só aparece quando existe algo, com "Novo"/"Nova" no título. Antes disso, o cartão **"Comece por aqui"** tem os atalhos "Definir um limite mensal" e "Criar uma meta"; cada linha some quando deixa de fazer sentido.

*Lançamentos › Lista:*
- **Período:** o cartão "De/Até" com três botões virou **‹ Outubro de 2026 ›**: as setas andam um mês inteiro. O botão de ajuste ao lado abre **Período e filtros** (datas livres, Este mês, 30 dias, Tudo e a situação, inclusive "Realizados"); ele fica destacado quando há período livre ou "Realizados" ligado. Um período livre aparece como "01/10/2026 a 15/10/2026".
- **Filtros de um toque:** Todos, Receitas, Despesas e Pendentes (Receitas/Despesas combinam com Pendentes). A busca virou uma barra compacta com lupa.
- **Resumo:** Receitas, Despesas e Saldo do período num cartão só, com "a receber", "a pagar" e o saldo "previsto" (com as pendências). A frase "As despesas são X% das receitas" continua quando há receita.
- **Comparação Receitas × despesas:** saiu da Lista (a análise completa está em Relatórios).
- **Lista por dia:** os lançamentos ficam agrupados por dia ("Quinta, 15 de outubro"), com o saldo do dia à direita, pela mesma regra do calendário.
- **Título:** só "Lançamentos", sem "Movimentações" nem a frase de explicação.

| Arquivo | Mudança |
|---|---|
| `core/Period.kt` (novo) | Título do período, setas de mês, pendências do mês e de uma lista, saldo do dia (mesma regra do calendário) |
| `core/assist/Insights.kt` | `MonthReport.highlights`: as 2 frases do Início por prioridade |
| `ui/screens/HomeScreen.kt` | Início enxuto (topo, saldo com pendências, seções condicionais, "Comece por aqui") |
| `ui/screens/Assistant.kt` | Cartão compacto do assistente no Início |
| `ui/screens/MovesScreen.kt` | Lista enxuta: barra do período, busca, filtros de um toque, resumo, grupos por dia e a folha "Período e filtros" |
| `ui/Root.kt`, `ui/screens/Sheets.kt` | Nova folha `Sheet.MovesFilters` |
| `ui/components/AppIcon.kt`, `res/drawable/ms_search.xml`, `ms_tune.xml` | Ícones `search` e `tune` (Material Symbols, Apache 2.0) |
| `test/.../core/PeriodTest.kt` (novo), `assist/AssistTest.kt` | 5 testes novos; 83 no núcleo, todos passando |

**Também nesta versão — correção das dicas de ritmo do assistente.** No dia 8, com R$ 500 de receita e uma única despesa de R$ 200, o assistente avisava "Despesas podem passar das receitas" com R$ 775 previstos: a conta multiplicava aquela compra pelos dias do mês (R$ 200 ÷ 8 × 31). Agora a projeção (`Insights.project`) só é feita com **pelo menos 5 despesas variáveis pagas no mês** ("Ritmo do mês") ou **3 na categoria** ("Ritmo do limite"), e uma despesa que sozinha passa de **metade** do gasto variável é **pontual**: conta uma vez, sem ser multiplicada. O "Por quê?" mostra o gasto pontual e o mínimo. Os testes antigos de ritmo usavam uma ou duas despesas (o padrão do problema) e passaram a usar dados suficientes; um teste novo cobre o caso relatado e o gasto pontual (84 no núcleo). Mesma correção no Finan+ web 1.2.1 e no Linux 1.1.8. Regra em [ASSISTENTE.md](docs/recursos/ASSISTENTE.md).

**Também nesta versão — Acesso pela rede com o Finan+ web 1.2.0:** a cópia do PWA dentro do app (`app/src/main/assets/lan/pwa`, usada pelo navegador do computador no "Acesso pela rede") foi atualizada com `tools/sync-pwa.sh` a partir do Finan+ web 1.2.1 ([PR #4 do finan_plus](https://github.com/finanplus-web/finan_plus/pull/4)), que traz as mesmas mudanças desta versão: calendário, Início e Lista enxutos e, no celular, deslizar para trocar de aba.

**Também nesta versão — trocar de aba deslizando:** deslizar o dedo para a esquerda ou para a direita passa para a aba vizinha, na ordem Início › Lançamentos › Relatórios › Ajustes (e de volta). Os botões da barra inferior continuam funcionando como antes. Com um formulário aberto, o gesto fica desligado; sobre o calendário, deslizar troca de mês; e a fileira de contas e cartões do Início rola primeiro e só passa de aba quando chega ao fim. (`ui/Root.kt`: as quatro telas ficam num `HorizontalPager` sincronizado com a barra inferior.)

| Arquivo | Mudança |
|---|---|
| `core/MonthCalendar.kt` (novo) | Regras do calendário, sem Android (grade, dias, faturas, atrasos, totais, valor abreviado, textos) |
| `ui/screens/CalendarView.kt` (novo) | Desenho do calendário em Compose |
| `ui/screens/MovesScreen.kt` | Chave Lista/Calendário e visão Calendário |
| `ui/Root.kt` | `MovesView`, mês e dia do calendário na navegação; `Sheet.TxEdit(date)`; virada do dia; abas num `HorizontalPager` (deslizar troca de aba) |
| `ui/screens/Sheets.kt` | Editor usa a data recebida; data futura começa pendente |
| `ui/components/AppIcon.kt`, `res/drawable/ms_*.xml` | Ícones `calendar_month`, `view_list`, `chevron_left`, `chevron_right` (Material Symbols, Apache 2.0) |
| `test/.../core/CalendarTest.kt` (novo) | 7 testes; 78 no total no núcleo, todos passando |
| `test/.../screenshots/ScreenshotTest.kt` | Nova captura `calendario.png` |
| `app/build.gradle.kts` | versionCode 9, versionName 1.3.0 |
| `CALENDARIO.md` (novo), `README.md`, `fastlane/.../changelogs/9.txt` | Documentação e notas da versão |

Como foi verificado:
- **Núcleo:** compilado e os testes rodados na JVM, todos passando (78 com o calendário; 83 com o Início e a Lista enxutos).
- **GitHub Actions (*Compilar e testar*), no PR #4:** compilação completa, testes, APK de teste e APK de release sem assinatura (o mesmo build do F-Droid) e conferência dos textos do F-Droid, tudo verde nos dois commits do branch.
- **GitHub Actions (*Capturas de tela*), rodado no branch:** o app abriu com os dados de demonstração, trocou de aba e entrou no Calendário sem erro. As imagens não foram gravadas porque esse fluxo só grava na `main` (ver README › Testes); elas são gravadas no merge.
- **No aparelho:** testado pelo autor no celular em 08/10/2026 (calendário, lançar num dia e troca de abas por gesto): funcionou bem. O Início e a Lista enxutos vieram depois desse teste e ainda precisam ser testados no aparelho.

## 1.2.0 — Acesso pela rede (07/10/2026)

Recurso novo, opcional e desligado por padrão: **usar o Finan+ pelo navegador de outro aparelho na mesma rede Wi-Fi**, com os dados continuando só no celular.

- **Ajustes › Acesso pela rede:** o celular serve o Finan+ web completo (mesma interface do PWA) para o computador ou tablet. Mudanças feitas em um aparecem no outro; o tema acompanha o do celular.
- **HTTPS de verdade, sem aviso no navegador:** o celular gera uma autoridade (CA) própria, com a chave guardada no Android Keystore (não sai do aparelho) e válida só para IPs de rede local. Basta instalar o certificado uma vez no computador.
- **Entrada protegida:** código de 6 dígitos + confirmação "Permitir" no celular para cada aparelho novo; bloqueio após tentativas erradas; aparelhos podem ser desconectados a qualquer momento. O servidor desliga sozinho após 10 minutos sem uso.
- **Permissões novas:** internet e estado da rede (só para atender aparelhos da rede local; o app não acessa nenhum servidor externo) e serviço em primeiro plano (a notificação mostra que o acesso está ligado).
- Auditoria de segurança, resiliência e arquitetura antes da publicação: `AUDITORIA-LAN.md`. Como usar e configurar: `ACESSO-PELA-REDE.md`. 30 testes novos em JVM.
- `Theme.kt`: `paletteFor()` (a escolha de cores de cada tema, fora do Compose); comportamento igual.

## 1.1.3 — APK assinado também no GitHub (07/10/2026)

O app em si não mudou. Esta versão muda só a forma de publicação.

- **APK assinado também no GitHub Releases** (opcional): em cada tag `vX.Y.Z`, o GitHub Actions gera o APK assinado com a chave do autor e o anexa à Release. Só funciona com os Secrets da chave configurados (ver README). O F-Droid continua compilando e assinando com a chave dele; a assinatura no `app/build.gradle.kts` só é ligada quando as variáveis da chave existem.
- **Atenção:** o APK do GitHub e o do F-Droid têm assinaturas diferentes. Quem instalou por um não atualiza pelo outro sem desinstalar (faça antes o Backup JSON).

## 1.1.2 — pronto para o F-Droid (07/10/2026)

O Finan+ para Android passa a ser distribuído **só pelo F-Droid**. O F-Droid compila o código deste repositório e assina o APK com a chave dele; nenhuma chave de assinatura fica no projeto nem no GitHub. O app em si não mudou: esta versão reúne as correções da 1.1.1, que nunca chegou a ser publicada.

| Arquivo | Mudança |
|---|---|
| `app/build.gradle.kts` | versionCode 6, versionName 1.1.2. Saiu a assinatura pelo GitHub Actions. `dependenciesInfo` desligado: o APK não leva mais o bloco de dependências cifrado com chave do Google, que o F-Droid não aceita |
| `.github/workflows/android.yml` | Só compila e testa (agora também o APK de release sem assinatura, igual ao do F-Droid), confere se a tag bate com a versão e se os textos do F-Droid estão no tamanho certo. Não usa Secrets nem cria Releases |
| `fastlane/metadata/android/` (novo) | Nome, descrições, ícone, capturas de tela e notas da versão que aparecem no F-Droid, em português e inglês |
| `fdroid/com.finanplus.yml` (novo) | Receita de compilação para enviar ao repositório `fdroiddata` do F-Droid |
| `README.md` | Seção "Publicar no F-Droid" no lugar de "Publicar no GitHub" |

## 1.1.1 — correções da auditoria (06/10/2026)

Correções dos problemas encontrados na auditoria de 06/10/2026 (segurança, perda de dados, cálculos e interface). Os três erros de cálculo que também existiam nas outras versões foram corrigidos igualmente no Finan+ web 1.1.2 e no Finan+ para Linux 1.1.7.

### Segurança
- **Diálogos por cima do bloqueio:** ao bloquear, qualquer diálogo aberto é fechado e nenhum é desenhado enquanto o app está bloqueado. Antes, "Definir PIN", "Apagar tudo" ou "Restaurar" deixados abertos continuavam utilizáveis por cima da tela de bloqueio (dava para trocar o PIN sem saber o atual). "Definir PIN" não desbloqueia mais o app por conta própria.
- **Limite de tentativas do PIN gravado no aparelho:** depois de 5 erros, a espera começa em 30 s e dobra até 1 hora. Fechar o app, forçar a parada ou reiniciar o celular não zera mais a contagem (antes ficava só na memória). A tentativa é contada antes da conferência, e "Remover PIN" em Ajustes segue o mesmo limite.
- **Bloqueio automático:** saiu dos dados do backup e ficou só no aparelho (restaurar um backup não muda mais a segurança). Novas opções: *Imediatamente* (padrão), 1, 5, 15 ou 30 minutos, ou *Só ao abrir o app*. Quem usava "Desativado" passa para *Imediatamente*. Voltar do seletor de arquivos do sistema ou da tela de senha do Android não pede o PIN de novo.
- **Biometria forte:** o desbloqueio aceita só biometria Classe 3 (digital ou rosto 3D); reconhecimento facial 2D, que pode ser enganado com foto, não vale mais. No Android 10 e anteriores, a alternativa "senha do aparelho" segue a regra do sistema. Uma falha passageira do sensor não desliga mais a digital sozinha.
- **Notificações discretas:** com PIN, digital ou "Ocultar valores", a notificação de vencimentos mostra só "N lançamentos pedem atenção", sem títulos nem valores (antes podiam aparecer na tela de bloqueio do Android). "Apagar tudo" remove a notificação já exibida.
- **Widget:** com bloqueio ativo, os valores do widget ficam ocultos por padrão (dá para mostrar de novo em Ajustes). No modo oculto, o título da próxima conta também some.
- **Outros:** `taskAffinity` vazio (proteção contra sequestro de tarefa no Android 8–10), regras de backup do Android com `path="."`, `.gitignore` cobre `keystore.properties`, `*.p12` e `*.pem`.

### Dados nunca perdidos sem aviso
- **Erro passageiro do Keystore** (comum logo após ligar ou atualizar o aparelho) não é mais tratado como "dados perdidos": o app tenta de novo, e se ainda falhar mostra "Chave de criptografia indisponível" com **Tentar de novo**. Nada é gravado por cima do arquivo enquanto isso.
- **Arquivo que não decifra:** a gravação fica bloqueada até você escolher **Começar do zero** (com cópia cifrada guardada) ou restaurar um backup. "Decidir depois" não libera mais a gravação, e o aviso diz a verdade quando a cópia não pôde ser guardada.
- **Versão anterior (`.bak`):** cada gravação guarda a versão anterior; se a atual não abrir, o app usa a anterior. As trocas de arquivo são atômicas, e um `.bak` que não abre nunca é apagado. Ficam só as 3 cópias "danificado" mais recentes.
- **Falha ao salvar** (por exemplo, armazenamento cheio) mostra um aviso fixo no topo e o app tenta de novo a cada 15 s. Antes, a falha passava em silêncio.
- **Backup JSON e CSV:** o resultado é sempre confirmado ("Backup salvo" ou "Não foi possível salvar"), o arquivo é gravado no modo que trunca (sobrescrever um arquivo maior não deixa sobra), e uma falha não fecha mais o app.
- **Restaurar:** o arquivo é lido com limite (nunca inteiro antes de checar os 30 MB) e interpretado fora da thread da tela. Backup feito por uma versão mais nova do Finan+ é avisado.

### Cálculos (também corrigidos no web e no Linux)
- **Recorrência reativada** não cria mais de uma vez os lançamentos dos meses em que ficou pausada: retoma a partir do mês atual.
- **Pagamento de fatura** não pode mais ser desmarcado como pendente (descontava o mesmo valor duas vezes).
- **Backup com valores gigantes ou booleanos:** valores acima de R$ 9.999.999.999.999,99 (o limite da digitação) e `true`/`false` em campos de dinheiro são recusados; antes, somas estouravam e o saldo trocava de sinal.

### Cálculos e backup (só Android)
- Backup salvo no Bloco de Notas (com BOM) é aceito, como no web.
- Descrição longa de parcela ou recorrência não perde mais o fim a cada abertura do app.
- Ids inválidos ou repetidos num backup editado à mão não mudam mais a conta ou o cartão dos lançamentos.
- "0.500" é lido como R$ 0,50; algarismos não latinos são recusados; "r$ 10" é aceito.
- Assistente: "últimos dez dias" não é mais entendido como dezembro; "últimas 2 semanas" funciona; datas não dependem do idioma do aparelho.
- Eixo dos gráficos sem "R$ 1000" nem "R$ 1000 mil" nas fronteiras.
- 11 testes novos (`RegressionTest.kt`): 71 no total, todos passando.

### Interface
- **Valores nunca cortados com "…":** se não couberem, a fonte diminui até caber (mínimo 11sp) e volta ao normal quando há espaço.
- **Só ícones Material Symbols:** setas de receitas/despesas, selo "Privado", metas, limites, teclado do PIN, seletor e botões **+ / −** dos cartões de Ajustes eram símbolos de texto (↑ ↓ ● ◎ ✓ ⚠ ＋ ⌫ ▾); viraram ícones (novos: `arrow_upward`, `arrow_downward`, `arrow_drop_down`, `backspace`, `shield`, `warning`).
- **Nada se perde ao bloquear ou girar:** aba, filtros e o formulário aberto (com o que foi digitado) sobrevivem ao bloqueio automático, a girar a tela e a mudar o tamanho da fonte.
- **Descartar alterações?** Deslizar a folha para baixo, tocar fora ou voltar com alterações não salvas pergunta antes de descartar.
- **"Ocultar valores"** também oculta as porcentagens (uso das receitas, limites, variação entre meses).
- **TalkBack:** interruptores, caixas de seleção e o botão de pago anunciam "ativado/desativado"; alvos de toque com pelo menos 48dp.
- Tela de bloqueio rola quando não cabe (celular deitado, fonte grande). Mês do filtro acompanha a virada do mês com o app aberto. Busca calcula o texto normalizado uma vez por versão dos dados.

Como foi verificado: o núcleo foi compilado e os 71 testes rodados na JVM. O APK não foi compilado neste ambiente (sem Android SDK); a interface passou por revisão linha a linha focada em erros de compilação (imports, assinaturas da BOM 2025.05.01, recursos).


## 1.1.0 — Ajustes recolhíveis

Todos os cartões de *Ajustes* agora abrem e fecham com o botão **+ / −**, como "Limites mensais" já fazia. Fechado, cada cartão mostra um resumo do que está configurado:

| Cartão | Resumo quando fechado |
|---|---|
| Aparência | Tema atual (ex.: "Tema: Claro") |
| Privacidade e segurança | "Bloqueio ativo/desativado" e, se for o caso, "valores ocultos" |
| Notificações e widget | "Avisos de vencimento ligados/desligados" |
| Assistente | "N de 3 funções ligadas" |
| Contas e cartões | Nº de contas e de cartões |
| Dados | "Backup, restauração, CSV e relatório em PDF" |

`ui/screens/SettingsScreen.kt`: as seções usam o mesmo componente `Collapsible`; o antigo `Section`, sempre aberto, foi removido. O estado aberto/fechado se mantém ao girar a tela.

## 1.1.0 — Relatório em PDF

Exportação de um relatório financeiro em PDF, para qualquer período: atalhos (este mês, mês passado, este ano, 12 meses, tudo) ou datas livres.

**O que o PDF traz:** resumo (receitas, despesas e saldo, com variação contra o período anterior de mesmo tamanho); a receber, a pagar, média diária de gastos e nº de lançamentos; rosca e tabela de despesas por categoria (percentual, nº de lançamentos, média mensal e limite mensal, com destaque quando passa do limite); gráfico e tabela da evolução mensal; receitas por categoria; as 10 maiores despesas; saldos das contas e progresso das metas; lista completa de lançamentos do período (opcional); e uma nota "Como ler este relatório". Rodapé "Página n de N" em todas as páginas.

| Arquivo | Mudança |
|---|---|
| `core/report/Report.kt` (novo) | Cálculo de todos os números do relatório, sem Android, com as mesmas convenções dos Relatórios do app |
| `export/PdfReport.kt` (novo) | Desenho do PDF A4 com o `PdfDocument` do Android (sem bibliotecas): cartões, rosca, barras mensais, tabelas paginadas com cabeçalho repetido. O layout roda duas vezes para numerar as páginas |
| `ui/screens/ReportExport.kt` (novo) | Folha "Relatório em PDF": atalhos de período, datas, opção de incluir lançamentos, prévia dos totais e aviso de privacidade; salva onde o usuário escolher |
| `ui/Root.kt` / `ui/screens/Sheets.kt` | Nova folha `Sheet.ReportPdf` |
| `ui/screens/ReportsScreen.kt` | Botão "Exportar relatório em PDF", que já abre com o período da aba Lançamentos |
| `ui/screens/SettingsScreen.kt` | Botão "Relatório em PDF" em *Dados* |
| `test/.../core/report/ReportTest.kt` (novo) | 6 testes: totais, pendentes, período anterior, categorias e limites, meses, atalhos de período e formatos |

**Privacidade:** o PDF é gerado no aparelho e salvo onde o usuário escolher. Ele não é criptografado e mostra os valores mesmo com "Ocultar valores" ligado. A folha avisa isso antes de gerar.

## 1.1.0 — Ícones Material

Depois de testar os dois estilos no aparelho, o autor escolheu **só os ícones Material** (Material Symbols Rounded, traço leve, 18–22dp). Os símbolos de texto (⌂ ⇄ ◎ ⚙ ◉ ◆ ✚ ★) foram removidos, junto com o seletor de estilo e a preferência usados no teste.

| Arquivo | Mudança |
|---|---|
| `res/drawable/ms_*.xml` (36 novos) | Ícones Material Symbols Rounded peso 300, convertidos de SVG para vetor Android (poucos KB no total) |
| `ui/components/AppIcon.kt` (novo) | `AppIcon` desenha o ícone com a cor do tema; `categoryIcon` liga cada categoria (e variações comuns, sem acento) a um ícone; categorias desconhecidas mostram a inicial |
| `ui/Root.kt` | Barra inferior (ícone preenchido na aba ativa), botão ＋, ícone de categoria, cartão e ✓ de pago usam `AppIcon`; removido o mapa antigo de símbolos (`ICON`) |
| `ui/screens/HomeScreen.kt` | Engrenagem e botões Receita/Despesa/Meta usam `AppIcon` |
| `ui/screens/Assistant.kt` | ✦ do assistente e da sugestão usam `AppIcon` |
| `ui/screens/LockScreen.kt` | Botão de digital usa o ícone de impressão digital |
| `ui/screens/SettingsScreen.kt` | No Sobre, crédito dos ícones e texto da Licença Apache 2.0 |
| `data/DevicePrefs.kt` | Apaga a preferência `materialIcons`, que só existiu na fase de teste |
| `third_party/material-symbols/` (novo) | Origem, licença (Apache 2.0, texto oficial) e o que foi alterado |
| `assets/licenca/APACHE-2.0.txt` (novo) | Licença dos ícones dentro do app |

Os textos, os botões com "＋ Conta" etc. e os títulos continuam sem ícone, de propósito, para não poluir a tela.

## 1.1.0 — Ajustes após o primeiro teste no aparelho

| Arquivo | Mudança | Motivo |
|---|---|---|
| `ui/Root.kt` | A linha do lançamento agora tem duas linhas fixas: "categoria · conta" e "data · situação". "Em atraso" aparece em vermelho | Com nomes longos, a data e a situação eram cortadas ("15/10/2026 · A") |
| `ui/Root.kt` | Categorias sem ícone próprio mostram a inicial (E, A…) em vez de "•" | Ícone vazio em categorias criadas pelo usuário |
| `ui/Root.kt` | A faixa atrás da barra de status ficou opaca | O conteúdo rolado aparecia por trás do relógio |
| `core/assist/Insights.kt` | O resumo mostra também "A receber neste mês" | O resumo listava as contas a pagar, mas não os valores a receber |
| `ui/components/Today.kt` (novo) | "Hoje" dinâmico compartilhado pelas telas: muda na meia-noite, quando o app volta do segundo plano e quando a data, a hora ou o fuso do aparelho mudam | Data sempre acompanhando o sistema |
| `ui/screens/HomeScreen.kt` | O cartão principal mostra a data completa ("03 de Outubro de 2026") no lugar de só o mês | Pedido do autor |
| `ui/Root.kt`, `HomeScreen.kt`, `ReportsScreen.kt`, `SettingsScreen.kt`, `Assistant.kt` | Usam o "hoje" dinâmico. Saldo previsto, faturas, situação "Em atraso", resumo e dicas se atualizam sozinhos na virada do dia, e as recorrências do mês novo são geradas mesmo com o app aberto | Antes, a data só era atualizada quando a tela era montada de novo |

## 1.1.0 — Licença

- O projeto passa a ser **software livre sob a GNU GPL v3 ou posterior** (`GPL-3.0-or-later`).
- `LICENSE`: texto oficial e integral da GPL v3, idêntico ao publicado pela FSF (`gpl-3.0.txt`, MD5 `1ebbd3e34237af26da5dc08a4e440464`).
- `app/src/main/assets/licenca/LICENSE.txt`: a mesma licença, empacotada no app.
- Aviso de copyright e `SPDX-License-Identifier: GPL-3.0-or-later` no topo de todos os arquivos `.kt` (código e testes) e do `dicionario.txt`.
- *Ajustes › Sobre*: nova seção "Licença" com os avisos legais exigidos pela GPL (copyright, liberdade de redistribuir e modificar, ausência de garantia) e o botão "Ver licença completa".
- `README.md`: seção "Licença".

## 1.1.0 — Assistente no aparelho

Assistente leve e de código aberto: sugestão de categoria, resumo do mês, dicas de economia e perguntas rápidas. Funciona sem internet e sem bibliotecas novas, explica cada resultado e pode ser desligado função por função. Detalhes de cada regra em [ASSISTENTE.md](docs/recursos/ASSISTENTE.md).

O formato do backup JSON **não mudou** (continua compatível com o Finan+ web e com a 1.0.x).

### Arquivos novos

| Arquivo | O que é |
|---|---|
| `app/src/main/java/com/finanplus/core/assist/Text.kt` | Normalização de texto (sem acento, sem ruído de extrato) e formatação de datas/percentuais em português |
| `app/src/main/java/com/finanplus/core/assist/Dictionary.kt` | Leitura e uso do dicionário aberto de palavras → categoria |
| `app/src/main/java/com/finanplus/core/assist/Categorizer.kt` | Sugestão de categoria: mesma descrição → aprendizado (Naive Bayes com os lançamentos do usuário) → dicionário |
| `app/src/main/java/com/finanplus/core/assist/Insights.kt` | Resumo do mês e as 7 dicas (duplicado, aumento de preço, ritmo do limite, ritmo do mês, acima da média, pequenos gastos, gastos fixos) |
| `app/src/main/java/com/finanplus/core/assist/Ask.kt` | Interpretador de perguntas em português e respostas calculadas |
| `app/src/main/assets/assistente/dicionario.txt` | Dicionário inicial em texto simples (editável por qualquer pessoa) |
| `app/src/main/java/com/finanplus/data/AssistData.kt` | Carrega o dicionário do APK uma única vez |
| `app/src/main/java/com/finanplus/ui/screens/Assistant.kt` | Telas: cartão no Início, folha do assistente, sugestão no editor, seção em Ajustes |
| `app/src/test/java/com/finanplus/core/assist/AssistTest.kt` | 26 testes novos, um ou mais por regra |
| `ASSISTENTE.md` | Documentação completa de cada função |
| `CHANGELOG.md` | Este arquivo |

### Arquivos alterados

| Arquivo | Mudança | Motivo |
|---|---|---|
| `ui/Root.kt` | Nova folha `Sheet.Assistant` | Abrir o assistente |
| `ui/screens/Sheets.kt` | Mostra a sugestão de categoria abaixo da descrição; abre a folha do assistente | Sugestão de categoria |
| `ui/screens/HomeScreen.kt` | Cartão "✦ Assistente" abaixo dos botões rápidos | Resumo e dicas |
| `ui/screens/SettingsScreen.kt` | Seção "Assistente" (liga/desliga por função, dicas dispensadas, o que foi aprendido); parágrafo no Sobre | Controle e transparência |
| `ui/screens/MovesScreen.kt` | A busca passou a ignorar acentos ("cafe" encontra "Café") | Necessário para "Ver lançamentos" e útil em geral |
| `data/DevicePrefs.kt` | 3 interruptores do assistente e a lista de dicas dispensadas | Configurações locais do aparelho, fora do backup |
| `app/build.gradle.kts` | versionCode 4, versionName 1.1.0 | Nova versão |
| `README.md` | Linha do assistente na tabela de recursos e contagem de testes | Documentação |

### O que não mudou

Nenhuma dependência nova, nenhuma permissão nova, nada enviado para fora do aparelho. Formato dos dados, criptografia, backup, widget e notificações estão iguais.

### Testes

`./gradlew test`: **54 testes** (28 anteriores + 26 do assistente). Todos passam.
