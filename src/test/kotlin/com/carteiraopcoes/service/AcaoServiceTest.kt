package com.carteiraopcoes.service

import com.carteiraopcoes.exception.RecursoNaoEncontradoException
import com.carteiraopcoes.mapper.toEntity
import com.carteiraopcoes.model.dto.AcaoRequest
import com.carteiraopcoes.model.entity.Acao
import com.carteiraopcoes.repository.AcaoRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.Optional

class AcaoServiceTest {

    private lateinit var acaoRepository: AcaoRepository
    private lateinit var acaoService: AcaoService

    @BeforeEach
    fun setup() {
        acaoRepository = mockk()
        acaoService = AcaoServiceImpl(acaoRepository)
    }

    @Test
    fun `deve criar acao quando dados validos`() {
        val request = AcaoRequest()
        val acao = Acao(nome = "PETR4", nomeCompleto = "Petrobras")

        every { acaoRepository.save(any()) } returns acao

        val resultado = acaoService.criar(request)

        assertThat(resultado.nome).isEqualTo("PETR4")
        assertThat(resultado.nomeCompleto).isEqualTo("Petrobras")
        verify { acaoRepository.save(any()) }
    }

    @Test
    fun `deve lancar excecao quando acao nao encontrada`() {
        every { acaoRepository.findById("INVALID") } returns Optional.empty()

        assertThrows<RecursoNaoEncontradoException> {
            acaoService.buscarPorNome("INVALID")
        }
    }
}
