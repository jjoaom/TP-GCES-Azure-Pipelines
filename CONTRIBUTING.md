# Contribuindo

Este repositório segue um fluxo simples de gerência de configuração: mudanças
entram na `main` somente por pull request revisado e com pipeline verde.

## Branches

- `main`: linha principal, sempre estável e implantável.
- `feat/<descricao>`: nova funcionalidade.
- `fix/<descricao>`: correção.
- `docs/<descricao>`: documentação.
- `chore/<descricao>`: manutenção, dependências, pipeline.

Branches curtas, com um objetivo por vez.

## Commits

- Mensagens no imperativo e em português ou inglês, consistentes no PR.
- Prefira commits pequenos e coesos.
- Não commite segredos, `build/`, `.gradle/` ou artefatos de build.
- Referencie a issue quando existir.

Exemplos:

```text
feat: adiciona pagina web de tarefas
fix: trata corpo de requisicao vazio
docs: atualiza instrucoes da pipeline
```

## Antes de abrir o PR

```sh
./gradlew clean check
./gradlew acceptanceTest   # com a aplicação em execução
```

Se mexeu em Docker ou scripts:

```sh
./scripts/deploy.sh
./scripts/smoke_test.sh
```

## Pull request

- Descreva o problema e a solução.
- Liste como testou.
- Mantenha o PR pequeno e revisável.
- Aguarde a pipeline de validação ficar verde.
- Aguarde pelo menos uma revisão antes do merge.

## Definição de pronto

- [ ] Código e testes atualizados.
- [ ] `./gradlew check` sem erros.
- [ ] Testes unitários, de integração e de aceitação passando.
- [ ] Cobertura acima de 80%.
- [ ] Documentação afetada atualizada.
- [ ] Pipeline verde no PR.
