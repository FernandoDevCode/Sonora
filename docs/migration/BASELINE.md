# B1 • Referência Android sem alterações

Base Sonora `adee230d07feb7ae4d24595f122e485f326e005b`. Referência visual N-Stop `afa4fbd73242ead19b8596a52c2db490a38df074`. Inventário de código para a fase 1. Todos os fluxos abaixo aguardam capturas e medição no aparelho sem conta.

## Instalação e dados

Usar standardDebug com chave de depuração e sufixo `.debug` para separar a base do Metrolist estável e de `com.stash.app`. Antes da instalação, comparar pacote e certificado com qualquer debug já instalado. Preservar os dados e evitar desinstalação. Não assumir que builds locais e de CI compartilham chave. A identidade de distribuição depende de decisão posterior. Avaliar importação por cópia com prévia e contagens, sem migrar downloads automaticamente.

No [manifesto](../../androidApp/src/main/AndroidManifest.xml), fileprovider, media-artwork e shizuku usam o applicationId. Os esquemas metrolist, metrolist-auth e vnd.youtube podem disputar abertura com outros apps. Testar login, links, Listen Together e widgets após definir a identidade. O atualizador standard ainda aponta ao upstream. Não aplicar atualizações dele ao fork.

## Cobertura para comparação

| Área em [screens](../../androidApp/src/main/kotlin/com/metrolist/android/ui/screens) | Exercício no aparelho |
|---|---|
| Home, HomeSection, Browse | Abrir com biblioteca vazia, atualizar e navegar em seções |
| Search, Recognition e histórico de reconhecimento | Registrar sugestões, filtros musicais, erro de rede e retomada |
| Artist, AboutArtist, Album, Playlist, AutoPlaylist | Abrir detalhes, menus, iniciar fila e voltar |
| Library, Downloads, History, Podcast e PodcastLibrary | Conferir Curtidas após reiniciar, filtros e acesso offline |
| Player e DeviceConnect | Medir primeiro áudio, conferir fila, letras, troca de modo e bloqueio |
| Settings, Login e Integrations | Conferir acesso sem conta, backup, importação, armazenamento, Android Auto e Listen Together |

Em cada área registrar tema, escala, dimensões, carregamento, vazio, erro e resultado real. Medir inicialização, busca e primeiro áudio com cache frio e quente na mesma rede. Guardar amostras para mediana e p95 conforme o [plano](MASTER_PLAN.md).

## Dependências e atribuições

O [projeto](../../settings.gradle.kts) inclui androidApp, desktopApp, shared, listenTogetherProto e opusDecoder. shared também tem fontes iOS e JVM compartilhadas. Preservar o InnerTubeX fixado, metroproto e libopus nos commits da base.

Manter a [GPLv3](../../LICENSE), os avisos do upstream, a [licença Apache 2.0 dos símbolos](../../assets/material-symbols/LICENSE), os [créditos e condições de redistribuição de libopus](../../opusDecoder/src/main/resources/META-INF/LICENSE-libopus.txt) e os [avisos embarcados](../../shared/src/commonMain/composeResources/files/licenses). Conferir o conteúdo do pacote final e a atribuição de cada recurso visual antes de distribuí-lo.

## Prova anônima de paginação

Em 23/12/2026, um processo JVM isolado usou InnerTubeX desktop `e1909869d447f6bc8b570f61c03070e61ea974bc` com Ktor OkHttp 3.6.2, sem cookies nem conta. A chamada pública `InnerTube.search(YouTubeClient.WEB, query = "NASA Perseverance rover landing press conference", setLogin = false)` retornou HTTP 200. Em `twoColumnSearchResultsRenderer.primaryContents.sectionListRenderer.contents`, a prova leu os vídeos diretos de `itemSectionRenderer.contents` e a continuação de `continuationItemRenderer.continuationEndpoint.continuationCommand.token`.

Na mesma instância, a prova atribuiu `responseContext.visitorData` a `visitorData` e repetiu a chamada com `continuation`, sem query e com login desativado. HTTP 200 em `onResponseReceivedCommands[].appendContinuationItemsAction.continuationItems`. A sessão foi encerrada. A [primeira página](web-page1.json) e a [segunda página](web-page2.json) contêm 20 IDs cada, 40 distintos. As amostras preservam só ID, título e duração. A ordem pode variar.

O resultado comprova paginação para essa consulta sem filtros. A ausência no YT Music, a cobertura de outros formatos e a reprodução no Android ainda precisam de teste.
