package com.carteiraopcoes.repository

import com.carteiraopcoes.model.entity.Acao
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager
import org.springframework.test.context.TestPropertySource

@DataJpaTest
@TestPropertySource(locations = ["classpath:application-test.properties"])
class AcaoRepositoryTest {

    @Autowired
    private lateinit var entityManager: TestEntityManager

    @Autowired
    private lateinit var acaoRepository: AcaoRepository

    @Test
    fun `deve salvar e recuperar acao`() {
        val acao = Acao(nome = "PETR4", nomeCompleto = "Petrobras")
        entityManager.persist(acao)
        entityManager.flush()

        val encontrada = acaoRepository.findById("PETR4")
        assertThat(encontrada).isPresent
        assertThat(encontrada.get().nome).isEqualTo("PETR4")
        assertThat(encontrada.get().nomeCompleto).isEqualTo("Petrobras")
    }
}
