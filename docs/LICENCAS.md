# Licença do Finan+

Finan+ — Copyright (C) 2026 Juscelino Be

Finan+ é **software livre**, distribuído sob a **GNU General Public License, versão 3 ou (a seu critério) qualquer versão posterior** (`GPL-3.0-or-later`). O texto completo está em [`LICENSE`](../LICENSE) e também dentro do app, em *Ajustes › Sobre › Licença*.

Na prática:
- Qualquer pessoa pode usar, estudar, copiar, modificar e redistribuir o Finan+.
- Quem distribuir o app ou uma versão modificada precisa manter a mesma licença e **disponibilizar o código-fonte**, incluindo as modificações.
- O programa é fornecido **sem garantia**.

Cada arquivo de código traz no topo o aviso de copyright e o identificador `SPDX-License-Identifier: GPL-3.0-or-later`.

> **Ao publicar** (Play Store, F-Droid ou APK em site), informe onde está o código-fonte, por exemplo o link de um repositório público. É uma exigência da GPL para quem distribui o app.

## Componentes de terceiros e atribuições

O app inclui bibliotecas de terceiros, todas software livre e compatíveis com a GPL-3.0-or-later:

- **AndroidX / Jetpack** (Compose, Glance, WorkManager, Biometric e outras) e **Kotlin** (biblioteca padrão, kotlinx.coroutines): Apache 2.0. O Glance traz uma cópia do Protocol Buffers (BSD-3-Clause).
- **Leitura de faturas em PDF:** [PdfBox-Android](https://github.com/TomRoush/PdfBox-Android) (adaptação do Apache PDFBox por Tom Roush), Apache 2.0, que traz **Bouncy Castle** (MIT), métricas de fontes e CMaps da Adobe, a fonte Liberation Sans (SIL OFL 1.1) e dados Unicode.
- **Ícones:** Phosphor Icons, © Phosphor Icons, MIT (convertidos para VectorDrawable, ver [`third_party/phosphor/`](../third_party/phosphor/) e [ICONES.md](design/ICONES.md)).

Lista completa, com versões, origens e obrigações: [`THIRD_PARTY_NOTICES.md`](../THIRD_PARTY_NOTICES.md). Textos originais das licenças e NOTICE: [`third_party/licenses/`](../third_party/licenses/). Os testes usam ainda JUnit (EPL 1.0), Robolectric e Roborazzi, que não entram no APK.

**Ícone do app (F+):** desenho próprio do Finan+, sob a mesma licença GPL-3.0-or-later. Fontes em vetor em [`docs/icone/`](icone/).

## Como consultar as licenças

- **No app (sem internet):** *Ajustes › Sobre* › *Ver licença completa (GNU GPL v3)*, *Ver avisos de terceiros* e *Ver licença Apache 2.0*.
- **No código:** [`LICENSE`](../LICENSE), [`THIRD_PARTY_NOTICES.md`](../THIRD_PARTY_NOTICES.md) e [`third_party/`](../third_party/).
- **SBOM:** cada execução de *Actions › Auditoria de licenças* gera o `sbom.json` (CycloneDX) com as dependências resolvidas, no artefato `auditoria-licencas`.

## Contribuições

Contribuições são bem-vindas por *pull request*. Ao contribuir, você concorda que o seu código seja distribuído sob a `GPL-3.0-or-later`, a mesma licença do projeto, e declara que tem o direito de enviá-lo. Arquivos novos levam o cabeçalho de copyright e `SPDX-License-Identifier: GPL-3.0-or-later`.

Para **dependências ou recursos de terceiros** (bibliotecas, ícones, fontes, código copiado ou adaptado):
1. Só licenças compatíveis com a GPL-3.0-or-later e sem telemetria ou serviços externos.
2. Confira a licença e o NOTICE na fonte original e acrescente o componente em [`THIRD_PARTY_NOTICES.md`](../THIRD_PARTY_NOTICES.md), em [`app/src/main/assets/licenca/TERCEIROS.txt`](../app/src/main/assets/licenca/TERCEIROS.txt) e uma regra em [`third_party/license-policy.json`](../third_party/license-policy.json).
3. O workflow *Auditoria de licenças* falha enquanto isso não for feito. Para rodar no seu computador: `./gradlew --init-script tools/license-audit/audit.init.gradle.kts :app:cyclonedxDirectBom :app:finanResolvedDependencies` e depois `python3 tools/license-audit/check_licenses.py`.

## Relatar um problema de licenciamento

Abra uma *issue* em [Issues](https://github.com/finanplus-web/finan_plus_android/issues) com o título começando por **[licença]**, indicando o arquivo ou a dependência e a fonte da informação (link do projeto original, licença, NOTICE). Problemas confirmados são corrigidos com prioridade.
