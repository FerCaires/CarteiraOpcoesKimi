## 🎯 Contexto
[Resumo do problema e solução — 1 parágrafo]

## 📝 Mudanças
- [Mudança 1 — arquivo `.kt` e o que mudou]
- [Mudança 2 — arquivo `.kt` e o que mudou]
- [Mudança 3 — `build.gradle.kts` se nova dependência]
- [Mudança 4 — `application.properties` se nova configuração]

## 🏗️ Arquitetura
- Padrão: [MVC | Hexagonal | Clean Arch]
- Camadas: [Controller → Service → Repository | UseCase → Gateway]
- Integração: [Kafka | REST | Database | N/A]

## 🧪 Como Testar
```bash
# 1. Rodar testes unitários e integração
./gradlew test

# 2. Verificar cobertura
./gradlew jacocoTestReport

# 3. Rodar testes E2E (Cucumber)
./gradlew cucumber
# ou
./gradlew test --tests "*Cucumber*"

# 4. Rodar local (se aplicável)
./gradlew bootRun
# Testar: curl -X POST http://localhost:8080/api/v1/...
```

## 🥒 Testes E2E (Cucumber)
| Cenário | Arquivo `.feature` | Status |
|---------|-------------------|--------|
| [Cenário 1] | `src/test/resources/features/[nome].feature` | Passou |
| [Cenário 2] | `src/test/resources/features/[nome].feature` | Passou |


## ✅ Critérios de Aceite
- [ ] [Critério 1 da spec]
- [ ] [Critério 2 da spec]

## 📋 Checklist do Dev
- [ ] `./gradlew test` passando
- [ ] `./gradlew ktlintCheck` limpo (se aplicável)
- [ ] `./gradlew detekt` sem issues críticas (se aplicável)
- [ ] Sem `!!` ou `lateinit var` em services
- [ ] Sem secrets expostos
- [ ] README atualizado (se necessário)
- [ ] `application.properties` atualizado (se necessário)

## 🔗 Referências
- Spec: `docs/{featureName}/spec.md`
- ADRs: `docs/adrs/` (se houver)
- SDD: `docs/sdd.md` (seções atualizadas)
