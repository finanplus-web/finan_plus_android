#!/bin/bash
# Finan+ — Copyright (C) 2026 Juscelino Be
# SPDX-License-Identifier: GPL-3.0-or-later
#
# Roda o Gradle no CI e tenta de novo quando a falha foi só no download de dependências
# (ex.: "Received status code 429 from server: Too Many Requests" do Maven Central).
# Erro de compilação ou de teste não é repetido: falha na primeira vez.
#
# Uso: tools/gradle-retry.sh <tarefas e opções do gradlew>
# Saída do Gradle também em gradle.log (a última tentativa).
# TENTATIVAS (padrão 3) e ESPERA em segundos (padrão 60, dobra a cada tentativa) podem ser mudadas.

set -o pipefail
tentativas=${TENTATIVAS:-3}
espera=${ESPERA:-60}

# O Gradle já repete cada download algumas vezes; aqui com mais paciência (só no CI).
opts=(-Dorg.gradle.internal.repository.max.retries=5 -Dorg.gradle.internal.repository.initial.backoff=2000)
# Espelho do Maven Central antes do repo.maven.apache.org, que às vezes recusa o CI com 429 (ver o arquivo).
opts+=(--init-script "$(dirname "$0")/ci-maven-mirror.gradle")

for ((i = 1; i <= tentativas; i++)); do
  if ./gradlew --no-daemon "${opts[@]}" "$@" 2>&1 | tee gradle.log; then
    exit 0
  fi
  if ! grep -qE "status code (429|5[0-9][0-9])|Could not (GET|HEAD|download)|Failed to fetch maven artifact|Read timed out|Connection reset" gradle.log; then
    exit 1   # erro de verdade (compilação, teste, lint): não adianta repetir
  fi
  if ((i < tentativas)); then
    echo "::warning::Falha ao baixar dependências (tentativa $i de $tentativas). Nova tentativa em ${espera}s."
    sleep "$espera"
    espera=$((espera * 2))
  fi
done
echo "::error::Dependências não baixaram depois de $tentativas tentativas (servidor recusando ou fora do ar)."
exit 1
