# Trabalho Prático 1 — Gerenciamento de Configuração e Evolução de Software

Este repositório contém uma API simples de gerenciamento de tarefas, usada como
base para aplicar build automatizado, testes, empacotamento Docker e integração
contínua/entrega contínua. A aplicação usa somente a biblioteca padrão do
Python e mantém os dados em memória (eles são perdidos ao reiniciar o serviço).

## Requisitos

- Python 3.12 ou Docker.
- Para publicar a imagem pelo Azure Pipelines, um Docker Registry service
  connection configurado no projeto com o nome `dockerRegistryServiceConnection`.

## Executar e testar localmente

```sh
PYTHONPATH=src python -m task_api
```

A API fica disponível em `http://localhost:8000`.

```sh
PYTHONPATH=src python -m unittest discover -s tests -v
python -m compileall -q src tests
```

Rotas: `GET /health`, `GET /tasks`, `POST /tasks` com `{"title":"..."}` e
`POST /tasks/{id}/complete`.

Para criar e executar o container local:

```sh
./scripts/deploy.sh
```

O script aceita `PORT`, `IMAGE` e `CONTAINER_NAME` como variáveis de ambiente.

## Plano básico de gerenciamento de configuração

- **Itens de configuração:** código em `src/`, testes em `tests/`, `Dockerfile`,
  `azure-pipelines.yml` e documentação.
- **Controle de versão:** manter `main` como linha principal; integrar mudanças
  por pull request revisada. Usar branches curtas por funcionalidade/correção.
- **Identificação e mudanças:** relacionar cada alteração a uma issue, manter
  commits pequenos e descritivos e registrar decisões relevantes no pull
  request. Revisar código e testes antes do merge.
- **Build e verificação:** compilar os módulos e executar os testes unitários,
  de integração e de aceitação antes da publicação.
- **Baseline e lançamento:** cada imagem publicada recebe a identificação do
  commit (`Build.SourceVersion`); associar versões de entrega a tags Git e
  manter o histórico do pipeline como registro de build.
- **Responsabilidades:** equipe mantém o código, testes e documentação; a
  pessoa responsável pela integração verifica a pipeline e a publicação.
  Configurar as permissões e credenciais do registry no Azure DevOps, não no
  repositório.

## Pipeline e entrega

`azure-pipelines.yml` é acionado em commits para `main` ou `master`. Ele compila
o projeto, executa a suite de testes e, se tudo passar, constrói e publica a
imagem Docker no registry associado ao service connection. A imagem pode então
ser executada em qualquer host Docker. O identificador publicado é o SHA do
commit que originou a build.

Configure no Azure DevOps uma conexão de serviço do tipo Docker Registry chamada
`dockerRegistryServiceConnection` e autorize o pipeline a usá-la. A pipeline
realiza a entrega da imagem; o script `scripts/deploy.sh` demonstra a execução
do container localmente. Não coloque credenciais no YAML ou no repositório.

## Estrutura

```text
src/task_api/      API, modelo, validação, serviço, repositório e servidor
tests/             testes unitários, de integração e de aceitação
scripts/deploy.sh  exemplo de implantação local com Docker
Dockerfile         imagem executável da aplicação
azure-pipelines.yml build, testes e publicação automatizados
```

## Apresentação e entregáveis do grupo

Use este projeto como ponto de partida para elaborar o plano completo no modelo
fornecido pela disciplina, preparar os slides em PDF e registrar as lições
aprendidas. O grupo ainda deve adequar o documento ao processo realmente usado,
escolher/configurar seu registry e enviar o plano, o repositório compactado, o
script de implantação e os slides conforme as instruções da disciplina.
