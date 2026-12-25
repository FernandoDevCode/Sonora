# Sonora • Continuidade da migração

**25/12/2026 · B6 · 17D em preparação • homologação da 17C pendente**

Branch local `feature/sonora-catalogs`, commit de implementação `b0d6768a` sobre `dd59cbff`. Envio autorizado apenas para essa branch. [Guia](../../AGENTS.md), [plano](MASTER_PLAN.md) §§3, 5–8 e [referência B1](BASELINE.md). N-Stop somente para leitura. Referência visual [v252](https://github.com/FernandoDevCode/N-STOP/releases/tag/sonora-exp-db8df3359891).

## Referência interna da fase 16

- Fernando aprovou os seis testes físicos do APK `1B29CB5C`. A revisão `build/Sonora-B6-5F91D67F.apk` (SHA-256 `5F91D67F663CF9C7CDF7E754B9215390B09CB68A5155A92C0504B340537A0AE1`) preserva as Curtidas de visitante no logout. A atualização interna preservou duas Curtidas e a fila. Conta real ainda pendente. Esses APKs antecedem a desvinculação.
- Fernando transferiu as pendências físicas do [§7](MASTER_PLAN.md) para a candidata no Redmi Note 14. Sem emulador. P0 bloqueia publicação e P1 bloqueia a estável. Validar conta, restauração entre instalações, sessão de duas horas, assinatura e tráfego real. Fazer backup privado antes de trocar de pacote.

## Fase 17A • Isolamento dos serviços

- `SonoraNetworkPolicy`, `SharedHttp` e `MetrolistPlayerConfigRepository` bloqueiam destinos conhecidos do Metrolist e ignoram configuração remota do player e seu cache. Mantidos InnerTubeX fixado, player, Google/YouTube direto e uso sem conta. Listen Together exige servidor independente, filtra preferências e sessões antigas e usa convites locais.
- Sem canal de atualização herdado, verificação de domínio, envio ao Sentry, proxy Lyprio ou identificação OAuth do Discord do Metrolist. Automação de publicação herdada suspensa no clone. Preservados créditos e GPL. O código de origem, dependências fixadas, submódulos e referências de licença não são serviços do app. Para compilar sem contato externo, usar caches locais e `--offline`.
- O DEX conserva referências para bloqueios, leitura de links antigos e um endereço Faraday embutido no InnerTubeX, desativado e bloqueado. Tráfego real ainda não aferido.

## Fase 17B • Identidade e assinatura

- Android `io.github.fernandodevcode.sonora`, variantes `.debug` e `.benchmark` separadas. Namespace de classes preservado. Ações, widgets e atalhos por variante. Links `sonora://`. Versão 14.2.0 (157), banco 73. Sem emulador.
- [Assinatura local](../../scripts/sonora-signing.ps1) fora do Gradle. Chave RSA 4096, alias `sonora`, em `%LOCALAPPDATA%\Sonora\Signing`, acesso restrito à conta Windows, senha via DPAPI. SHA-256 do certificado `5156FA52CF815E9B57D2C427A7ED9E8E992702459DD1B563F723968491257578`. **Fernando ainda precisa exportar uma cópia externa protegida por senha própria** conforme [plano §8](MASTER_PLAN.md). Exportação e reabertura testadas apenas com chave descartável. Não gerar outra identidade.
- Candidata `build/Sonora-17C-EBA6E5B4.apk`, idêntica ao APK assinado na 17B, SHA-256 `EBA6E5B4F65C0BC5BC944AC64AF7072B76BEE26F7CBA18196B2D804357E1C113`. Certificado único, v2/v3, ZIP, alinhamento 16 KB, pacote e atalhos conferidos. Quatro provedores e três atalhos em cada manifesto e conjunto de recursos debug/release. Teste físico informado por Fernando.
- Gradle offline, JDK 25 local de B1, 6 GB G1 e dois workers. `:shared:testAndroidHostTest` (407), `:androidApp:testStandardDebugUnitTest` (67) e `:androidApp:assembleStandardRelease` passaram, zero falhas ou ignorados. Lint vital sem erros ou avisos. Log final `build/b1/b17signed.log`. Windows reteve recursos gerados de debug na primeira tentativa. Pasta separada sem apagar os arquivos.

## 17D • Validação local e pendências

- [Pré-release 17C](https://github.com/FernandoDevCode/Sonora/releases/tag/sonora-17c-eba6e5b4) preservada. Anexos baixados com hashes iguais aos do §8. Os 176 arquivos do ZIP correspondem ao commit após normalizar fins de linha. O XML antigo de atalhos foi removido como previsto. Submódulos inalterados.
- `build/b1/b17d-ci.log` passou offline com os resultados válidos de 474 testes em cache e lint vital. Pacote local `build/17d/b0d6768a/dist/Sonora-unsigned.apk`. Comparação com a 17C no §8. Quatro testes de workflows passaram com Git Bash. Os 22 YAML foram lidos e as chamadas locais conferidas.
- O envio de `feature/sonora-catalogs` foi bloqueado pela revisão automática mesmo após autorização. A branch continua local. Publicá-la pelo Git de Fernando e rodar Build Android nela com `release`. Conferir commit, testes e artefato conforme §8. Não enviar a chave à CI. Sem alterações na main, tag ou publicação.
- Fernando testou a candidata e adiou ajustes visuais. Faltam evidências do §7 por cenário, incluindo conta e restauração, sessão longa, tráfego por app e SABR. Manter instalação antiga e backup privado. Antes da estável, confirmar a recuperação da chave externa, os critérios P0/P1 e autorização.
