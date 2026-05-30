package com.carteiraopcoes.service

import com.carteiraopcoes.exception.RecursoNaoEncontradoException
import com.carteiraopcoes.exception.ValidacaoException
import com.carteiraopcoes.mapper.toResponse
import com.carteiraopcoes.model.dto.CarteiraOpcaoRequest
import com.carteiraopcoes.model.dto.CarteiraOpcaoResponse
import com.carteiraopcoes.model.entity.Carteira
import com.carteiraopcoes.model.entity.CarteiraOpcao
import com.carteiraopcoes.model.entity.Opcao
import com.carteiraopcoes.repository.CarteiraOpcaoRepository
import com.carteiraopcoes.repository.CarteiraRepository
import com.carteiraopcoes.repository.OpcaoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

interface CarteiraOpcaoService {
    fun criar(carteiraId: Long, request: CarteiraOpcaoRequest): CarteiraOpcaoResponse
    fun atualizar(carteiraId: Long, opcaoNome: String, request: CarteiraOpcaoRequest): CarteiraOpcaoResponse
}

@Service
class CarteiraOpcaoServiceImpl(
    private val carteiraOpcaoRepository: CarteiraOpcaoRepository,
    private val carteiraRepository: CarteiraRepository,
    private val opcaoRepository: OpcaoRepository
) : CarteiraOpcaoService {

    @Transactional
    override fun criar(carteiraId: Long, request: CarteiraOpcaoRequest): CarteiraOpcaoResponse {
        val carteira = carteiraRepository.findById(carteiraId)
            .orElseThrow { ValidacaoException("A carteira deve existir e estar ativa") }

        if (carteira.status != Carteira.StatusCarteira.ATIVA) {
            throw ValidacaoException("A carteira deve existir e estar ativa")
        }

        val opcao = opcaoRepository.findById(request.opcaoNome.uppercase())
            .orElseThrow { ValidacaoException("A opção ${request.opcaoNome} não existe") }

        if (opcao.acao.nome != request.acaoNome.uppercase()) {
            throw ValidacaoException("É necessário cadastrar a ação ou associar corretamente a opção com a ação")
        }

        if (carteiraOpcaoRepository.existsByCarteiraIdAndOpcaoNome(carteiraId, request.opcaoNome.uppercase())) {
            throw ValidacaoException("A opção ${request.opcaoNome} já está cadastrada nesta carteira")
        }

        if (request.quantidade == null || request.quantidade <= 0 || request.quantidade % 100 != 0) {
            throw ValidacaoException("A quantidade deve ser maior que zero e múltiplo de 100")
        }

        if (request.premioRecebido == null || request.premioRecebido <= java.math.BigDecimal.ZERO) {
            throw ValidacaoException("O valor do prêmio deve ser positivo")
        }

        if (opcao.status == Opcao.StatusOpcao.VENCIDA && request.situacao == CarteiraOpcao.SituacaoCarteiraOpcao.ABERTA) {
            throw ValidacaoException("Para opções vencidas o campo situação deve ser FINALIZADA, ROLADA ou EXERCIDA")
        }

        val carteiraOpcao = CarteiraOpcao(
            carteira = carteira,
            acaoNome = request.acaoNome.uppercase(),
            opcao = opcao,
            quantidade = request.quantidade,
            premioRecebido = request.premioRecebido,
            situacao = request.situacao ?: CarteiraOpcao.SituacaoCarteiraOpcao.ABERTA
        )
        return carteiraOpcaoRepository.save(carteiraOpcao).toResponse()
    }

    @Transactional
    override fun atualizar(carteiraId: Long, opcaoNome: String, request: CarteiraOpcaoRequest): CarteiraOpcaoResponse {
        val carteiraOpcao = carteiraOpcaoRepository.findByCarteiraIdAndOpcaoNome(carteiraId, opcaoNome.uppercase())
            .orElseThrow { RecursoNaoEncontradoException("Registro não encontrado na carteira") }

        if (request.acaoNome.isBlank() || request.opcaoNome.isBlank()) {
            throw ValidacaoException("O nome da ação e o nome da opção precisam estar preenchidos")
        }

        val opcao = opcaoRepository.findById(request.opcaoNome.uppercase())
            .orElseThrow { ValidacaoException("A opção ${request.opcaoNome} está incorreta ou não existe") }

        if (request.quantidade == null || request.quantidade <= 0 || request.quantidade % 100 != 0 ||
            request.premioRecebido == null || request.premioRecebido <= java.math.BigDecimal.ZERO) {
            throw ValidacaoException("Os valores devem ser maiores que zero e a quantidade deve ser um múltiplo de 100")
        }

        val atualizado = carteiraOpcao.copy(
            acaoNome = request.acaoNome.uppercase(),
            opcao = opcao,
            quantidade = request.quantidade,
            premioRecebido = request.premioRecebido,
            situacao = request.situacao ?: carteiraOpcao.situacao,
            dataAtualizacao = java.time.LocalDateTime.now()
        )
        return carteiraOpcaoRepository.save(atualizado).toResponse()
    }
}
