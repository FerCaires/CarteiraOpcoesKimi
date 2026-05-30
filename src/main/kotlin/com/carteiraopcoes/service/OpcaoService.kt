package com.carteiraopcoes.service

import com.carteiraopcoes.exception.RecursoNaoEncontradoException
import com.carteiraopcoes.exception.ValidacaoException
import com.carteiraopcoes.mapper.toResponse
import com.carteiraopcoes.model.dto.OpcaoRequest
import com.carteiraopcoes.model.dto.OpcaoResponse
import com.carteiraopcoes.model.entity.Opcao
import com.carteiraopcoes.repository.AcaoRepository
import com.carteiraopcoes.repository.OpcaoRepository
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

interface OpcaoService {
    fun criar(request: OpcaoRequest): OpcaoResponse
    fun criarLote(requests: List<OpcaoRequest>): Map<String, Any>
    fun buscarPorNome(nome: String): OpcaoResponse
    fun listar(acaoNome: String?, vencimentos: List<String>?): List<OpcaoResponse>
    fun atualizar(nome: String, request: OpcaoRequest): OpcaoResponse
    fun buscarPorNomeEntity(nome: String): Opcao
    fun salvar(opcao: Opcao): Opcao
    fun listarPorAcaoETipoEVencimentos(acaoNome: String, tipo: Opcao.TipoOpcao, vencimentos: List<LocalDate>): List<Opcao>
}

@Service
class OpcaoServiceImpl(
    private val opcaoRepository: OpcaoRepository,
    private val acaoRepository: AcaoRepository
) : OpcaoService {

    @Transactional
    override fun criar(request: OpcaoRequest): OpcaoResponse {
        validar(request)
        val acao = acaoRepository.findById(request.acaoNome.uppercase())
            .orElseThrow { ValidacaoException("A ação ${request.acaoNome} precisa ser cadastrada previamente") }

        val status = if (request.dataVencimento?.isBefore(LocalDate.now()) == true) {
            Opcao.StatusOpcao.VENCIDA
        } else {
            request.status ?: Opcao.StatusOpcao.ABERTA
        }

        val dataExpiracao = request.dataExpiracao ?: LocalDate.now().plusMonths(3)

        val opcao = Opcao(
            nome = request.nome.uppercase(),
            acao = acao,
            tipo = request.tipo ?: throw ValidacaoException("O tipo é obrigatório"),
            modalidade = request.modalidade ?: throw ValidacaoException("A modalidade é obrigatória"),
            dataVencimento = request.dataVencimento ?: throw ValidacaoException("A data de vencimento é obrigatória"),
            strike = request.strike ?: throw ValidacaoException("O strike é obrigatório"),
            valorPremio = request.valorPremio ?: throw ValidacaoException("O valor do prêmio é obrigatório"),
            status = status,
            dataExpiracao = dataExpiracao
        )
        return opcaoRepository.save(opcao).toResponse()
    }

    @Transactional
    override fun criarLote(requests: List<OpcaoRequest>): Map<String, Any> {
        val sucessos = mutableListOf<OpcaoResponse>()
        val erros = mutableListOf<Map<String, String>>()

        requests.forEach { request ->
            try {
                sucessos.add(criar(request))
            } catch (ex: Exception) {
                erros.add(mapOf("nome" to request.nome, "motivo" to (ex.message ?: "Erro desconhecido")))
            }
        }

        return mapOf(
            "totalInformadas" to requests.size,
            "cadastradas" to sucessos.size,
            "naoCadastradas" to erros.size,
            "erros" to erros
        )
    }

    @Transactional(readOnly = true)
    override fun buscarPorNome(nome: String): OpcaoResponse {
        val opcao = opcaoRepository.findById(nome.uppercase())
            .orElseThrow { RecursoNaoEncontradoException("Opção $nome não encontrada") }
        return opcao.toResponse()
    }

    @Transactional(readOnly = true)
    override fun listar(acaoNome: String?, vencimentos: List<String>?): List<OpcaoResponse> {
        if (acaoNome.isNullOrBlank() && vencimentos.isNullOrEmpty()) {
            throw ValidacaoException("Pelo menos um filtro é necessário (ação ou vencimentos)")
        }

        val spec = Specification.where<Opcao>(null)
            .and(acaoNome?.let { acaoSpec(it) })
            .and(vencimentos?.let { vencimentosSpec(it) })

        return opcaoRepository.findAll(spec ?: Specification.where(null)).map { it.toResponse() }
    }

    @Transactional
    override fun atualizar(nome: String, request: OpcaoRequest): OpcaoResponse {
        val opcao = opcaoRepository.findById(nome.uppercase())
            .orElseThrow { RecursoNaoEncontradoException("Opção $nome não encontrada") }

        validar(request)

        val atualizado = opcao.copy(
            dataVencimento = request.dataVencimento ?: opcao.dataVencimento,
            strike = request.strike ?: opcao.strike,
            valorPremio = request.valorPremio ?: opcao.valorPremio,
            status = request.status ?: opcao.status,
            dataAtualizacao = LocalDateTime.now()
        )
        return opcaoRepository.save(atualizado).toResponse()
    }

    @Transactional(readOnly = true)
    override fun buscarPorNomeEntity(nome: String): Opcao {
        return opcaoRepository.findById(nome.uppercase())
            .orElseThrow { RecursoNaoEncontradoException("Opção $nome não encontrada") }
    }

    @Transactional
    override fun salvar(opcao: Opcao): Opcao {
        return opcaoRepository.save(opcao)
    }

    @Transactional(readOnly = true)
    override fun listarPorAcaoETipoEVencimentos(acaoNome: String, tipo: Opcao.TipoOpcao, vencimentos: List<LocalDate>): List<Opcao> {
        return opcaoRepository.findAll(
            Specification.where<Opcao>(null)
                .and { root, _, cb -> cb.equal(root.get<String>("acao").get<String>("nome"), acaoNome.uppercase()) }
                .and { root, _, cb -> cb.equal(root.get<Opcao.TipoOpcao>("tipo"), tipo) }
                .and { root, _, cb -> root.get<LocalDate>("dataVencimento").`in`(vencimentos) }
        )
    }

    private fun validar(request: OpcaoRequest) {
        if (request.tipo != null && request.tipo !in listOf(Opcao.TipoOpcao.CALL, Opcao.TipoOpcao.PUT)) {
            throw ValidacaoException("Somente CALL e PUT são permitidos")
        }
        if (request.modalidade != null && request.modalidade !in listOf(Opcao.ModalidadeOpcao.AMERICANA, Opcao.ModalidadeOpcao.EUROPEIA)) {
            throw ValidacaoException("Os valores permitidos para modalidade são somente AMERICANA e EUROPEIA")
        }
        if (request.status != null && request.status !in listOf(Opcao.StatusOpcao.ABERTA, Opcao.StatusOpcao.VENCIDA)) {
            throw ValidacaoException("Os valores permitidos para status são ABERTA e VENCIDA")
        }
        if (request.strike != null && request.strike <= BigDecimal.ZERO) {
            throw ValidacaoException("O strike precisa ser maior do que zero")
        }
        if (request.valorPremio != null && request.valorPremio <= BigDecimal.ZERO) {
            throw ValidacaoException("O valor do prêmio deve ser maior do que zero")
        }
    }

    private fun acaoSpec(acaoNome: String): Specification<Opcao> {
        return Specification { root, _, cb -> cb.equal(root.get<String>("acao").get<String>("nome"), acaoNome.uppercase()) }
    }

    private fun vencimentosSpec(vencimentos: List<String>): Specification<Opcao> {
        val datas = vencimentos.map { LocalDate.parse(it) }
        return Specification { root, _, cb -> root.get<LocalDate>("dataVencimento").`in`(datas) }
    }
}
