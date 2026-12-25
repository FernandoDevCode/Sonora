# Sonora sobre Metrolist • Plano Mestre v2.0 • Revisão 1

**23 de dezembro de 2026 · Android primeiro · Documento de planejamento**

**Decisão central.** Criar o chip YouTube dentro do fork Sonora com a API pública do InnerTubeX. O Metrolist continua responsável pelo catálogo musical, player, fila, biblioteca, histórico, downloads e cache. O N-STOP fornece a referência visual. A v249 serve para comparar o comportamento do chip. Nenhum componente de backend do N-STOP entra no projeto.

**Primeiro marco.** No celular, sem conta, buscar um remix pelo YouTube, ouvi-lo, curtir, encerrar o processo, reabrir e tocar pelas Curtidas. O áudio precisa continuar sendo o do mesmo vídeo. Repetir com uma faixa do YT Music e com uma fila mista. Fernando aprovou o APK interno na fase 7 e autorizou o B3. A homologação completa fica no B6.

**Situação.** A auditoria estática identificou suporte na API e pontos de adaptação. Fernando confirmou o uso do Metrolist sem login no celular. A versão instalada não foi comparada com o commit do fork. A extensão do Sonora, a busca ao vivo e a reprodução do APK novo ainda precisam ser implementadas ou testadas.

## 1. Referências e limites

| Referência | Uso |
|---|---|
| [FernandoDevCode/Sonora • b897871889fd](https://github.com/FernandoDevCode/Sonora/tree/b897871889fdbc6ba1b8e1949120a9f0d88861fa) | Base da auditoria e único destino da implementação |
| [InnerTubeX • e1909869d447](https://github.com/MetrolistGroup/innertubex/tree/e1909869d447f6bc8b570f61c03070e61ea974bc) | Versão definida no [gradle.properties do fork](https://github.com/FernandoDevCode/Sonora/blob/b897871889fdbc6ba1b8e1949120a9f0d88861fa/gradle.properties) |
| [N-STOP](https://github.com/FernandoDevCode/N-STOP) | Fixar o commit visual na fase 0. Extrair componentes visuais desacoplados e recursos com atribuição |
| [N-STOP v249](https://github.com/FernandoDevCode/N-STOP/releases/tag/sonora-preview-v249-7097ba132c82) | Comparar seleção, lista, paginação, tratamento de falhas e fidelidade ao vídeo escolhido |
| [Metrolist original](https://github.com/MetrolistGroup/Metrolist) | Referência histórica de código e licença. Sem atualizações automáticas |

A v2.0 revoga a antiga exceção que permitia portar o backend da v249. Ficam excluídos seus clientes, interpretadores de respostas, busca universal, correspondência entre gravações, resolvedores, dependências de extração, autenticação, repositórios, serviços, filas, banco e cache. Se a v249 não funcionar hoje, usar o comportamento documentado como referência e registrar a divergência. O N-STOP permanece intacto.

## 2. O que a auditoria muda na implementação

| Achado no código auditado | Consequência para o Sonora |
|---|---|
| [Seleção de domínio](https://github.com/MetrolistGroup/innertubex/blob/e1909869d447f6bc8b570f61c03070e61ea974bc/src/commonMain/kotlin/com/metrolist/innertubex/InnerTube.kt#L546) e [search](https://github.com/MetrolistGroup/innertubex/blob/e1909869d447f6bc8b570f61c03070e61ea974bc/src/commonMain/kotlin/com/metrolist/innertubex/InnerTube.kt#L1487) aceitam clientes distintos | Usar WEB para YouTube e preservar WEB_REMIX para YT Music. Validar os parâmetros e respostas em rede real |
| [Busca do fork](https://github.com/FernandoDevCode/Sonora/blob/b897871889fdbc6ba1b8e1949120a9f0d88861fa/shared/src/commonMain/kotlin/com/metrolist/shared/api/YouTubeSearchOperations.kt#L107) e [paginação de alto nível](https://github.com/MetrolistGroup/innertubex/blob/e1909869d447f6bc8b570f61c03070e61ea974bc/src/commonMain/kotlin/com/metrolist/innertubex/pages/InnerTubePages.kt#L98) usam WEB_REMIX | Manter o filtro Vídeos dentro do catálogo musical. Criar leitura e continuação próprias para WEB |
| [Entrada por link](https://github.com/FernandoDevCode/Sonora/blob/b897871889fdbc6ba1b8e1949120a9f0d88861fa/androidApp/src/main/kotlin/com/metrolist/android/ui/screens/SearchScreen.kt#L278) e [resolução por ID](https://github.com/FernandoDevCode/Sonora/blob/b897871889fdbc6ba1b8e1949120a9f0d88861fa/androidApp/src/main/kotlin/com/metrolist/android/playback/MusicService.kt#L3755) já existem | Reutilizar o player. Medir cobertura real com conteúdo fora do catálogo musical |
| [Seleção de áudio](https://github.com/FernandoDevCode/Sonora/blob/b897871889fdbc6ba1b8e1949120a9f0d88861fa/androidApp/src/main/kotlin/com/metrolist/android/playback/AndroidAudioTrackSelection.kt#L168) pode procurar uma gravação correspondente | Aplicar a política de vídeo exato antes de qualquer consulta de equivalência, mesmo quando não houver cache |
| [Curtidas](https://github.com/FernandoDevCode/Sonora/blob/b897871889fdbc6ba1b8e1949120a9f0d88861fa/shared/src/commonMain/kotlin/com/metrolist/shared/state/SongLikeState.kt#L860) e [SongEntity](https://github.com/FernandoDevCode/Sonora/blob/b897871889fdbc6ba1b8e1949120a9f0d88861fa/shared/src/commonMain/kotlin/com/metrolist/shared/db/entities/SongEntity.kt) usam ID | Separar a identidade do conteúdo da intenção de reprodução. O campo isVideo não identifica o catálogo |

## 3. Execução em seis blocos

As 18 fases abaixo servem para conferir cobertura. Agrupar o trabalho por entrega reduz a repetição de auditorias e compilações. Um bloco pode envolver várias sessões e commits. Não assumir que seis blocos equivalem a seis cobranças ou que uma conversa precisa resolver um bloco inteiro.

| Bloco | Fases | Esforço sugerido | Entrega e condição de saída |
|---|---|---|---|
| B1 • Base e viabilidade | 0–2 | Alto | Build de referência e consulta WEB anônima com duas páginas. Se falhar, isolar a causa antes de criar a interface |
| B2 • Busca e reprodução | 3–7 | Extra alto nas decisões de player e dados | APK interno com três chips e persistência. Validação física 1 concluída para uso interno. Pendências dos P0 transferidas ao B6 |
| B3 • Fundação visual | 8–9 | Médio | Encerrado para uso interno. Fernando aprovou o APK `3F71EB9E` com tema, componentes, navegação e mini-player. Homologação completa no B6 |
| B4 • Telas | 10–13 | Alto | Encerrado para uso interno. Fernando aprovou o APK integrado `CCB84969` no celular na validação física 2 |
| B5 • Integração e qualidade | 14–15 | Alto | Encerrado para uso interno. Fernando aprovou o APK otimizado `C01D1B2E` no celular. Inventário no §5 e medições no §8. Homologação final no B6 |
| B6 • Homologação e distribuição | 16–17 | Extra alto na auditoria, médio na distribuição | Seis testes físicos do APK interno `1B29CB5C` aprovados. Revisão interna `5F91D67F` com correção das Curtidas no logout. Fase 16 encerrada internamente por decisão de Fernando. Fase 17A concluída no código e nos testes locais. Fase 17B concluída localmente. Chave definitiva criada, cópia externa sob responsabilidade de Fernando. 17D em preparação. Fernando testou a candidata pública `EBA6E5B4` para o Redmi Note 14. Pendências do §7 abertas. Manter validação física 3 antes da versão estável |

**Três avaliações no celular.** Na primeira, registrar se o remix continua idêntico ao tocar pelas Curtidas após encerrar o app. Na segunda, reunir as diferenças visuais em uma lista com capturas, incluindo telas pequenas e navegação. Na terceira, verificar instalação, atualização, reprodução e restauração no APK identificado pelo hash. Reutilizar dados de referência do B1 quando houver correspondência de versão e aparelho. Fazer testes adicionais se uma falha exigir.

### Como reduzir o custo de cada sessão

1. **Retomar.** Ler AGENTS.md aplicável e o resumo de continuidade. Conferir branch, status, último commit e diferenças locais. Ler as seções do plano e os arquivos relevantes à tarefa. Preservar alterações do usuário.
2. **Implementar.** Usar esforço baixo para documentação e recursos simples, médio para componentes isolados e alto para integração. Reservar esforço extra alto para concorrência, persistência, regressões complexas e revisão final. Ajustar conforme os controles disponíveis.
3. **Verificar.** Rodar primeiro o teste que cobre a mudança. Usar testes de respostas gravadas para o interpretador, migrações para o banco, compilação do módulo para Compose e testes de transição para a fila. Repetir a suíte mais ampla se houver impacto compartilhado. Não compilar APK por edição documental.
4. **Registrar.** Revisar o diff, separar commits coerentes e atualizar o resumo com resultados, pendências e próximo passo. Commit local, envio ao GitHub, integração e publicação são ações distintas. Executar apenas as autorizadas.
5. **Medir.** Registrar tempo de build, tentativas de CI, falhas repetidas e consumo da sessão quando disponível. Recalibrar após B2. Evitar estimar porcentagem de economia sem dados.

### Fases e critérios de conclusão

Cada fase fecha com evidência vinculada ao commit testado. O inventário visual pode avançar durante a prova funcional. A primeira compilação de teste mantém a interface básica do Metrolist e inclui apenas os controles necessários para validar os fluxos.

| Fase | Entrega | Evidência para avançar |
|---|---|---|
| 0 | Congelar referências, criar branch, revisar licenças, identificador, assinatura, versão, links e atualizador | Registrar SHAs, variante, estratégia de instalação e caminho de migração antes de alterar o app |
| 1 | Compilar o fork sem modificações e inventariar telas, funcionalidades, dependências e plataformas | APK de referência, capturas e medições no celular sem conta. Identificar falhas preexistentes |
| 2 | Provar a busca WEB com InnerTubeX sem conta | Uma consulta por conteúdo convencional retorna IDs e uma segunda página válida. Guardar respostas de teste sem dados pessoais |
| 3 | Criar chip YouTube, interpretador e coordenação dos três chips | Busca isolada, paginação, cancelamento e falha parcial aprovados. Comparar com a v249 |
| 4 | Reproduzir o vídeo exato no player nativo | Mesmo ID em áudio, vídeo, troca rápida e avanço automático. Sem procura de versão musical para o chip YouTube |
| 5 | Persistir origem e intenção de reprodução | Curtidas, histórico, fila e playlist mista sobrevivem ao encerramento do processo e à colisão de IDs |
| 6 | Validar Música/Vídeo, cache, downloads, SABR e conta opcional | Registro do caminho de reprodução efetivamente usado, testes com rede instável, sessão conectada e desconectada |
| 7 | Validar APK interno em aparelho físico | Aprovação de Fernando para iniciar o B3 após busca, reprodução, troca áudio/vídeo, uso sem conta, reabertura e Curtidas. Registrar limitações no HANDOFF |
| 8 | Aplicar identidade e componentes Sonora | Comparar temas, tipografia, ícones, efeitos, estados e acessibilidade com as capturas |
| 9 | Adaptar estrutura, navegação e mini-player | Voltar, teclado, rolagem, gestos, restauração e barras do sistema funcionam sem interromper a fila |
| 10 | Transportar Home e descoberta | Seções usam dados reais do Metrolist, inclusive com biblioteca vazia |
| 11 | Finalizar o visual da busca e dos resultados | Os três chips conservam o comportamento implementado nas fases 2 a 7 |
| 12 | Finalizar player, letras, fila e controles externos | Alternância correta por origem, sincronismo das letras e continuidade com tela bloqueada |
| 13 | Transportar biblioteca, álbuns, artistas e playlists | Toda ação de reprodução reutiliza a política de origem, inclusive após edição e reordenação |
| 14 | Integrar configurações, contas, importações e eventual migração | Inventário de plataformas suportadas, relatório de importação e restauração sem perda silenciosa |
| 15 | Auditar desempenho, acessibilidade, privacidade e compatibilidade | Comparar com a fase 1, validar Android 8, builds otimizadas e arquiteturas distribuídas |
| 16 | Homologar o APK completo | Executar P0-01 a P0-09 no APK integrado, corrigir falhas, repetir os casos afetados e concluir P1. Conferir paridade visual, atualização sobre instalação anterior compatível e ausência de backend legado |
| 17A | Desvincular serviços | Desativar servidores, telemetria, atualizações e integrações do Metrolist, inclusive após restauração. Preservar GPL e acesso direto ao YouTube. Verificar código, rede simulada e compilação local |
| 17B | Identidade e assinatura | Definir identificador Android próprio, revisar links e autoridades, decidir custódia e backup da chave definitiva fora do Git. Planejar transferência dos dados do pacote interno |
| 17C | Homologar a candidata | Gerar APK assinado, validar tráfego no Redmi Note 14 e concluir os testes pendentes do §7. O encerramento interno da fase 16 não aprova a publicação |
| 17D | Distribuir e manter | Somente com autorização, usar canais próprios, homologar a pré-release integrada, concluir P1 e documentar recuperação antes da estável |

## 4. Contrato de busca e reprodução

### Busca

- **YT Music** mantém operações, sugestões, histórico e filtros musicais do Metrolist. O filtro Vídeos continua disponível.
- **YouTube** usa a operação pública de busca com YouTubeClient.WEB e setLogin=false na prova inicial. Usar sessão isolada quando necessário. Preservar o contexto de visitante entre páginas e encerrar a sessão ao descartá-la.
- **Tudo** inicia as duas consultas em paralelo. Mostrar cada seção assim que chegar, com indicação de origem. Uma falha oferece nova tentativa só na seção afetada. Manter paginação, erro e posição de rolagem separados.
- Vincular respostas à consulta, fonte e geração atuais. Ao trocar texto ou chip, cancelar o trabalho obsoleto e ignorar respostas atrasadas. Deduplicar por origem e ID dentro de cada pesquisa. Evitar ciclos de continuação.
- Ler ID, título, canal, miniatura e duração. Aceitar metadados opcionais ausentes e identificar lives. Ignorar anúncios e itens não reproduzíveis. Distinguir lista legitimamente vazia de resposta incompatível. Cobrir ambos os casos com testes.

### Reprodução

| Origem | Modo de áudio | Modo de vídeo | Falha |
|---|---|---|---|
| YT Music | Música usa a gravação musical selecionada ou uma correspondência confirmada | Vídeo usa o clipe correspondente. Ao voltar, restaurar a faixa original | Se faltar clipe, manter a faixa. Se faltar gravação confirmada, identificar o áudio do vídeo como tal |
| YouTube | Áudio usa o próprio vídeo, inclusive efeitos, introduções e remix | Vídeo preserva o mesmo videoId e a posição, quando possível | Informar indisponibilidade e permitir nova tentativa. Nunca substituir por outra gravação |

Resolver imediatamente apenas a seleção ativa. Iniciar ao obter áudio, sem esperar outros resultados. Preparar a próxima faixa sob demanda. Ao tocar em outra faixa, cancelar a anterior e impedir que sua resposta, erro ou áudio sobrescreva a atual. Limitar tentativas e tempo de resolução. Tratar cancelamento separadamente de falha.

Aplicar a política também em [transições da fila](https://github.com/FernandoDevCode/Sonora/blob/b897871889fdbc6ba1b8e1949120a9f0d88861fa/androidApp/src/main/kotlin/com/metrolist/android/playback/AndroidQueueTransitions.kt#L375) e no [controlador de vídeo](https://github.com/FernandoDevCode/Sonora/blob/b897871889fdbc6ba1b8e1949120a9f0d88861fa/androidApp/src/main/kotlin/com/metrolist/android/playback/AndroidVideoModeController.kt#L399). Para música e clipe com durações diferentes, usar o mapeamento nativo quando disponível e verificar manualmente a retomada. Para vídeos convencionais, sair do modo de vídeo deve conservar o áudio do mesmo ID.

### Organização proposta do código

Concentrar a lógica portátil em shared. Usar YouTubeWebSearchOperations para rede, YouTubeWebSearchParser para respostas e CatalogSearchCoordinator para concorrência. Adaptar os modelos existentes antes de criar novos. Centralizar a decisão de reprodução e aplicá-la em cada plataforma. Os nomes são sugestões. Só propor mudanças no InnerTubeX se a prova revelar uma limitação reproduzível da API pública.

## 5. Biblioteca, contas e dados antigos

**Identidade.** Manter o ID nativo para resolver streams e sincronizar. Registrar a origem, o ID original e a política de reprodução por seleção salva. Distinguir o ID temporário do clipe do ID original da música. O modo atual pertence à sessão. Nunca pesquisar novamente por título para recuperar uma faixa salva.

**Regra proposta para IDs iguais.** Preservar uma curtida por ID, como no Metrolist. A curtida guarda a intenção da seleção que a criou. Reproduzir o mesmo ID por outro chip não reescreve essa preferência. Descurtir e curtir novamente define uma nova preferência. Fila, histórico e playlists mantêm a intenção por ocorrência, inclusive em repetições. Validar a regra na fase 5 antes de alterar o esquema do banco.

**Persistência.** Conferir banco, serialização das Curtidas, fila restaurada, downloads, backup e reconciliação remota. Testar migração de registros sem origem. Usar o comportamento nativo para registros antigos sem evidência de origem e manter a informação como desconhecida. Não inferir origem só por isVideo. Separar arquivos de áudio e vídeo no cache quando os formatos diferirem.

**Conta opcional.** Abrir, buscar, reproduzir conteúdo público disponível, curtir e criar playlists locais devem funcionar sem conta. Preservar as funções opcionais de histórico, importação e sincronização do Metrolist. Testar celular, PC e TV nos fluxos suportados. Restrições do serviço devem gerar uma explicação específica. Uma falha de rede não deve aparecer como exigência de login.

**Limite remoto.** Testar se o serviço conserva vídeo convencional e origem personalizada. Preservar a escolha local ao receber de volta o mesmo ID sem origem. Em dispositivo novo, documentar o que realmente foi recuperado. Se houver perda de intenção, oferecer restauração por backup compatível e declarar a limitação antes de anunciar paridade entre dispositivos.

**Instalação e migração.** O fork auditado usa com.metrolist.music e a v249 usa com.stash.app. Escolher entre instalação independente e continuidade compatível com a assinatura anterior na fase 0. Revisar versionCode, links de autenticação, provedores, widgets e destino de atualizações. Evitar sobrescrever o Metrolist durante os testes. Para dados antigos, avaliar exportação e importação separadas, com prévia, contagem de duplicatas e itens não recuperados. Preservar os originais. Não prometer reaproveitamento automático de downloads.

### Fase 14 • Dados e contas no Android

Inventário de caminhos implementados em [BackupRestoreScreen](../../androidApp/src/main/kotlin/com/metrolist/android/ui/screens/settings/BackupRestoreScreen.kt) e no [importador](../../shared/src/commonMain/kotlin/com/metrolist/shared/playlistimport/UnifiedPlaylistImporter.kt). A disponibilidade dos serviços externos depende da sessão, da região e do conteúdo. A fase 14 não homologou logins reais.

| Entrada | Destino e limites |
|---|---|
| Sem conta | Uso público, Curtidas e playlists locais. O menu da conta abre backup e restauração diretamente. Login do YouTube é opcional. |
| YouTube e YouTube Music | Links de playlists públicas. Criar ou editar playlists remotas exige conta e permissão. Conferir a origem após sincronizar em outro aparelho. |
| Spotify, Apple Music, Deezer, Tidal e Amazon Music | Links ou seleção por conta do provedor. A correspondência com o catálogo pode falhar ou apontar para outra versão. A autorização do provedor é separada da conta do YouTube. |
| CSV, TSV, M3U, M3U8, JSON e texto | Listas reconhecidas pelo parser. Conferir a prévia e o destino. O relatório da última importação concluída na sessão informa pedidos, correspondências, adições e diferenças. Itens não reconhecidos antes da preparação podem ficar fora desses totais. |
| Backups de outras bibliotecas | Famílias InnerTune (incluindo formatos compatíveis de OuterTune, ArchiveTune e VIVI Music), ViMusic/RiMusic, Kreate, SimpMusic, Prism e BitChord/Replay conforme o arquivo. A prévia conta IDs distintos elegíveis, existentes e ignorados. Os totais são relativos aos registros que o leitor conseguiu reconhecer. A mesclagem mantém ocorrências de playlist e informa contagens efetivas. Não recupera arquivos baixados, faixas locais, lives nem intenções de reprodução ausentes. |
| ZIP nativo | Exporta banco e configurações, inclusive dados sensíveis da conta. Guardar em local privado. Restaurar substitui os dados incluídos e reinicia o app. Validar a cópia antes de remover o original. Arquivos legados sem origem mantêm a política nativa. |
| N-Stop | Sem conversão direta do banco ou da conta. Avaliar uma cópia exportada em formato aceito. Não abrir nem modificar o banco original. |

**Limites.** A referência é o Android. O backup nativo usa um formato compartilhado, mas não houve homologação cruzada em PC, TV ou iOS. O servidor pode não preservar a escolha entre YouTube e YT Music. A sincronização própria continua adiada. O atualizador Android do upstream fica desabilitado até existir um canal de distribuição do Sonora. A fase 15 e a matriz do B6 continuam separadas.

## 6. Fidelidade visual e cobertura funcional

Montar um inventário por tela com captura original, captura do fork, ação real, estado vazio, carregamento, erro e resultado observado. Registrar cada recurso do Metrolist como preservado, redesenhado, adaptado, pendente ou removido por decisão explícita.

| Área | Cobertura mínima |
|---|---|
| Identidade | Nome, ícone, splash, fontes, cores, temas, capas dinâmicas, gradientes, vidro, desfoque, dimensões, animações, contraste e feedback tátil |
| Estrutura | Referência visual do StashScaffold, barra inferior, cabeçalhos, menus, painéis, gestos, teclado, rolagem e restauração |
| Home | Destaques, carrosséis, recentes, artistas, lançamentos, mixes, atalhos, atualização e personalização. Registrar seções sem equivalente e evitar dados fictícios |
| Busca | Sugestões, histórico, chips, destaques, capas, menus, paginação, mensagens de erro e troca de fonte |
| Player | Mini-player flutuante, capa, progresso, letras sincronizadas, curtir, playlist, fila, repetição, aleatório, temporizador, alternância e transições |
| Biblioteca e detalhes | Curtidas, filtros, ordenação, busca interna, histórico, downloads, editor de playlist, perfil de artista, discografia, relacionados e álbuns |
| Configurações | Áudio, vídeo, qualidade, armazenamento, cache, idiomas, contas, importações, backup, restauração, informações e atualizador do Sonora |
| Integrações | Inventariar widgets, Android Auto, Bluetooth, notificações, bloqueio, transmissão e recursos de áudio presentes na base. Verificar que continuam acessíveis |

Comparar capturas nas mesmas dimensões, temas e escalas de fonte. Exercitar texto longo, capa ausente, leitor de tela e navegação por gestos. Prever efeitos mais leves em hardware limitado. Preservar a compilação das demais plataformas ao modificar shared.

## 7. Matriz de homologação

Por decisão de Fernando, a aprovação física interna do B2 libera o B3. O B6 assume a validação integral dos nove P0, inclusive casos parcialmente cobertos em builds debug. P0 bloqueia a publicação e P1 deve ser concluído antes da versão estável. Registrar resultado por caso, aparelho, versão Android, rede, estado de conta, variante, commit e evidência.

| ID | Ensaio | Critério de aprovação |
|---|---|---|
| P0-01 | Instalação limpa sem conta, Wi-Fi e dados móveis | Ambas as fontes retornam resultados e reproduzem conteúdo público disponível com áudio audível e posição avançando |
| P0-02 | Buscar remix, cover, vídeo falado e vídeo sem equivalente musical | Título, canal e ID conferem. Áudio e vídeo conservam o mesmo ID, com e sem cache |
| P0-03 | Curtir em cada fonte, encerrar o processo e reabrir | Curtidas toca o conteúdo correto de ambas as fontes sem nova pesquisa textual nem espera indefinida |
| P0-04 | Mesmo ID nos dois catálogos, fila mista, histórico e playlist com repetições | A escolha da curtida permanece. Cada ocorrência respeita sua política inclusive no avanço automático |
| P0-05 | Música com clipe de duração diferente, música sem clipe e retorno à faixa | Restaurar a gravação original. Na ausência de clipe, manter o áudio e informar a limitação |
| P0-06 | Paginar, trocar de chip e induzir falha em uma fonte | A outra responde. Sem mistura de páginas, duplicação contínua ou respostas antigas |
| P0-07 | Selecionar dez itens rapidamente, interromper rede e tentar novamente | Só a última seleção pode assumir o player. Recuperação ou erro explícito com nova tentativa |
| P0-08 | Conectar conta opcional, importar quando suportado e desconectar | Busca e reprodução pública continuam sem conta. Curtidas locais preservadas |
| P0-09 | APK release otimizado, tela bloqueada, retorno ao app | Inicialização sem falha, áudio contínuo e controles coerentes. Registrar o ID solicitado e o efetivamente tocado |
| P1-01 | Live, vídeo longo, podcast, avanço e retomada | Respeitar capacidades do conteúdo e sinalizar limitações de duração ou avanço |
| P1-02 | Download interrompido, armazenamento cheio, modo avião e limpeza de cache | Retomada ou erro claro. Arquivos concluídos tocam offline sem perder Curtidas |
| P1-03 | Sessão de duas horas, troca de rede, renovação de stream e SABR | Sem falhas sistemáticas. Identificar protocolo observado. Se SABR não for exercitado, manter o caso pendente |
| P1-04 | Backup, restauração, sincronização, dados antigos e dispositivo novo | Comparar contagens, IDs e origens. Documentar limites remotos e confirmar recuperação local |
| P1-05 | Android 8 e versão recente, ABIs distribuídas, Bluetooth, ligação e foco de áudio | Sem fechamento na abertura. Pausa, retomada, player e controles externos funcionam |
| P1-06 | Atualização, capturas comparativas e paridade funcional | Preservar dados da versão compatível, revisar diferenças e justificar qualquer recurso removido |

Combinar testes automatizados de respostas gravadas, concorrência, banco e restauração com testes de rede e reprodução em aparelho físico. Uma URL resolvida, um botão de pausa ou testes unitários aprovados isoladamente não comprovam áudio audível. Nos registros de teste, omitir cookies, tokens, URLs temporárias e dados privados.

### B6 • Fase 16 • Evidências internas de 24/12/2026

Base local `dd59cbff` com alterações não commitadas. Android 17 API 37 x86_64 em cópia descartável, Wi-Fi virtual, rede móvel simulada e modo avião, sem conta nem saída de som. `standardDebug` otimizado (§8). Primeira rodada `D7CE7959`, revisão do download `1B29CB5C`. Capturas locais `build/Sonora-B6-<hash>-*.png`. O [HANDOFF](HANDOFF.md) identifica a última revisão interna. Fernando aprovou no celular os seis testes do APK interno `1B29CB5C` — áudio e vídeo nas duas fontes, Curtidas após reabrir, fila mista, download e reprodução offline, tela bloqueada e controles Bluetooth, desempenho geral. A tabela abaixo registra a rodada técnica anterior. Ainda falta homologar a release assinada.

| Caso | Evidência e limite |
|---|---|
| P0-01 | Instalação limpa, seleção de pt-BR e busca pública nas duas fontes. Conferir Wi-Fi físico, rede móvel e áudio audível. |
| P0-02 | Vídeo falado “Me at the zoo”, canal jawed. Mesmo ID público `jNQXAC9IVRw` pelo link da faixa em áudio e vídeo, posição mantida em ~12 s e imagem do vídeo exibida. Falta comparar ID efetivo do stream, remix e cover com e sem cache. |
| P0-03 | Após encerrar o processo em modo avião, a Curtida do YouTube permaneceu e o item baixado tocou com avanço de posição. Repetir no YT Music. |
| P0-04 | `SonoraMediaRatingTest` cobre a ocorrência correta por chave, reordenação, remoção e ID ambíguo. `SonoraCatalogTest` e `SonoraRestoreTest` cobrem colisão, histórico e repetições. Revalidar avanço automático em fila mista no aparelho. |
| P0-05 | Testes com áudio mais curto, ausência de correspondência, timeout e retorno condicionado ao ID. Falta testar clipe nativo real. |
| P0-06 | Resposta pública em Tudo e YouTube. Testes de cancelamento, falha, repetição de token, deduplicação e retentativa. No APK final, consulta NASA sem rede, retentativa independente por fonte na rede móvel simulada e nova página do YouTube. |
| P0-07 | Teste de dez gerações com ID repetido. Tentativa sem rede antes do download e retomada com rede restaurada. Repetir dez seleções reais. |
| P0-08 | Uso sem conta e importação testados. Corrigida perda de Curtidas anteriores ao login na saída. Testes simulados de sessão e troca de conta aprovados. Falta autenticação e sincronização reais. |
| P0-09 | No APK interno anterior, reprodução offline com tela apagada e Bluetooth aprovado no celular. Em 25/12/2026, standardRelease compilada e assinatura local de teste verificada, sem instalação por conflito com o pacote do Metrolist. O artefato anterior não deve ser instalado. Na 17B, pacote próprio e assinatura v2/v3 conferidos no APK local `EBA6E5B4`. Falta instalar e testar a candidata no Redmi Note 14. |
| P1-01 | Avanço e retomada em vídeo curto. Live, podcast e vídeo longo pendentes. |
| P1-02 | Testes de corrupção e limpeza de cache. APK final baixou no primeiro toque após aceitar notificações e reproduziu sem rede. Interrupção, retomada e falta de espaço simuladas em testes de 25/12. Falta conferir em uso real. |
| P1-03 | Pendente sessão contínua de duas horas com renovação, alternância de rede e protocolo observado. |
| P1-04 | Backup manual no B5 e testes de restauração em API 26/34. Faltam backup automático, sincronização e transferência entre aparelhos. |
| P1-05 | API 37 emulada, 4 ABIs empacotadas. Faltam Android 8 real, outras ABIs, Bluetooth, chamada e foco. |
| P1-06 | Atualizações B5 → B6 e 1B29CB5C → 5F91D67F mantiveram fila e duas Curtidas no AVD API 37. Verificar telas pequenas, fluidez e TalkBack no celular. Nenhuma referência conhecida ao backend N-Stop encontrada em código ou APK pela busca estática. |

### B6 • Fase 17C • Candidata de 25/12/2026

`build/Sonora-17C-EBA6E5B4.apk`, mesma assinatura e conteúdo da 17B. Roteiro local `build/Sonora-17C-Redmi.txt`. Identidade, SHA-256 e verificações no [HANDOFF](HANDOFF.md). Primeiro testar sem conta. Restaurar o ZIP somente depois dessa rodada, pois ele pode substituir os dados da instalação nova.

Registrar os resultados do Redmi separadamente das evidências internas. Medir os destinos de rede por aplicativo durante inicialização, busca, reprodução e restauração. Registrar apenas domínios e cenário, sem credenciais. Distinguir uso prolongado de comprovação do SABR. Manter pendentes as condições sem evidência, inclusive outras versões de Android e ABIs. Fernando autorizou a pré-release de teste 17C antes da homologação. A estável permanece bloqueada.

## 8. Medições, entrega e manutenção

- **Desempenho.** Medir na mesma rede e aparelho, com cache frio e quente. Registrar mediana e percentil 95 de inicialização, busca e primeiro áudio. Como metas iniciais de mediana, usar 3 s para cada etapa em conexão estável. Investigar aumento de RAM acima de 15% sobre o fork limpo. Comparar bateria, tráfego, quadros perdidos e memória após alternâncias repetidas. Reavaliar metas com a base medida.
### 17B • Identidade Android e continuidade

- Pacote de distribuição `io.github.fernandodevcode.sonora`. Debug usa `.debug` e benchmark usa `.benchmark`. O namespace Kotlin identifica as classes. Autoridades, ações e atalhos usam o pacote da variante. Links do app usam `sonora://`. Links antigos permanecem legíveis no parser local.
- A chave RSA 4096 do Sonora pertence a Fernando. Certificado SHA-256 `5156FA52CF815E9B57D2C427A7ED9E8E992702459DD1B563F723968491257578`, alias `sonora`. No PC, `%LOCALAPPDATA%\Sonora\Signing` fica restrito à conta Windows e a senha usa DPAPI. Nunca versionar ou enviar o material privado. A impressão digital pública deve permanecer igual em cada atualização.
- Em PowerShell 7, na raiz, usar [sonora-signing.ps1](../../scripts/sonora-signing.ps1) com `-Action Check`. A opção `-Action Sign` exige a Standard Release sem assinatura, confere o pacote e verifica o APK assinado. Usar o JDK local de B1 e Android Build Tools 36.0.0. Não entregar segredos da chave ao Gradle.
- **Antes de trocar de PC, reinstalar o Windows ou distribuir**, Fernando deve executar `.\scripts\sonora-signing.ps1 -Action Backup -Destination 'E:\Sonora-release.p12'` substituindo o caminho pelo de uma mídia segura fora do PC. Escolher uma senha única no terminal e guardá-la separadamente. O script reabre a cópia e compara o certificado. Copiar somente os arquivos protegidos por DPAPI não basta para outro PC. Em recuperação usar o PKCS12 exportado, a senha da cópia e o mesmo alias. Conferir a impressão digital e testar uma atualização antes de substituir o ambiente antigo. Sem a chave original, suspender a distribuição.
- **Transferência do APK interno.** A mudança de pacote cria outro espaço de dados. No app antigo `com.metrolist.music.debug`, exportar o backup completo para uma pasta privada fora dos dados do app. O ZIP pode conter credenciais. Não compartilhá-lo. Manter o app antigo instalado. Na 17C instalar a candidata ao lado, restaurar pelo seletor de arquivos, reabrir e conferir Curtidas das duas fontes, playlists e preferências. Verificar conta e acesso a arquivos, renovar permissões e baixar novamente a mídia offline se necessário. O ZIP não transporta o cache de áudio e vídeo. Em falha conservar o ZIP e voltar ao app antigo sem limpar seus dados.

### 17D • Distribuição e recuperação

Fernando testou a [pré-release 17C](https://github.com/FernandoDevCode/Sonora/releases/tag/sonora-17c-eba6e5b4) e aceitou adiar os ajustes visuais. Falta registrar os resultados por cenário do §7. A tag aponta para a base `adee230d`. Conservar o complemento de fontes e as instruções de compilação junto do APK. Os arquivos automáticos da tag isoladamente não reproduzem o app.

| Anexo conferido no GitHub e localmente | SHA-256 |
|---|---|
| Sonora-17C-EBA6E5B4.apk | `EBA6E5B4F65C0BC5BC944AC64AF7072B76BEE26F7CBA18196B2D804357E1C113` |
| Sonora-17C-fontes.zip | `2E73151F882597F6EEC830D7F03D8A1DC61F664C7980807C22CFDD2E0B9D470F` |

**CI de validação.** No workflow manual [Build Android](../../.github/workflows/build-android.yml), escolher a branch de desenvolvimento e a opção `release`. O job Sonora roda os testes de host e gera o APK sem assinatura. O artefato inclui o SHA do commit, informações do pacote e SHA-256 do APK sem assinatura. A chave de distribuição permanece no PC. Na comparação com a candidata assinada, verificar o conteúdo de cada arquivo do APK, descontando somente os metadados de assinatura. Investigar diferenças antes de promover um novo binário.

**Conferência local de 25/12/2026.** O commit `b0d6768a` consolida a implementação. A validação local produziu o APK sem assinatura `BB1C4B0A8DAAE53AB77CED4CE81CF5309BA3C575103F37845C11E314538E9656`. Dos 607 arquivos comparáveis com o APK público, 606 coincidem byte a byte. O único diferente, `META-INF/version-control-info.textproto`, registra a revisão Git anterior `dd59cbff` no APK público e `b0d6768a` no novo. Os três arquivos adicionais no APK público são metadados de assinatura. Isso não comprova a execução no GitHub Actions. Ao comparar outra compilação, verificar se a revisão embutida corresponde ao commit executado.

1. **Mesmo APK.** Concluir P0/P1, validar o tráfego, conferir o backup externo da chave e resolver a rastreabilidade do código e da CI conforme os critérios abaixo. Com autorização específica, editar a publicação existente no GitHub Releases e retirar a marca de pré-release. Preservar tag e anexos, conferir os dois hashes após a mudança. Quem já instalou essa candidata não precisa reinstalar.
2. **Novo APK.** Para alterações visuais ou funcionais, obter autorização para aumentar o versionCode acima de 157 e definir versão e tag próprias. Usar o mesmo pacote e certificado do §8. Testar a atualização sobre a 17C com backup privado, conferir biblioteca e repetir os casos afetados. Distribuir pelo GitHub Releases do Sonora somente após autorização. A instalação de atualizações é manual.
3. **Falha crítica.** Suspender a recomendação de instalação e registrar o problema na publicação mediante autorização. Preservar os artefatos, a base e o backup anterior. Preparar uma correção com versionCode superior ao maior já distribuído. Conferir migração e restauração em instalação de teste antes de orientar usuários. Evitar downgrade forçado, limpeza de dados ou desinstalação. Se faltar a chave, interromper a distribuição e recuperar a cópia conforme §8.

### Critérios de distribuição

- **Privacidade e distribuição.** Definir variante FOSS ou outra e documentar telemetria, permissões, componentes exportados e tratamento das credenciais. Revisar licenças, atribuições e dependências. Manter segredo de assinatura fora do repositório. Testar debug e release com a configuração de otimização escolhida.
- **Integridade do APK.** Gerar pelo GitHub Actions a partir de commit identificado. Vincular requisitos, testes e artefato. Conferir pacote, versão, assinatura, hash SHA-256, arquiteturas e instalação do arquivo baixado. Usar builds internas durante as fases iniciais. Publicar pré-release apenas com escopo integrado. Se o binário mudar após homologação, repetir os testes afetados.
- **Recuperação.** Guardar artefato anterior e backup compatível. Em regressão crítica, suspender a distribuição e preparar correção com versão superior. Testar restauração dos dados antes de recomendar qualquer reinstalação.
- **Atualizações.** Sem sincronização de código ou distribuição pelo Metrolist. Qualquer correção externa requer revisão manual em branch separada. Revisar diffs de busca, serialização, equivalência musical e fila. Repetir P0, conferir P1 afetados e validar as plataformas tocadas antes de integrar. Uma falha do cliente WEB deve permanecer isolada do YT Music.
- **Acompanhamento.** Para cada fase registrar responsável, status, commit, teste, evidência e pendência. Manter em docs/migration um plano mestre, decisões técnicas, inventário visual, matriz de testes e progresso quando o plano for versionado. A estimativa antiga de 39 dias úteis fica em revisão até a fase 7.

### B5 • Fase 15 • Candidato interno

- Usar `standardDebug` com `-PsonoraOptimizedDebug=true` e `-Pmetrolist.debug=false` (no PowerShell, entre aspas simples). Mantém pacote e chave internos, desliga depuração, usa R8 e redução de recursos com as regras de release. O build comum de desenvolvimento continua disponível. Hash no [HANDOFF](HANDOFF.md).
- Emulador API 37 x86_64, 2 GB, sem snapshot, tela de boas-vindas. B1 debug → B5 otimizado. Primeira abertura após limpar dados 20,46 → 3,12 s. Cinco aberturas após encerrar o processo, mantendo dados, mediana/p95 de `am start -W` 6,27/13,56 → 1,74/2,09 s. PSS mediano após 7 s 179,3 → 70,4 MiB. Cinco retomadas em memória 170/323 → 197/223 ms. O p95 representa o máximo dessas amostras. A diferença inclui o tipo de build e a carga do PC. Não extrapolar para a Home, áudio ou aparelho físico.
- Busca com cache aquecido no mesmo AVD, cinco consultas “Daft Punk” em Tudo, do comando Enter à primeira captura com a capa no bloco YouTube. Mediana/p95 2,32/2,88 s, incluindo captura via ADB. Após 15 trocas de chip, PSS 142,7 MiB. Quadros atrasados em 207/209 no Sonora e 39/44 ao rolar as Configurações. SwiftShader e cargas distintas limitam a comparação. Medir fluidez, busca fria, primeiro áudio, bateria e tráfego em aparelho.
- O Android bloqueia HTTP em claro. Todas as variantes Android usam relatores locais sem envio ao Sentry. Plugin de upload removido. Preferências protegidas, WebView e cópias automáticas ficam fora do backup do sistema. Tratar qualquer exportação manual como privada. Manter a decisão de variante pública e a revisão das atribuições para o B6.
- Mantidos acesso à rede e mídia, notificações, microfone para recursos de voz, Bluetooth, localização legada para descoberta e gravação legada. Atualizador desativado, sem permissões de instalação ou provedor Shizuku. Componentes externos incluem entrada e atalhos, interface de logs locais, reprodução, Auto, widgets, arte, botões de mídia e serviços do sistema. A entrada de logs abre a tela interna. Revisar a necessidade de exposição na distribuição.
- ARM de 32 e 64 bits inclui libopus. Em x86 e x86_64, usar o decodificador da plataforma conforme `opusDecoder`. Conferir cada ABI em execução no B6. O teste de restauração em API 26 não comprova a abertura do APK nesse sistema.

## 9. Decisões pendentes e primeira entrega

| Momento | Decisão | Evidência necessária |
|---|---|---|
| Fase 0 | Referência visual, identidade do pacote, variante e assinatura | Comparação de telas e estratégia segura para dados e instalações existentes |
| Fases 2–3 | Filtros WEB, continuação e formatos de vídeo suportados | Respostas reais anonimizadas, duas páginas e teste com conteúdo ausente do YT Music |
| Fase 5 | Estrutura definitiva de persistência | Teste de colisão de IDs, recuperação de Curtidas e migração dos registros antigos |
| Fases 6–7 | Limites de reprodução, sincronização e prazo revisado | Resultados por aparelho, conta, origem e protocolo observado |
| Fase 14 | Plataformas de importação e dados recuperáveis | Comparação entre exportação, importação e restauração |

**Primeiro APK integrado para avaliação, ao fim do B2.** APK interno com os três chips, player do Metrolist e persistência de origem. Acompanhar com uma tabela de IDs selecionados e reproduzidos, evidências parciais dos P0 e falhas conhecidas. Se a busca WEB falhar, distinguir erro de transporte, resposta, interpretação e paginação. Se a reprodução falhar, comparar o mesmo ID pela entrada de link e pelo chip. Corrigir a camada responsável antes de ampliar o escopo.

## 10. Ambiente local e continuidade

### Preparação no Windows

Usar o PowerShell nativo e uma pasta persistente, por exemplo C:\Users\F\Dev. Manter os clones lado a lado. Verificar git --version antes de começar. Executar as clonagens somente se as pastas correspondentes ainda não existirem.

```powershell
$base = Join-Path $HOME 'Dev'
New-Item -ItemType Directory -Force -Path $base | Out-Null
Set-Location $base
git clone https://github.com/FernandoDevCode/Sonora.git
git clone https://github.com/FernandoDevCode/N-STOP.git
git -C .\Sonora remote -v
git -C .\N-STOP remote -v
git -C .\Sonora status -sb
git -C .\N-STOP rev-parse HEAD
```

No aplicativo desktop, abrir Sonora como pasta local do Codex. Para consultar o irmão N-STOP, conceder acesso de leitura quando necessário ou abrir a pasta Dev dedicada aos dois clones. Nesse segundo caso, entrar em Sonora antes de executar Git ou Gradle. Tratar N-STOP como referência em todas as tarefas. Não criar repositório Git na pasta pai. O clone de InnerTubeX é opcional.

Guardar este arquivo no clone como docs/migration/MASTER_PLAN.md. Conferir se já há um plano versionado antes de copiar. Registrar diferenças entre HEAD e a base auditada sem redefinir a branch. Ler instruções existentes antes de editar.

### Git e documentação

- Usar a branch padrão como base estável. Criar uma branch curta por mudança coerente, começando por feature/sonora-baseline. Usar develop apenas se houver vários trabalhos simultâneos que precisem de integração conjunta. Registrar o SHA de referência visual. Não enviar alterações ao N-STOP.
- Na raiz de Sonora, manter AGENTS.md com limites, módulos, comandos verificados e critérios de conclusão. Preservar instruções já existentes. Em docs/migration, começar com MASTER_PLAN.md e HANDOFF.md. Criar documentos separados de arquitetura, mapa de código, decisões, progresso, testes e problemas conhecidos apenas quando o volume justificar. Evitar repetir o mesmo estado em vários arquivos.
- Resumo de continuidade sugerido, limitado a uma página. Usar o último commit de implementação como referência e conferir o HEAD atual ao retomar.

```markdown
## Bloco e fase
## Branch e último commit de implementação
## Entrega concluída e arquivos relevantes
## Testes executados e resultados
## Pendências, bloqueios e avaliação no celular
## Próxima ação verificável
```

### Compilação e integração contínua

- Com 8 GB de RAM, começar sem emulador, com um build por vez. Verificar JDK 21, SDK e componentes Android requeridos pelo commit. Usar o Gradle Wrapper do repositório. Executar .\gradlew.bat --version e depois .\gradlew.bat :androidApp:tasks --all --max-workers=2 para descobrir variantes. Ajustar o paralelismo conforme memória e duração reais.
- Preservar caches e builds incrementais. Evitar clean por rotina. Manter local.properties, credenciais e chaves de assinatura fora dos commits. Se o ambiente local não comportar o build, usar CI para a compilação pesada e registrar a limitação.
- Revisar os workflows existentes antes de adicionar outros. Usar cache do Gradle, filtros de caminhos e cancelamento de execuções substituídas da mesma branch de desenvolvimento. Não cancelar publicação em andamento. Mudanças em shared, plugins ou dependências exigem validação mais ampla.
- Guardar APKs intermediários como artefatos internos identificados pelo SHA. Concentrar testes físicos em B2, B4 e B6. Não publicar releases parciais. Conferir permissões e identidade da assinatura antes da distribuição.
