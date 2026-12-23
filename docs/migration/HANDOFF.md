# Sonora • Continuidade da migração

**23/12/2026 · B1 · Windows · feature/sonora-baseline**

Retomar pelo [guia](../../AGENTS.md), pelo [plano](MASTER_PLAN.md) §§3 e 10 e pela [referência com inventário e prova WEB](BASELINE.md). Conferir HEAD e status. Sem alterações no aplicativo.

## Base e permissões

- Base `adee230d07feb7ae4d24595f122e485f326e005b` igual à main consultada. Desde `b897871889fd` só documentação. Evidências locais em `0b08377e`. N-Stop lido sem escrita em `codex/sonora-search-quality`, SHA `afa4fbd73242ead19b8596a52c2db490a38df074`, status limpo na consulta.
- Leitura e escrita no Sonora confirmadas. O sandbox ainda restringe refs, leitura do irmão e HTTPS. Aprovação sob demanda funcionou para branch, commit, leitura e rede. Sem push ou release.
- Wrapper 9.9.3, metroproto `c65557e9` e libopus `a8b2545e` inicializados. SDK local com plataforma 37.2, cmdline-tools, NDK 30.0.16248370 e CMake 4.1.2 instalados. Preservar local.properties ignorado, caches e JDK local. Um build por vez, sem emulador.

## Execução

O JBR 25.0.4 falhou na exigência de segurança de build.gradle.kts:22. Temurin 25.0.5.1+2 conferido por SHA-256 em build/b1, ignorado pelo Git. Usar processo novo para evitar daemon antigo. `:androidApp:tasks --all` passou em 1 min 47 s.

```powershell
$env:JAVA_HOME=(Resolve-Path 'build/b1/jdk-25.0.5.1+2').Path
$env:GRADLE_OPTS="-Dorg.gradle.java.installations.auto-detect=false -Dorg.gradle.java.installations.paths=$env:JAVA_HOME"
.\gradlew.bat :androidApp:assembleStandardDebug --no-daemon --max-workers=2 '-Porg.gradle.java.installations.auto-detect=false' "-Porg.gradle.java.installations.paths=$env:JAVA_HOME"
```

- Fase 2 em JVM isolada, projeto temporário em `build/b1`. InnerTubeX WEB sem login, duas respostas HTTP 200 em uma sessão, 20 + 20 IDs distintos conferidos, amostras sanitizadas no commit de evidências. Execução Gradle de 45 s. Não extrapolar para outros formatos ou áudio. Validação de escapes Compose e três testes de coleta de APK já haviam passado.
- Fase 1 local aprovada na compilação em 21 min 16 s, 95 tarefas, avisos Kotlin preexistentes. APK em `androidApp/build/outputs/apk/standard/debug/androidApp-standard-debug.apk`. aapt confirmou `com.metrolist.music.debug` 14.2.0 (157), arm64-v8a, armeabi-v7a, x86 e x86_64. apksigner verify passou.
- SHA-256 APK `50a0ee8bdd2d66744d7d2755e525993a123def7a18b0c26be5e2571000d08cbe`. Certificado debug `bae2cee9e4d52d5f10c85ff84113fb7b6c4e399d3bf0d55290bc9a0f605797b0`.
- [Build Android debug](https://github.com/FernandoDevCode/Sonora/actions/runs/51404546389) da base ainda na fila Blacksmith na última consulta. Conferir antes de qualquer novo disparo.

## Próxima ação

Build e paginação do B1 comprovados localmente. Faltam capturas e medições sem conta no celular. Conferir certificado antes de instalar e preservar dados. Não houve instalação do APK, homologação de áudio ou aprovação P0/P1. Definir pacote, variante e assinatura de distribuição antes de mudar a identidade. No início de B2, confirmar conteúdo ausente no YT Music, filtros e formatos WEB. Preservar o ID exato antes de procurar equivalências. Sem migração visual completa até a aprovação física de B2.
