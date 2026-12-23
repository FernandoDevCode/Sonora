# Sonora • Guia de execução

Fork do Metrolist, Android primeiro. Responda a Fernando em pt-BR. Trabalhe no clone Sonora. O N-Stop é referência visual somente para leitura, inclusive se houver alterações locais.

## Comece pelo pedido

- Em dúvidas e revisões, responda sem alterar arquivos. Para implementar, confira a raiz Git, `git status -sb` e as instruções do diretório afetado. Preserve o trabalho existente.
- Ao retomar, consulte `docs/migration/HANDOFF.md` se existir e confira o estado real com Git. Na primeira preparação, leia o [plano](docs/migration/MASTER_PLAN.md). Depois, consulte só as seções necessárias. O pedido atual define o escopo.
- Plano §3 para blocos e critérios de saída, §4 busca e player, §5 dados e contas, §6 telas, §7 testes, §§8–10 entrega e ambiente. Um bloco pode ter vários commits. Não avance além da entrega pedida.
- Localize símbolos com `git grep -n` ou `rg` por módulo. Leia os trechos relevantes e seus chamadores. Amplie se houver dependências, mudança de contrato ou evidência contraditória. Use GitHub para informações remotas. Evite reler arquivos inteiros, imprimir logs completos e repetir auditorias sem mudança relevante.
- Execute e verifique o que estiver autorizado. Pergunte apenas por decisões que afetem o resultado e que o código e o plano não resolvam. Se algo bloquear, avance no restante e indique a causa.

## Contratos do Sonora

- Metrolist mantém player, fila, SABR, cache, downloads, banco e sincronização. Preserve o login opcional e o uso público sem conta. Nenhum backend do N-STOP, inclusive da v249.
- YT Music mantém WEB_REMIX e Música/Vídeo nativos. YouTube convencional usa WEB e o ID exato em Áudio/Vídeo. Não procurar outra gravação nesse caminho. Validar respostas e paginação reais antes de declarar suporte. Em Tudo, isole erros, paginação e cancelamento por fonte.
- Resolva primeiro a seleção ativa. Descarte respostas obsoletas, prepare a próxima sob demanda e encerre falhas com erro recuperável. Confira avanço automático, cache e troca de modo além do clique inicial.
- Preserve origem e intenção por seleção, inclusive nas Curtidas após reiniciar, histórico e filas mistas. `isVideo` não identifica o catálogo. Trate colisões de ID conforme §5. Não refaça busca textual para tocar item salvo. Verifique migração e restauração antes de alterar persistência.
- Não iniciar a migração visual completa antes da aprovação física de B2. A interface Sonora é parte do escopo do fork. Preserve recursos e atribuições do upstream.

## Onde trabalhar

- `shared/src/commonMain` para lógica portátil, modelos e persistência. Busca em `YouTubeSearchOperations`, Curtidas em `SongLikeState`. HTTP/SABR JVM em `jvmSharedMain`. InnerTubeX é externo. Evite dependências Android em código compartilhado.
- `androidApp` para integração Android. Ao mudar seleção, confira `MusicService`, `AndroidAudioTrackSelection`, `AndroidQueueTransitions` e `AndroidVideoModeController`. Reutilize componentes e configurações existentes.
- Texto de UI pelo catálogo inglês em `shared/src/commonMain/composeResources/values/strings.xml`. Traduções via Crowdin. Use recursos Compose, localidade do sistema ou escolhida, `PreferenceKeys.kt`, `Settings.shared` e `MetrolistIcons`. Siga o estilo local e use imports.
- Consulte [documentação técnica](docs/README.md) conforme o módulo. Preserve plataformas afetadas e contratos de protocolo. Não edite o submódulo metroproto.

## Verificação proporcional

- Documentação apenas → confira links e `git diff --check`. Para código, valide primeiro a menor unidade afetada, formate só o Kotlin alterado e amplie conforme [checks](docs/checks.md) antes da revisão. Não repita uma execução idêntica sem hipótese nova.
- Windows com 8 GB → use `.\gradlew.bat`, um build por vez, comece com `--max-workers=2`. Reutilize caches. Evite clean e emulador por rotina. Exemplos de tarefas independentes para a variante standard:
  - Lógica compartilhada no host Android → `:shared:testAndroidHostTest`
  - Integração Android → `:androidApp:testStandardDebugUnitTest`
  - APK debug → `:androidApp:assembleStandardDebug`
- Prefira casos de regressão que detectem perda de dados, respostas incompatíveis ou seleção errada. Use amostras sanitizadas. Investigue testes quebrados antes de mudar expectativas. Nunca apague testes para deixar o build verde.
- Testes de rede real são opt-in, fora da CI. Build verde não comprova áudio. Separe análise estática, teste automatizado e validação física. Exija evidência para marcar P0/P1. Não exponha credenciais ou dados privados nos logs.

## Encerramento

- Confira diff, arquivos novos, segredos e escopo. Commits autorizados seguem Conventional Commits e incluem apenas arquivos pertinentes. Não altere versão, publique, faça push, merge ou reescreva histórico sem autorização para a ação. Nunca force push na main.
- Para PR, confira diff contra a base, regras de contribuição, referência de issue quando aplicável e declaração `AI usage:` com modelos conhecidos. Verifique a CI após envio. Não invente resultados.
- Ao concluir trabalho relevante de migração, atualize o HANDOFF em até uma página com bloco, branch, referência de implementação, mudanças, testes, pendências e próxima ação. Substitua estado obsoleto. Evite duplicar plano, diff e histórico. Não gere documentação por pergunta avulsa.
- Resuma o resultado, verificações e limitações reais. Se houver falha, mostre tarefa, causa e trecho mínimo útil.
