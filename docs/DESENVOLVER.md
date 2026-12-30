# Desenvolver o Finan+

Como abrir, testar e publicar o app. O Finan+ é nativo, em **Kotlin + Jetpack Compose**.

## Como abrir e gerar o app

1. Instale o **Android Studio** (versão estável recente).
2. Em *File › Open*, escolha a pasta `finan-android`. O Android Studio baixa o Gradle e as dependências sozinho.
3. Conecte um celular (com *Depuração USB* ativada) ou crie um emulador e clique em **Run ▶**.
4. Para gerar um APK de teste para o seu celular: *Build › Generate Signed App Bundle / APK*. A versão distribuída ao público é compilada e assinada pelo F-Droid (ver abaixo), então essa chave serve só para os seus testes e nunca entra no repositório.

Requisitos: Android 8.0 (API 26) ou superior. O SDK alvo é o 35.

> **Importante:** o projeto foi escrito num ambiente sem acesso aos repositórios do Android. A parte de **regras de negócio** (`core/`, incluindo o assistente em `core/assist/`) foi compilada e testada lá: 84 testes passando (fora os do acesso pela rede). A interface, o widget, as notificações e a criptografia foram revisados linha a linha, mas só compilam no Android Studio ou no GitHub Actions (ver abaixo). Se a compilação mostrar algum erro, copie a mensagem (aba *Build*) e envie para correção.

### Testes

```bash
./gradlew test        # testes das regras de negócio (JUnit)
```

**No GitHub Actions:**
- *Compilar e testar* roda em todo envio para a `main`, em todo pull request e nas tags. Para testar uma mudança sem publicar, abra um pull request: o APK de teste fica em *Artifacts* na página da execução.
- *Capturas de tela* roda sozinho quando a interface muda na `main`, ou manualmente em *Actions › Capturas de tela › Run workflow*. Ele só grava as imagens na `main`. Rodado em outro branch, ele desenha as telas e roda os testes que usam o Robolectric (abas, tela de licenças e leitura de faturas em PDF, inclusive com senha), mas pula a etapa "Gravar no repositório"; as imagens ficam no artefato `capturas-de-tela` da execução.

## Estrutura

```
app/src/main/java/com/finanplus/
  core/report/ relatório em PDF: cálculo dos números (o desenho fica em export/)
  core/assist/ assistente: categorias, resumo, dicas e perguntas (ver ASSISTENTE.md)
  core/        regras de negócio puras (sem Android): modelo em centavos, JSON, backup,
               saldos, faturas, recorrências, parcelas, metas, lembretes, CSV, operações,
               calendário (MonthCalendar.kt, ver CALENDARIO.md)
  data/        SecureStore (criptografia), Repo (fonte única dos dados), DevicePrefs
  security/    PIN (PBKDF2) e AppLock (bloqueio)
  notify/      canal, agendamento diário (WorkManager) e notificações
  widget/      widgets da tela inicial (Glance)
  lan/         acesso pela rede: servidor HTTPS local, pareamento, certificados (ver ACESSO-PELA-REDE.md);
               o que vem do navegador passa por core/RemoteSave.kt (reservas para meta)
  ui/          Compose: tema, componentes, telas e editores
app/src/test/  testes das regras de negócio
.github/       compilação, testes e APK assinado no GitHub (GitHub Actions)
fastlane/      textos, ícone e capturas de tela do F-Droid
fdroid/        receita de compilação para o fdroiddata
docs/          auditoria e documentação extra
```

Todo valor em dinheiro é `Long` em centavos: nada de ponto flutuante. Toda alteração de dados passa por `core/Ops.kt`, com as mesmas validações e mensagens do Finan+ web.

## Publicar no F-Droid

O F-Droid baixa o código deste repositório, compila e assina o APK com a chave dele. Nenhuma chave de assinatura fica no projeto. (O APK assinado pelo autor no GitHub Releases é opcional e usa os Secrets do repositório: ver [Publicar no GitHub](#publicar-no-github-opcional).)

O que já está pronto no repositório:

| Onde | O quê |
|---|---|
| `fastlane/metadata/android/pt-BR/` e `en-US/` | Nome, descrições, ícone, capturas de tela e notas de cada versão (`changelogs/<versionCode>.txt`, até 500 caracteres) mostrados no F-Droid |
| `fdroid/com.finanplus.yml` | Receita de compilação para o repositório `fdroiddata` |
| `.github/workflows/android.yml` | Compila e testa a cada envio, gera o APK de release sem assinatura (o mesmo build do F-Droid) e confere tag e textos |

### Primeiro envio (uma vez)

1. Envie as mudanças para a `main` do GitHub e espere o *Compilar e testar* ficar verde em *Actions*.
2. Crie a tag da versão e envie: `git tag v1.1.2` e `git push origin v1.1.2`.
3. Crie uma conta em [gitlab.com](https://gitlab.com) e faça um *fork* de [fdroid/fdroiddata](https://gitlab.com/fdroid/fdroiddata). Deixe o fork **público**.
4. No seu fork, crie a branch `com.finanplus` a partir da `master`.
5. Adicione o arquivo `metadata/com.finanplus.yml` com o conteúdo de [`fdroid/com.finanplus.yml`](../fdroid/com.finanplus.yml). Troque `commit: v1.1.2` pelo hash completo do commit da tag (`git rev-parse v1.1.2`): o F-Droid prefere o hash.
6. Faça o commit com a mensagem `New App: com.finanplus` e abra o *merge request* para o `fdroiddata` com o título **New app: Finan+**, preenchendo o checklist do modelo.
7. A compilação automática do GitLab mostra se deu certo. Responda às perguntas dos revisores no próprio merge request. A revisão costuma levar algumas semanas.

### Cada versão nova (depois de aceito)

1. Aumente `versionCode` e `versionName` em `app/build.gradle.kts`.
2. Escreva a entrada no `CHANGELOG.md` e o arquivo `fastlane/metadata/android/pt-BR/changelogs/<versionCode>.txt` (e o `en-US`, se quiser).
3. Envie para a `main`, crie a tag `vX.Y.Z` com o mesmo número do `versionName` e envie a tag.

O F-Droid encontra a tag nova sozinho, compila e publica, geralmente em alguns dias. A tag precisa ser exatamente `v` + `versionName`; o GitHub Actions avisa se não bater.

## Publicar no GitHub (opcional)

Além do F-Droid, o GitHub pode publicar sozinho o **APK assinado com a sua chave** na página de versões (Releases), a cada tag `vX.Y.Z`. Isso não muda nada no F-Droid, que continua compilando e assinando com a chave dele.

> **Duas assinaturas:** o APK do GitHub (sua chave) e o do F-Droid (chave do F-Droid) não se atualizam um pelo outro. Para trocar de canal, a pessoa precisa desinstalar o app, então deve fazer antes o *Backup JSON* em *Ajustes › Dados*. As notas de cada Release avisam isso.

### Configurar a chave (uma vez)

1. Use a sua chave `.jks` do Android Studio (ou crie uma em *Build › Generate Signed App Bundle / APK › Create new*). Guarde uma cópia e as senhas fora do computador: sem elas não dá para publicar atualizações no GitHub.
2. Gere o texto da chave: `base64 -w0 sua-chave.jks > chave.txt` (no Windows: `certutil -encode sua-chave.jks chave.txt` e apague a primeira e a última linha).
3. No repositório: *Settings › Secrets and variables › Actions › New repository secret*, e crie:

| Secret | Valor |
|---|---|
| `ANDROID_KEYSTORE_BASE64` | o conteúdo de `chave.txt` |
| `ANDROID_KEYSTORE_PASSWORD` | a senha do arquivo `.jks` |
| `ANDROID_KEY_ALIAS` | o nome (alias) da chave |
| `ANDROID_KEY_PASSWORD` | a senha da chave |

4. Apague o `chave.txt`. A chave nunca entra no repositório (`*.jks`, `*.keystore` e afins estão no `.gitignore`).

### Publicar

É o mesmo passo do F-Droid: ao criar e enviar a tag `vX.Y.Z`, o job **publicar** do *Compilar e testar* gera o `finan-plus_X.Y.Z.apk`, mostra no log a impressão digital SHA-256 do certificado e anexa o APK à Release da tag (criando a Release, com as notas do `CHANGELOG.md`, se ela ainda não existir). Sem os Secrets, ele só mostra um aviso e não publica nada.

Se a tag já tiver sido enviada antes de configurar os Secrets: *Actions › Compilar e testar › Run workflow*, informe a tag (ex.: `v1.1.3`) e rode. Tags anteriores à 1.1.3 não têm o suporte a assinatura no código e não podem ser publicadas assim.

## Próximos passos sugeridos

- Testes instrumentados de interface (Compose UI Test) depois da primeira compilação.
