# Definition of Done — Documentação (Kotlin + Spring Boot)

- [ ] Spec criada em `docs/{featureName}/spec.md` (ou `docs/specs/{featureName}.md` para pequenas)
- [ ] `docs/memoria-tasks.md` atualizado com status correto
- [ ] `docs/sdd.md` atualizado **apenas se** houver mudança arquitetural, modelo de dados, ou integrações
- [ ] ADRs criados em `docs/adrs/` **apenas se** houver decisão arquitetural complexa (JPA vs JDBC, Kafka vs RabbitMQ, etc.)
- [ ] README.md atualizado com instruções de execução local (Docker + sem Docker), variáveis de ambiente e perfis Spring **apenas se** houver mudança no setup, comandos Gradle, ou variáveis de ambiente
- [ ] `application.properties` documentado com comentários `# Descrição: ...`
- [ ] `.env.example` ou `application-local.yml.example` atualizado (se nova variável)
- [ ] Matriz de rastreabilidade atualizada na spec
- [ ] Tasks atômicas definidas (cada task = 1 PR ≤ 300 linhas, reviewável em 15 min)
- [ ] Dependências entre tasks documentadas (grafo ou lista)
- [ ] Critério de done mensurável para cada task
- [ ] Tasks de config/infra separadas das tasks de negócio
- [ ] `Dockerfile` presente (se aplicação Grande)
- [ ] `docker-compose.yml` atualizado (se aplicação Grande)
- [ ] `.dockerignore` configurado (se aplicação Grande)
- [ ] Cenários Gherkin presentes na spec para critérios de aceite de fluxo
