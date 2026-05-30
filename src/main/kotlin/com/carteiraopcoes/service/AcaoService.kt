package com.carteiraopcoes.service

import com.carteiraopcoes.exception.RecursoNaoEncontradoException
import com.carteiraopcoes.mapper.toEntity
import com.carteiraopcoes.mapper.toResponse
import com.carteiraopcoes.model.dto.AcaoRequest
import com.carteiraopcoes.model.dto.AcaoResponse
import com.carteiraopcoes.repository.AcaoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

interface AcaoService {
    fun criar(request: AcaoRequest): AcaoResponse
    fun listarTodas(): List<AcaoResponse>
    fun buscarPorNome(nome: String): AcaoResponse
    fun atualizar(nome: String, nomeCompleto: String): AcaoResponse
    fun deletar(nome: String)
}

@Service
class AcaoServiceImpl(
    private val acaoRepository: AcaoRepository
) : AcaoService {

    @Transactional
    override fun criar(request: AcaoRequest): AcaoResponse {
        val acao = request.toEntity()
        return acaoRepository.save(acao).toResponse()
    }

    @Transactional(readOnly = true)
    override fun listarTodas(): List<AcaoResponse> {
        return acaoRepository.findAll().map { it.toResponse() }
    }

    @Transactional(readOnly = true)
    override fun buscarPorNome(nome: String): AcaoResponse {
        val acao = acaoRepository.findById(nome)
            .orElseThrow { RecursoNaoEncontradoException("Ação $nome não encontrada") }
        return acao.toResponse()
    }

    @Transactional
    override fun atualizar(nome: String, nomeCompleto: String): AcaoResponse {
        val acao = acaoRepository.findById(nome)
            .orElseThrow { RecursoNaoEncontradoException("Ação $nome não encontrada") }
        val atualizada = acao.copy(nomeCompleto = nomeCompleto, dataAtualizacao = java.time.LocalDateTime.now())
        return acaoRepository.save(atualizada).toResponse()
    }

    @Transactional
    override fun deletar(nome: String) {
        val acao = acaoRepository.findById(nome)
            .orElseThrow { RecursoNaoEncontradoException("Ação $nome não encontrada") }
        acaoRepository.delete(acao)
    }
}
