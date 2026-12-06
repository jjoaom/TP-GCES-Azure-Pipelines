# Evidências técnicas para o Plano de Gerenciamento de Configuração

Este documento reúne os dados do repositório que podem ser citados no Plano de
Gerenciamento de Configuração (PGC) e nos slides. O PGC em si é elaborado pelo
grupo; aqui ficam apenas os fatos verificáveis do projeto.

## 1. Itens de configuração

| Item de configuração | Caminho | Papel |
| --- | --- | --- |
| Código da aplicação | `src/main/kotlin/br/puc/gces/taskapi/` | 11 arquivos Kotlin (domínio, repositório, serviço, validação, controllers e DTOs) |
| Interface web | `src/main/resources/static/index.html` | Página para criar, listar e concluir tarefas |
| Configuração da aplicação | `src/main/resources/application.yml` | Host e porta configuráveis por variável de ambiente |
| Testes unitários | `src/test/kotlin/.../domain`, `validation`, `repository`, `service` | 4 arquivos de teste |
| Testes de integração | `src/test/kotlin/.../web` | Rotas HTTP e erros (MockMvc) |
| Testes de aceitação | `src/test/kotlin/.../acceptance` | Fluxo do usuário contra o container |
| Empacotamento | `Dockerfile`, `.dockerignore` | Imagem multi-stage, non-root e com HEALTHCHECK |
| Pipeline | `azure-pipelines.yml` | CI/CD em três stages |
| Script de implantação | `scripts/deploy.sh` | Build/entrega e health check |
| Smoke test | `scripts/smoke_test.sh` | Verificação funcional pós-implantação |
| Configuração de build | `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties` | Dependências, testes, JaCoCo e JAR |
| Gradle Wrapper | `gradlew`, `gradlew.bat`, `gradle/wrapper/` | Build reproduzível na mesma versão do Gradle |
| Documentação | `README.md`, `CONTRIBUTING.md`, `docs/` | Instruções e evidências |

## 2. Requisitos do enunciado e onde são atendidos

| Requisito | Implementação |
| --- | --- |
| Pelo menos 10 classes/arquivos | 11 arquivos Kotlin de produção + interface web |
| Pelo menos 20 métodos/funções | Mais de 30 métodos entre domínio, repositório, serviço, validação, controllers e scripts |
| Casos de teste possíveis | 44 testes automatizados divididos em três níveis |
| Compilação/build no commit | Stage **Commit**: `clean check bootJar` + build da imagem Docker |
| Teste de unidade | `src/test/kotlin/.../{domain,validation,repository,service}`, stage **Commit** |
| Teste de integração | `src/test/kotlin/.../web`, stage **Commit** |
| Teste de aceitação automatizado | `acceptanceTest` (tag `acceptance`), stage **Acceptance** contra o container |
| Etapa de lançamento | Stage **Release** com `deploy.sh` + smoke test |
| Container Docker | `Dockerfile` e `scripts/deploy.sh` |
| Disparo em commit na main | `trigger` da pipeline para `main`/`master` |

## 3. Controle de versão e mudanças

- Linha principal: `main`.
- Mudanças entram por pull request com revisão e build validation.
- Branches curtas por funcionalidade/correção.
- Cada imagem é tagueada com o SHA do commit (`Build.SourceVersion`), o que
  liga a entrega ao estado exato do código.
- O histórico de execuções da pipeline funciona como registro de auditoria:
  quem mudou, o que foi testado, cobertura e resultado da entrega.

## 4. Build, testes e qualidade

| Métrica | Valor de referência |
| --- | --- |
| Stack | Kotlin 2.4.21, Spring Boot 4.2, Gradle 9.5.1, JDK 21 |
| Testes unitários + integração | 38 testes |
| Testes de aceitação | 5 testes |
| Cobertura de instruções | ~99,0% (gate mínimo de 80%) |
| Cobertura de branches | ~90,0% |
| Análise de build | `./gradlew check` sem erros |
| Smoke test | health, listagem, criação, conclusão e página inicial |

Os números acima foram medidos localmente antes da entrega e são reproduzidos
pela pipeline a cada execução.

## 5. Ambientes e promoção

1. **Commit:** compila, testa e empacota a imagem.
2. **Acceptance:** implanta a imagem em um container e valida o fluxo do usuário.
3. **Release:** promove a mesma imagem, com aprovação opcional no environment
   `production`, e valida a entrega com smoke test.

A mesma imagem percorre os três stages. Isso evita o clássico problema de
"funciona no build, mas não no que foi entregue".

## 6. Rastreabilidade da entrega

- Imagem: `tp-gces-task-api:<SHA do commit>`.
- Artefato: `task-api-image` (arquivo `.tar` da imagem).
- URL de demonstração: informada no sumário do stage Release.
- Script de entrega: `scripts/deploy.sh` — reproduzível em qualquer host com
  Docker, sem dependência de serviço pago.

## 7. Sugestões de tópicos para lições aprendidas

- Separação dos testes por nível permitiu reaproveitar a mesma suíte em etapas
  diferentes da pipeline.
- O Gradle Wrapper e o JDK fixado evitam divergência entre máquina local,
  container e agente de CI.
- Rodar a aceitação contra o container (e não contra o código-fonte) revelou
  problemas de empacotamento que testes em processo não pegariam.
- Publicar a imagem como artefato simplificou a promoção e eliminou a
  necessidade de registry pago.
- O health check explícito no `deploy.sh` tornou a falha de implantação visível
  e rápida, em vez de mascarada por um container "iniciado".
- O gate de cobertura exigiu testes de casos de erro, não apenas do caminho
  feliz.
- O uso de `environment` com aprovação mostrou na prática a diferença entre
  entrega contínua e implantação contínua.
