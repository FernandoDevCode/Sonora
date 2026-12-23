# Sonora sobre Metrolist • Plano Mestre v2.0 • Revisão 1

**23 de dezembro de 2026 · Android primeiro · Documento de planejamento**

**Decisão central.** Criar o chip YouTube dentro do fork Sonora com a API pública do InnerTubeX. O Metrolist continua responsável pelo catálogo musical, player, fila, biblioteca, histórico, downloads e cache. O N-STOP fornece a referência visual. A v249 serve para comparar o comportamento do chip. Nenhum componente de backend do N-STOP entra no projeto.

**Primeiro marco.** No celular, sem conta, buscar um remix pelo YouTube, ouvi-lo, curtir, encerrar o processo, reabrir e tocar pelas Curtidas. O áudio precisa continuar sendo o do mesmo vídeo. Repetir com uma faixa do YT Music e com uma fila mista. A migração visual completa começa após a homologação funcional da fase 7.

**Situação.** A auditoria estática identificou suporte na API e pontos de adaptação. Fernando confirmou o uso do Metrolist sem login no celular. A versão instalada não foi comparada com o commit do fork. A extensão do Sonora, a busca ao vivo e a reprodução do APK novo ainda precisam ser implementadas ou testadas.

## 1. Referências e limites

| Referência | Uso |
|---|---|
| [FernandoDevCode/Sonora • b897871889fd](https://github.com/FernandoDevCode/Sonora/tree/b897871889fdbc6ba1b8e1949120a9f0d88861fa) | Base da auditoria e único destino da implementação |
| [InnerTubeX • e1909869d447](https://github.com/MetrolistGroup/innertubex/tree/e1909869d447f6bc8b570f61c03070e61ea974bc) | Versão definida no [gradle.properties do fork](https://github.com/FernandoDevCode/Sonora/blob/b897871889fdbc6ba1b8e1949120a9f0d88861fa/gradle.properties) |
| [N-STOP](https://github.com/FernandoDevCode/N-STOP) | Fixar o commit visual na fase 0. Extrair componentes visuais desacoplados e recursos com atribuição |
| [N-STOP v249](https://github.com/FernandoDevCode/N-STOP/releases/tag/sonora-preview-v249-7097ba132c82) | Comparar seleção, lista, paginação, tratamento de falhas e fidelidade ao vídeo escolhido |
| [Metrolist original](https://github.com/MetrolistGroup/Metrolist) | Comparar comportamento e incorporar futuras correções em branch de integração |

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
| B2 • Busca e reprodução | 3–7 | Extra alto nas decisões de player e dados | APK interno com três chips e persistência. Validação física 1 com todos os P0 antes da skin |
| B3 • Fundação visual | 8–9 | Médio | Tema, componentes, navegação e mini-player. Comparar capturas e verificar continuidade do áudio |
| B4 • Telas | 10–13 | Alto | APK integrado. Validação física 2 de aparência, gestos, biblioteca e player antes dos ajustes finais |
| B5 • Integração e qualidade | 14–15 | Alto | Candidato completo com configurações, compatibilidade, desempenho e limites de sincronização registrados |
| B6 • Homologação e distribuição | 16–17 | Extra alto na auditoria, médio na distribuição | Repetir P0, fechar P1 e conferir o APK assinado. Validação física 3 do artefato entregue antes da versão estável |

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
| 7 | Homologar APK interno em aparelho físico | Todos os testes P0 da seção 7 aprovados, com áudio audível. Se houver falha, corrigir e repetir antes da migração visual |
| 8 | Aplicar identidade e componentes Sonora | Comparar temas, tipografia, ícones, efeitos, estados e acessibilidade com as capturas |
| 9 | Adaptar estrutura, navegação e mini-player | Voltar, teclado, rolagem, gestos, restauração e barras do sistema funcionam sem interromper a fila |
| 10 | Transportar Home e descoberta | Seções usam dados reais do Metrolist, inclusive com biblioteca vazia |
| 11 | Finalizar o visual da busca e dos resultados | Os três chips conservam o comportamento homologado nas fases 2 a 7 |
| 12 | Finalizar player, letras, fila e controles externos | Alternância correta por origem, sincronismo das letras e continuidade com tela bloqueada |
| 13 | Transportar biblioteca, álbuns, artistas e playlists | Toda ação de reprodução reutiliza a política de origem, inclusive após edição e reordenação |
| 14 | Integrar configurações, contas, importações e eventual migração | Inventário de plataformas suportadas, relatório de importação e restauração sem perda silenciosa |
| 15 | Auditar desempenho, acessibilidade, privacidade e compatibilidade | Comparar com a fase 1, validar Android 8, builds otimizadas e arquiteturas distribuídas |
| 16 | Homologar o APK completo | Repetir P0 e concluir P1. Conferir paridade visual, atualização sobre instalação anterior compatível e ausência de backend legado |
| 17 | Distribuir e manter | Pré-release integrada, homologação física do artefato publicado, versão estável e procedimento de recuperação documentado |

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

P0 bloqueia a migração visual completa e a publicação. P1 deve ser concluído antes da versão estável. Todos os testes do novo Sonora começam pendentes. Registrar resultado por caso, aparelho, versão Android, rede, estado de conta, variante, commit e evidência.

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

## 8. Medições, entrega e manutenção

- **Desempenho.** Medir na mesma rede e aparelho, com cache frio e quente. Registrar mediana e percentil 95 de inicialização, busca e primeiro áudio. Como metas iniciais de mediana, usar 3 s para cada etapa em conexão estável. Investigar aumento de RAM acima de 15% sobre o fork limpo. Comparar bateria, tráfego, quadros perdidos e memória após alternâncias repetidas. Reavaliar metas com a base medida.
- **Privacidade e distribuição.** Definir variante FOSS ou outra e documentar telemetria, permissões, componentes exportados e tratamento das credenciais. Revisar licenças, atribuições e dependências. Manter segredo de assinatura fora do repositório. Testar debug e release com a configuração de otimização escolhida.
- **Integridade do APK.** Gerar pelo GitHub Actions a partir de commit identificado. Vincular requisitos, testes e artefato. Conferir pacote, versão, assinatura, hash SHA-256, arquiteturas e instalação do arquivo baixado. Usar builds internas durante as fases iniciais. Publicar pré-release apenas com escopo integrado. Se o binário mudar após homologação, repetir os testes afetados.
- **Recuperação.** Guardar artefato anterior e backup compatível. Em regressão crítica, suspender a distribuição e preparar correção com versão superior. Testar restauração dos dados antes de recomendar qualquer reinstalação.
- **Atualizações.** Integrar mudanças do Metrolist em branch separada. Revisar diffs de busca, serialização, equivalência musical e fila. Repetir P0, conferir P1 afetados e validar as plataformas tocadas antes de integrar. Uma falha do cliente WEB deve permanecer isolada do YT Music.
- **Acompanhamento.** Para cada fase registrar responsável, status, commit, teste, evidência e pendência. Manter em docs/migration um plano mestre, decisões técnicas, inventário visual, matriz de testes e progresso quando o plano for versionado. A estimativa antiga de 39 dias úteis fica em revisão até a fase 7.

## 9. Decisões pendentes e primeira entrega

| Momento | Decisão | Evidência necessária |
|---|---|---|
| Fase 0 | Referência visual, identidade do pacote, variante e assinatura | Comparação de telas e estratégia segura para dados e instalações existentes |
| Fases 2–3 | Filtros WEB, continuação e formatos de vídeo suportados | Respostas reais anonimizadas, duas páginas e teste com conteúdo ausente do YT Music |
| Fase 5 | Estrutura definitiva de persistência | Teste de colisão de IDs, recuperação de Curtidas e migração dos registros antigos |
| Fases 6–7 | Limites de reprodução, sincronização e prazo revisado | Resultados por aparelho, conta, origem e protocolo observado |
| Fase 14 | Plataformas de importação e dados recuperáveis | Comparação entre exportação, importação e restauração |

**Primeiro APK integrado para avaliação, ao fim do B2.** APK interno com os três chips, player do Metrolist e persistência de origem. Acompanhar com uma tabela de IDs selecionados e reproduzidos, resultados P0 e falhas conhecidas. Se a busca WEB falhar, distinguir erro de transporte, resposta, interpretação e paginação. Se a reprodução falhar, comparar o mesmo ID pela entrada de link e pelo chip. Corrigir a camada responsável antes de ampliar o escopo.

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
