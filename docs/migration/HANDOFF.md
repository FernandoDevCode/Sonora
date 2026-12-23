# Sonora • Continuidade da migração

**23/12/2026 · B1, fase 0 · Preparação local pendente**

Leia o [guia da raiz](../../AGENTS.md) e, na primeira sessão, o [Plano Mestre](MASTER_PLAN.md) completo. Depois consulte as seções necessárias. O plano foi publicado em `851cf90`. Use Git para conferir o HEAD atual.

## Estado confirmado

- Fernando clonou o Sonora no Windows em `C:\Users\User\Documents\GitHub\Sonora`. Conferir se a cópia local recebeu este guia e o HANDOFF.
- O último estado informado de `..\N-Stop` foi `codex/sonora-search-quality`, commit `afa4fbd73`, com alterações em AGENTS.md e gradle.properties. Não presumir atualização. Apenas consultar. A referência visual definitiva ainda precisa ser escolhida.
- A auditoria estática encontrou suporte à consulta WEB no InnerTubeX e risco de troca automática de gravação no player. Fernando usou o Metrolist sem login no celular. Busca WEB ao vivo, build local e reprodução no fork continuam sem validação. Nenhuma fase foi homologada.

## Próxima sessão • preparar B1

1. Confirmar raiz, remotes, branch, alterações locais e versões das dependências. Comparar com a base auditada no plano §1. Preservar trabalho existente.
2. Verificar JDK 21, SDK Android, Wrapper, cache, memória, disco e workflows. Windows com 8 GB de RAM, sem emulador. Começar por verificações leves. Registrar comandos e bloqueios sem expor segredos.
3. Se o estado permitir, criar ou retomar `feature/sonora-baseline` no Sonora. Registrar decisões pendentes sobre instalação, assinatura e referência visual. Atualizar este resumo com resultados reais. Nesta preparação, manter código funcional e configuração de distribuição intactos.

**Marco seguinte.** Compilar a base sem alterações funcionais e provar duas páginas de busca WEB sem conta. O primeiro APK integrado para teste físico é o de B2. Não marcar os P0 como aprovados apenas pelo build.
