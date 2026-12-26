# Busca de atualizações no GitHub

Opção para quem instalou o APK pelo GitHub saber quando sai uma versão nova. **Vem desligada**: o Finan+ só se conecta à internet para isso se você ligar.

## Onde fica

- **Ajustes › Aplicativo › Atualizações › Buscar atualizações no GitHub** (interruptor).
- Com a busca ligada, **Verificar agora** consulta na hora e mostra o resultado ("você já usa a versão mais recente", "a versão X está disponível" ou o erro).

## Como funciona

- Ligada, a busca roda **ao abrir o app, no máximo uma vez por dia**.
- Ela faz um único pedido à API pública do GitHub: `https://api.github.com/repos/finanplus-web/finan_plus_android/releases/latest`. Vai só o cabeçalho `User-Agent` com a versão do app, que a API exige. **Nenhum dado seu é enviado**: lançamentos, contas e ajustes continuam só no celular.
- Rascunhos e pré-versões são ignorados. O app só abre links de `https://github.com/`.
- Achou uma versão mais nova que a instalada? O **Início** mostra o aviso **"Versão X disponível"** com:
  - **Baixar**: baixa o APK pelo **gerenciador de downloads do Android**, que mostra o progresso nas notificações. Ao terminar, toque na notificação para abrir o instalador. O navegador não entra mais nesse caminho, porque alguns (Brave, Firefox) travam em 100% com APKs do GitHub. Se a versão não tiver APK, ou o gerenciador de downloads estiver desativado, abre no navegador como antes;
  - **Novidades**: abre a página da versão no GitHub;
  - **Agora não**: esconde o aviso dessa versão. Ele volta só quando sair outra.
- **Nada é baixado nem instalado sozinho.** O download só começa quando você toca em **Baixar**, e quem instala é você, confirmando no instalador do Android (que confere a assinatura do APK). O app não pede a permissão de instalar apps.
- Desligar a busca tira o aviso do Início na hora.

## O lembrete

Uma única vez, o Início mostra **"Avisos de versão nova"**, explicando que dá para ligar a busca, com **Ativar** e **Agora não**. Depois de qualquer um dos dois (ou de mexer no interruptor em Ajustes), ele não aparece mais.

O lembrete **não aparece** para quem instalou o Finan+ por uma loja que já atualiza o app (F-Droid e clientes como Droid-ify, Neo Store, Obtainium ou a Play Store). Em Ajustes, a opção continua disponível para essas pessoas, com um aviso de que a loja já cuida das atualizações.

## O que fica guardado

Só neste aparelho, fora do backup: se a busca está ligada, se o lembrete já foi dispensado, quando foi a última busca, a última versão nova encontrada e a versão dispensada com "Agora não".

## Código

- `core/UpdateCheck.kt`: regras puras (ler a resposta do GitHub, comparar versões, intervalo de um dia, quando mostrar o aviso e o lembrete). Testes em `UpdateCheckTest`.
- `data/Updates.kt`: o pedido à API (`HttpURLConnection`, 10 s de limite, resposta de até 1 MB) e a loja que instalou o app.
- `data/DevicePrefs.kt`: `updateCheck` (desligado por padrão), `updateReminderDismissed`, `lastUpdateCheck`, `knownUpdate`, `dismissedUpdate`.
- `ui/screens/UpdatesUi.kt`: aviso e lembrete do Início (`HomeUpdateCards`) e a opção em Ajustes (`UpdateSettings`). A busca automática começa em `ui/Root.kt`.
