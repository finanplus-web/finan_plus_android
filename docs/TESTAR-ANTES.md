# Testar uma ideia antes de decidir

Serve para um desenho novo ou uma função que ainda não se sabe se vai ficar. O app sai com outro nome para o Android, então os dois convivem no mesmo celular.

| | Finan+ | Finan+ Teste |
|---|---|---|
| Pacote | `com.finanplus` | `com.finanplus.teste` |
| Dados | os seus | começa vazio, separado |
| Chave | a oficial | a de teste |
| Onde sai | Releases e F-Droid | Actions, no fim da página da execução |

## Como usar

1. Crie uma ramificação com nome `teste/alguma-coisa` a partir da `main` e envie as mudanças.
2. O fluxo **App de teste** roda sozinho. Em Actions, abra a execução e baixe `finan-plus-teste` em Artifacts.
3. As fotos das telas ficam na ramificação `fotos-de-teste`. Cada execução substitui as anteriores.
4. Gostou? Abra um pull request para a `main`. Não gostou? Apague a ramificação.

Para testar com os seus dados, faça um Backup JSON no Finan+ e restaure no Finan+ Teste.

## A chave de teste

O fluxo lê quatro segredos, em Settings › Secrets and variables › Actions:

| Segredo | O que é |
|---|---|
| `TESTE_KEYSTORE_BASE64` | o arquivo `.jks` em base64 (`base64 -w0 chave.jks`) |
| `TESTE_KEYSTORE_PASSWORD` | a senha do arquivo |
| `TESTE_KEY_ALIAS` | o apelido da chave |
| `TESTE_KEY_PASSWORD` | a senha da chave |

Sem eles o APK sai do mesmo jeito, com uma chave temporária. Só que aí cada APK tem uma assinatura diferente, e é preciso desinstalar o anterior para instalar o novo. Não use aqui a chave do Finan+ oficial.

No computador: `./gradlew assemblePrevia`. A variante se chama `previa` porque o Gradle não aceita nomes que começam com "test".
