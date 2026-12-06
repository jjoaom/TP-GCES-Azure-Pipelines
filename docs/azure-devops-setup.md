# Configuração do Azure DevOps

Passo a passo para conectar este repositório ao Azure Pipelines e executar a
pipeline do trabalho. Não é necessário cartão de crédito nem assinatura Azure:
o build, os testes e a imagem Docker rodam no agente hospedado.

## 1. Criar a organização e o projeto

1. Acesse <https://dev.azure.com> e entre com uma conta Microsoft.
2. Crie uma organização (ex.: `gces-<equipe>`).
3. Crie um projeto:
   - **Nome:** `TP-GCES`
   - **Visibilidade:** `Public` (recomendado para o trabalho: ganha paralelismo
     gratuito do agente hospedado) ou `Private`.
   - **Version control:** `Git`.

> Em projeto privado, o plano gratuito pode exigir a solicitação de um
> *parallel job* gratuito. Em projeto público, o agente hospedado é liberado sem
> essa etapa.

## 2. Conectar o repositório do GitHub

1. No projeto, abra **Project settings → Service connections** (ou
   **Pipelines → Create Pipeline** e escolha GitHub).
2. Autorize o **Azure Pipelines GitHub App** na conta que possui o repositório
   `jjoaom/TP-GCES-Azure-Pipelines`.
3. Selecione o repositório.
4. Caso o repositório seja de uma organização do GitHub, autorize também a
   organização no GitHub App.

Alternativa: importar o repositório para o Azure Repos em
**Repos → Import repository**.

## 3. Criar o pipeline

1. **Pipelines → New pipeline**.
2. Selecione **GitHub** e o repositório.
3. Escolha **Existing Azure Pipelines YAML file**.
4. Branch: `main`; caminho: `/azure-pipelines.yml`.
5. Clique em **Run**.

Na primeira execução, o Azure DevOps pode pedir permissão para acessar o
repositório e para executar o pipeline. Autorize.

## 4. Criar o environment de produção

O stage de lançamento referencia `environment: production`.

- O environment é criado automaticamente na primeira execução do stage.
- Para exigir aprovação manual:
  1. **Pipelines → Environments → production**.
  2. Menu **⋮ → Approvals and checks**.
  3. **Approvals → Add** e informe os aprovadores (ex.: o próprio grupo).
  4. (Opcional) Adicione **Branch control** permitindo apenas `main`.

Com a aprovação configurada, o stage **Release** fica aguardando liberação
manual — uma demonstração prática de governança de entrega contínua.

## 5. Configurar as branch policies da `main`

Em **Repos → Branches → main → ⋮ → Branch policies**:

1. **Require a minimum number of reviewers:** 1.
2. **Check for linked work items:** opcional.
3. **Check for comment resolution:** required.
4. **Build validation:** adicione a pipeline deste repositório, gatilho
   automático, política obrigatória.
5. **Limit merge types:** squash ou merge commit, conforme o grupo preferir.

Com isso, nenhuma mudança entra na `main` sem PR revisado e pipeline verde —
evidência direta de controle de mudanças para o Plano de Gerenciamento de
Configuração.

## 6. Executar e coletar evidências

Execute a pipeline em **Pipelines → [nome] → Run pipeline** (branch `main`).

Para o relatório e os slides, colete:

- Print da execução com os três stages verdes.
- Aba **Tests** com os resultados de commit e aceitação.
- Aba **Code Coverage** com o percentual (gate de 80%).
- Artefato `task-api-image` publicado na execução.
- Sumário do stage **Release** com imagem, commit e URL.
- Print do container em execução (`docker ps`) ou da página web aberta.

## 7. Resolução de problemas

| Sintoma | Causa provável | Solução |
| --- | --- | --- |
| "No hosted parallelism has been purchased or granted" | Projeto privado sem parallel job gratuito | Torne o projeto público ou solicite o grant gratuito em **Organization settings → Parallel jobs** |
| Pipeline não aparece para o repositório | GitHub App não autorizado | Autorize o repositório/organização em **GitHub → Settings → Applications → Azure Pipelines** |
| Falha ao baixar o artefato | Nome do artefato diferente | Confirme o nome `task-api-image` no stage Commit |
| Relatório JaCoCo não encontrado | `jacocoTestReport` não rodou | Confirme `build/reports/jacoco/test/jacocoTestReport.xml` no stage Commit |
| Falha de compatibilidade do Gradle | JDK diferente de 21 | Verifique a etapa "Configurar JDK 21" e `JAVA_HOME_21_X64` no agente |
| Falha no health check | Container não subiu | Veja os logs do job; o `deploy.sh` imprime `docker logs` quando falha |
| Release aguardando | Aprovação manual configurada | Aprove em **Pipelines → Environments → production → Approvals** |
| Release não executa em PR | Condição `ne(Build.Reason, 'PullRequest')` | Comportamento esperado: PR valida commit e aceitação, mas não entrega |

## 8. O que não é necessário

- Não é preciso criar service connection de Docker Registry.
- Não é preciso Azure Container Registry nem assinatura Azure.
- Não há segredos no repositório: a pipeline usa apenas o agente hospedado.

A imagem é publicada como artefato da própria execução e implantada via
`scripts/deploy.sh`, que também é o script de implantação entregue no trabalho.
