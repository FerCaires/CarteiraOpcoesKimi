# Definition of Done — Testes (Kotlin + Spring Boot)

- [ ] Testes unitários para todas as regras de negócio (TDD validado — teste falha antes da implementação)
- [ ] Testes de integração para fluxos críticos (`@SpringBootTest`, Testcontainers)
- [ ] Testes de camada web (`@WebMvcTest` + MockMvc) para controllers
- [ ] Testes de camada de dados (`@DataJpaTest` + H2/Testcontainers) para repositories
- [ ] Testes E2E com Cucumber + Gherkin para fluxos críticos
- [ ] Cenários Gherkin cobrem todos os critérios de aceite de fluxo (Dado-Quando-Então)
- [ ] Feature files em português (`# language: pt`)
- [ ] Step definitions reutilizáveis e bem organizados
- [ ] Testes de mensageria (`@EmbeddedKafka`) se aplicável
- [ ] Validação manual em ambiente de desenvolvimento (`./gradlew bootRun`) se aplicável
- [ ] Critérios de aceite da spec validados
- [ ] Suite completa passando: `./gradlew test` (não apenas os novos)
- [ ] Mocks/stubs adequados (MockK, não Mockito em Kotlin)
- [ ] Edge cases cobertos: nulos, vazios, strings grandes, caracteres especiais, concorrência
- [ ] Cobertura JaCoCo > 80% em regras de negócio
