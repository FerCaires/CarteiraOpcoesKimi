package com.carteiraopcoes.service

import com.carteiraopcoes.exception.ConflitoException
import com.carteiraopcoes.exception.RecursoNaoEncontradoException
import com.carteiraopcoes.mapper.toResponse
import com.carteiraopcoes.model.dto.CarteiraRequest
import com.carteiraopcoes.model.dto.CarteiraResponse
import com.carteiraopcoes.model.entity.Carteira
import com.carteiraopcoes.repository.CarteiraRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

interface CarteiraService {
    fun criar(request: CarteiraRequest): CarteiraResponse
    fun buscarPorId(id: Long): CarteiraResponse
    fun atualizarNome(id: Long, novoNome: String): CarteiraResponse
    fun deletar(id: Long)
}

@Service
class CarteiraServiceImpl(
    private val carteiraRepository: CarteiraRepository
) : CarteiraService {

    @Transactional
    override fun criar(request: CarteiraRequest): CarteiraResponse {
        if (carteiraRepository.existsByNome(request.nome)) {
            throw ConflitoException("Já existe uma carteira com o nome ${request.nome}")
        }
        val carteira = Carteira(
            nome = request.nome,
            status = Carteira.StatusCarteira.ATIVA
        )
        return carteiraRepository.save(carteira).toResponse()
    }

    @Transactional(readOnly = true)
    override fun buscarPorId(id: Long): CarteiraResponse {
        val carteira = carteiraRepository.findById(id)
            .orElseThrow { RecursoNaoEncontradoException("Carteira $id não encontrada") }
        return carteira.toResponse()
    }

    @Transactional
    override fun atualizarNome(id: Long, novoNome: String): CarteiraResponse {
        val carteira = carteiraRepository.findById(id)
            .orElseThrow { RecursoNaoEncontradoException("Carteira $id não encontrada") }

        if (carteira.nome != novoNome && carteiraRepository.existsByNome(novoNome)) {
            throw ConflitoException("Já existe uma carteira com o nome $novoNome")
        }

        val atualizada = carteira.copy(nome = novoNome, dataAtualizacao = java.time.LocalDateTime.now())
        return carteiraRepository.save(atualizada).toResponse()
    }

    @Transactional
    override fun deletar(id: Long) {
        val carteira = carteiraRepository.findById(id)
            .orElseThrow { RecursoNaoEncontradoException("Carteira $id não encontrada") }
        val inativada = carteira.copy(status = Carteira.StatusCarteira.INATIVA, dataAtualizacao = java.time.LocalDateTime.now())
        carteiraRepository.save(inativada)
    }
}
