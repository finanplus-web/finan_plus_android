# Atalhos no ícone do app

Segure o ícone do Finan+ (na tela inicial ou na gaveta de apps) para ver:

| Atalho | Abre |
|---|---|
| Nova despesa | a tela de nova despesa |
| Nova receita | a tela de nova receita |
| Transferência entre contas | a tela de transferência |
| Ler boleto ou fatura | a leitura de PDF, linha digitável ou Pix |

Na maioria dos launchers dá para arrastar um atalho para a tela inicial e usá-lo como um ícone próprio.

## Segurança

O atalho só diz qual tela abrir. Se o app tiver PIN ou digital, o desbloqueio vem primeiro e a tela abre depois. Nada é lançado sem a pessoa salvar.

## Como funciona (para quem mantém o código)

- Os atalhos são estáticos, em `app/src/main/res/xml/shortcuts.xml`, ligados à `MainActivity` pelo `meta-data android.app.shortcuts` do manifesto.
- Cada um envia uma ação própria (`com.finanplus.action.NOVA_DESPESA`, `NOVA_RECEITA`, `TRANSFERENCIA`, `LER_BOLETO`). **Não renomeie essas ações**: atalhos fixados na tela inicial guardam o nome delas.
- `MainActivity.handleShortcut` traduz a ação numa tela (`AppShortcuts.sheetFor`) e guarda em `AppShortcuts.pending`. O `Root` abre a tela quando o app não está bloqueado nem nas boas-vindas, o mesmo caminho do "Compartilhar → Finan+".
- Os ícones (`drawable/shortcut_*.xml`) são os mesmos traços Phosphor do app, num círculo claro.
- Teste: `AppShortcutsTest` confere o mapeamento e que o XML usa exatamente as ações do código.
