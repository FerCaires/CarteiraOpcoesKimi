# Estratégia de Testes: {featureName}

## Stack de Testes
- JUnit 5 (`@Test`, `@ParameterizedTest`, `@Nested`)
- MockK + SpringMockK (`@MockK`, `@InjectMockKs`)
- AssertJ (`assertThat`, `isEqualTo`, `contains`, `hasSize`)
- Spring Boot Test (`@SpringBootTest`, `@WebMvcTest`, `@DataJpaTest`)
- Testcontainers (PostgreSQL, Kafka, Redis — se aplicável)

## Testes Unitários (Camada de Domínio/Service)
| Caso | Descrição | Arquivo |
|------|-----------|---------|
| [Caso 1] | [Dado X, quando Y, então Z] | `path/FeatureServiceTest.kt` |
| [Caso 2] | [Edge case: null, vazio, limite] | `path/FeatureServiceTest.kt` |

```kotlin
@ExtendWith(MockKExtension::class)
class FeatureServiceTest {
    @MockK
    private lateinit var repository: FeatureRepository

    @InjectMockKs
    private lateinit var service: FeatureService

    @Test
    fun `deve [acao] quando [condicao]`() {
        // given
        every { repository.[metodo](any()) } returns [mock]

        // when
        val resultado = service.[metodo]([dto])

        // then
        assertThat(resultado.[campo]).isEqualTo([valor])
        verify { repository.[metodo](any()) }
    }
}
```

## Testes de Integração (Camada Web/Repository)
| Fluxo | Descrição | Arquivo |
|-------|-----------|---------|
| [Fluxo 1] | [POST /api/v1/feature com payload válido] | `path/FeatureControllerIT.kt` |
| [Fluxo 2] | [Persistência no PostgreSQL via Testcontainers] | `path/FeatureRepositoryIT.kt` |

```kotlin
@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureMockMvc
@ContextConfiguration(initializers = [PostgresContainerInitializer::class])
class FeatureControllerIT {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun `deve retornar 201 quando criar feature valida`() {
        mockMvc.perform(
            post("/api/v1/features")
                .contentType(APPLICATION_JSON)
                .content("""{"campo": "valor"}""")
        )
        .andExpect(status().isCreated)
        .andExpect(jsonPath("$.id").isNotEmpty)
    }
}
```

## Testes de Contrato/Mensageria (se aplicável)
| Tipo | Descrição | Arquivo |
|------|-----------|---------|
| Kafka Producer | [Envia evento para tópico X] | `path/FeatureProducerTest.kt` |
| Kafka Consumer | [Consome evento do tópico Y] | `path/FeatureConsumerTest.kt` |

```kotlin
@EmbeddedKafka(partitions = 1, topics = ["topico"])
@SpringBootTest
class FeatureConsumerTest {
    @Autowired
    private lateinit var kafkaTemplate: KafkaTemplate<String, Evento>

    @Test
    fun `deve processar evento quando receber mensagem`() {
        kafkaTemplate.send("topico", Evento(campo = "valor"))
        // assert via awaitility ou listener de teste
    }
}
```

## Validação Manual (se aplicável)
- [ ] `bootRun` local: `./gradlew bootRun`
- [ ] Health check: `GET /actuator/health`
- [ ] Endpoint novo: `curl -X POST http://localhost:8080/api/v1/...`
- [ ] Logs estruturados: verificar JSON no console

## Cobertura Mínima
- Regras de negócio (Services/UseCases): > 80% (JaCoCo)
- Controllers (Web layer): > 70%
- Repositories: testes de integração com Testcontainers
- Fluxos críticos: 100% (happy path + principais erros)
