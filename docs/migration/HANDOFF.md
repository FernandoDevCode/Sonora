# Sonora • Continuidade da migração

**23/12/2026 · B2, fases 3–6 implementadas para teste interno, fase 7 pendente · Windows**

Retomar pelo [guia](../../AGENTS.md), [plano](MASTER_PLAN.md) §§4–7 e [referência B1](BASELINE.md). Conferir Git antes de continuar. Branch local `feature/sonora-catalogs`, implementação `87b64e4bf00d017dc238ccc224e187622629a824`, base B1 `f1b21edc`. Sem push, release, alteração de versão ou escrita no N-Stop.

## APK e ambiente

- APK local `build/Sonora-B2-B7E8DAC9.apk` com SHA-256 `b7e8dac9eca85868e3027e7b742872eecfe69743813daaa089aeb299e5e6e1b4`. apksigner e aapt passaram para arm64-v8a, armeabi-v7a, x86 e x86_64.
- Metrolist Debug, standardDebug `com.metrolist.music.debug` 14.2.0 (157). Assinatura SHA-256 `bae2cee9e4d52d5f10c85ff84113fb7b6c4e399d3bf0d55290bc9a0f605797b0`, igual à base local. B1 guardado em `build/b1/sonora-b1.apk`. O B2 atualiza o debug compatível e migra o banco. Preservar backup, não reinstalar a base antiga sobre o banco 73.
- Gradle 9.9.3, SDK 37.2, NDK 30.0.16248370 e CMake 4.1.2 instalados. Usar Temurin 25.0.5.1+2 local. O JBR 25.0.4 falha na verificação de segurança. Não limpar build/b1.

```powershell
$env:JAVA_HOME=(Resolve-Path 'build/b1/jdk-25.0.5.1+2').Path
$env:GRADLE_OPTS="-Dorg.gradle.java.installations.auto-detect=false -Dorg.gradle.java.installations.paths=$env:JAVA_HOME"
.\gradlew.bat :androidApp:assembleStandardDebug --no-daemon --max-workers=2 '-Porg.gradle.java.installations.auto-detect=false' "-Porg.gradle.java.installations.paths=$env:JAVA_HOME"
```

## Mudanças e evidências

- Android exibe Tudo, YT Music e YouTube nos resultados. WEB em sessão anônima isolada, filtro de vídeos, continuação, deduplicação, cancelamento e nova tentativa por fonte. WEB_REMIX mantém os filtros nativos. Na prova JVM com o filtro WEB, a consulta NASA do B1 retornou 20 + 20 IDs distintos, HTTP 200. Nenhum deles apareceu na primeira resposta de vídeos WEB_REMIX. Não extrapolar para todo o catálogo.
- SongCatalog por seleção. YouTube usa o ID escolhido em áudio e vídeo, inclusive na pré-carga. Cache de resolução separado. Curtidas e fila usam a serialização existente. Banco 72 → 73 adiciona origem opcional por evento e entrada de playlist. Registros antigos permanecem sem origem.
- Build integrado de 13 min 23 s. Passaram SonoraCatalogTest (4), AndroidDatabaseMigrationTest (6, APIs 24/29/34) e SonoraExactVideoTest (1). Migração SQL 72 → 73 também conferida em memória. Escapes Compose, ktlint dos arquivos alterados e diff conferidos. Recompilação após formatação e teste de seleção Android passaram em 1 min 51 s.

## Próxima ação

Homologar no celular sem conta. Buscar um remix em YouTube, alternar áudio/vídeo, curtir, encerrar o processo e tocar pelas Curtidas. Repetir com YT Music, mesmo ID, fila e playlist mistas. Conferir histórico, avanço, cache frio/quente, downloads, SABR, falhas e conta opcional conforme §7. Registrar IDs, áudio audível, aparelho e rede. Sem evidência física, P0/P1 continuam pendentes. Sincronização remota e restauração completa ainda não homologadas. Não iniciar B3 antes da aprovação física de B2.
