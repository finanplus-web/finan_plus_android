#!/usr/bin/env bash
# Finan+ — Copyright (C) 2026 Juscelino Be
# SPDX-License-Identifier: GPL-3.0-or-later
#
# CI (fluxo "App de teste"): decodifica e confere a chave de teste. Entrada: CHAVE (o .jks em base64), SENHA e APELIDO.
# Sem a chave, avisa e deixa o Gradle assinar com uma chave temporária, para o APK sair mesmo assim.
set -euo pipefail
if [ -z "${CHAVE:-}" ]; then
  echo "::warning title=Sem a chave de teste::Os segredos TESTE_* não estão configurados. O APK saiu com uma chave temporária: para instalar o próximo, será preciso desinstalar este. Veja docs/TESTAR-ANTES.md."
  exit 0
fi
[ -n "${SENHA:-}" ] || { echo "::error::Falta o segredo TESTE_KEYSTORE_PASSWORD."; exit 1; }
[ -n "${APELIDO:-}" ] || { echo "::error::Falta o segredo TESTE_KEY_ALIAS."; exit 1; }
jks="$RUNNER_TEMP/teste.jks"
# tolera o que costuma vir junto ao colar: quebras de linha, aspas e as linhas BEGIN/END
b64=$(printf '%s' "$CHAVE" | grep -v -- '-----' | tr -d '[:space:]"=' | tr -- '-_' '+/')
while [ $(( ${#b64} % 4 )) -ne 0 ]; do b64="$b64="; done
printf '%s' "$b64" | base64 -d > "$jks" 2>/dev/null || { echo "::error::TESTE_KEYSTORE_BASE64 não é um base64 válido. Gere com: base64 -w0 sua-chave.jks"; exit 1; }
keytool -list -keystore "$jks" -storepass "$SENHA" -alias "$APELIDO" > /dev/null 2>&1 \
  || { echo "::error::A chave não abriu. Confira TESTE_KEYSTORE_PASSWORD e TESTE_KEY_ALIAS."; exit 1; }
echo "FINAN_KEYSTORE_FILE=$jks" >> "$GITHUB_ENV"
echo "Chave de teste conferida."
