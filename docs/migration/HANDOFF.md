# Sonora • Continuidade da migração

**25/12/2026 · B6 · 17D em preparação • homologação da 17C pendente**

Branch local `feature/sonora-catalogs`, base local anterior `dd59cbff`. Consolidação B2–B6 e preparação da CI manual autorizadas somente na branch. [Guia](../../AGENTS.md), [plano](MASTER_PLAN.md) §§3, 5–8 e [referência B1](BASELINE.md). N-Stop somente para leitura. Referência visual [v252](https://github.com/FernandoDevCode/N-STOP/releases/tag/sonora-exp-db8df3359891).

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

## 17D • Distribuição e próxima ação

- Anexos públicos baixados novamente, hashes conferidos. Os 176 arquivos do complemento de fontes coincidem com a árvore de trabalho. A exclusão do antigo XML de atalhos está nas instruções do ZIP. A tag permanece na base original.
- Executar Build Android, variante `release`, na branch de desenvolvimento. A CI deve testar e arquivar o APK sem assinatura por sete dias, sem acesso à chave definitiva. Conferir o commit e comparar o conteúdo com a candidata antes de qualquer mudança de canal.

- Gradle offline confirmou testes e APK atualizados sem repetir suítes inalteradas (`build/b1/b17candidate.log`). Os 607 arquivos da saída sem assinatura coincidem byte a byte com a candidata, além dos três metadados de assinatura. Certificado, v2/v3 e alinhamento de 16 KB reconferidos. Sem mudança no código do app.
- Fernando testou a candidata e adiou os ajustes de visual. Completar os cenários de `build/Sonora-17C-Redmi.txt`. Manter o app antigo e seu ZIP privado. Instalar ao lado, testar sem conta antes de restaurar, depois conferir biblioteca, conta, fila, downloads e sessão longa. O backup não inclui a mídia offline.
- Registrar Android/HyperOS, redes, conta, cenário e evidência sanitizada no §7. Tráfego real por app, SABR e testes físicos ainda sem comprovação na candidata. Pré-release pública [17C](https://github.com/FernandoDevCode/Sonora/releases/tag/sonora-17c-eba6e5b4) autorizada por Fernando. Tag na base adee230d e fontes complementares anexadas. SHA-256 dos dois anexos conferidos no GitHub. Procedimento de promoção, atualização manual e recuperação no plano §8. Sem mudança de APK ou publicação na 17D. Antes da estável, fechar §7, validar cópia externa da chave e rastreabilidade e obter autorização.
