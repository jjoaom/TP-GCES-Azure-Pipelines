# TP-GCES-Azure-Pipelines

Trabalho Prático 1 da disciplina **Gerência de Configuração e Evolução de Software**.

API de tarefas em Kotlin usada para demonstrar build automatizado, testes em três
níveis e entrega contínua com Azure Pipelines.

# Stack

[![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/docs/home.html)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?logo=springboot&logoColor=white)](https://docs.spring.io/spring-boot/)
[![Gradle](https://img.shields.io/badge/Gradle-02303A?logo=gradle&logoColor=white)](https://docs.gradle.org/current/userguide/userguide.html)
[![JUnit 5](https://img.shields.io/badge/JUnit_5-25A162?logo=junit5&logoColor=white)](https://junit.org/junit5/)
[![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)](https://docs.docker.com/)
[![Azure Pipelines](https://img.shields.io/badge/Azure_Pipelines-2560E0?logo=azurepipelines&logoColor=white)](https://learn.microsoft.com/azure/devops/pipelines/)

## Integrantes

- Bruna Lopes de Souza
- David Dias Pinto
- Débora Campos SigaudD
- Djair Augusto Galdino Soares
- João Marcos de Aquino Gonçalves
- Pedro Teodoro Castro Valadares
- Samuel Lincoln de Oliveira Gomes

## Professor

- Diego Augusto de Faria Barros

# Como rodar a aplicação

## Local

Pré-requisito: JDK 21.

```sh
./gradlew bootRun
```

A aplicação fica em <http://localhost:8080>. Para usar outra porta:

```sh
PORT=9090 ./gradlew bootRun
```

No Windows (PowerShell):

```powershell
$env:PORT="9090"; ./gradlew.bat bootRun
```

## Docker

```sh
./scripts/deploy.sh
```

O script constrói a imagem, sobe o container, aguarda o health check e imprime a
URL. Para encerrar: `docker rm -f tp-gces-task-api`.

# Endpoints

| Método | Rota | Descrição |
| --- | --- | --- |
| `GET` | `/` | Página web de tarefas |
| `GET` | `/health` | Health check |
| `GET` | `/tasks` | Lista as tarefas |
| `POST` | `/tasks` | Cria uma tarefa com `{"title": "..."}` |
| `POST` | `/tasks/{id}/complete` | Conclui uma tarefa |

# Testes

```sh
# unitários, integração e gate de cobertura (80%)
./gradlew check

# aceitação, com a aplicação em execução
TASK_API_BASE_URL=http://127.0.0.1:8080 ./gradlew acceptanceTest

# smoke test após o deploy
./scripts/smoke_test.sh
```

# Pipeline

O `azure-pipelines.yml` roda em commits para `main`/`master` e em pull requests:

1. **Commit** — compila, roda testes unitários e de integração, publica a
   cobertura e gera a imagem Docker.
2. **Aceitação** — sobe o container e roda os testes de aceitação contra ele.
3. **Lançamento** — entrega a mesma imagem no environment `production` e executa
   o smoke test.

O passo a passo para configurar o Azure DevOps está em
[docs/azure-devops-setup.md](docs/azure-devops-setup.md).
