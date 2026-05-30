package com.carteiraopcoes.service

import com.carteiraopcoes.exception.RecursoNaoEncontradoException
import com.carteiraopcoes.exception.ValidacaoException
import com.carteiraopcoes.mapper.toEntity
import com.carteiraopcoes.mapper.toResponse
import com.carteiraopcoes.model.dto.VencimentoRequest
import com.carteiraopcoes.model.dto.VencimentoResponse
import com.carteiraopcoes.model.entity.Vencimento
import com.carteiraopcoes.repository.VencimentoRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

interface VencimentoService {
    fun criar(request: VencimentoRequest): VencimentoResponse
    fun listar(tipo: String?, status: String?): List<VencimentoResponse>
    fun buscarPorId(id: Long): VencimentoResponse
    fun atualizar(id: Long, request: VencimentoRequest): VencimentoResponse
    fun deletar(id: Long)
    fun buscarProximosVencimentos(quantidade: Int): List<Vencimento>
}

@Service
class VencimentoServiceImpl(
    private val vencimentoRepository: VencimentoRepository
) : VencimentoService {

    @Transactional
    override fun criar(request: VencimentoRequest): VencimentoResponse {
        if (request.dataVencimento?.isBefore(LocalDate.now()) == true) {
            throw ValidacaoException("Só podem ser cadastradas datas futuras")
        }
        val vencimento = request.toEntity()
        return vencimentoRepository.save(vencimento).toResponse()
    }

    @Transactional(readOnly = true)
    override fun listar(tipo: String?, status: String?): List<VencimentoResponse> {
        tipo?.let {
            if (it.uppercase() !in listOf("SEMANAL", "MENSAL")) {
                throw ValidacaoException("Os valores permitidos para tipo são apenas MENSAL e SEMANAL")
            }
        }
        status?.let {
            if (it.uppercase() !in listOf("ABERTA", "FINALIZADA")) {
                throw ValidacaoException("Os valores permitidos para status são apenas ABERTA e FINALIZADA")
            }
        }

        val spec = Specification.where<Vencimento>(null)
            .and(tipo?.let { tipoSpec(it) })
            .and(status?.let { statusSpec(it) })

        val pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "dataVencimento"))
        return vencimentoRepository.findAll(spec ?: Specification.where(null), pageable).content
            .filter { it.status == Vencimento.StatusVencimento.ABERTA }
            .map { it.toResponse() }
    }

    @Transactional(readOnly = true)
    override fun buscarPorId(id: Long): VencimentoResponse {
        val vencimento = vencimentoRepository.findById(id)
            .orElseThrow { RecursoNaoEncontradoException("Vencimento $id não encontrado") }
        return vencimento.toResponse()
    }

    @Transactional
    override fun atualizar(id: Long, request: VencimentoRequest): VencimentoResponse {
        val vencimento = vencimentoRepository.findById(id)
            .orElseThrow { RecursoNaoEncontradoException("Vencimento $id não encontrado") }

        val tipo = request.tipo ?: throw ValidacaoException("O tipo é obrigatório e os valores válidos são MENSAL e SEMANAL")
        val status = request.status ?: throw ValidacaoException("O status é obrigatório e os valores válidos são ABERTA e FINALIZADA")

        val atualizado = vencimento.copy(
            dataVencimento = request.dataVencimento ?: vencimento.dataVencimento,
            tipo = tipo,
            status = status,
            dataAtualizacao = java.time.LocalDateTime.now()
        )
        return vencimentoRepository.save(atualizado).toResponse()
    }

    @Transactional
    override fun deletar(id: Long) {
        val vencimento = vencimentoRepository.findById(id)
            .orElseThrow { RecursoNaoEncontradoException("Vencimento $id não encontrado") }
        vencimentoRepository.delete(vencimento)
    }

    @Transactional(readOnly = true)
    override fun buscarProximosVencimentos(quantidade: Int): List<Vencimento> {
        val pageable = PageRequest.of(0, quantidade, Sort.by(Sort.Direction.ASC, "dataVencimento"))
        return vencimentoRepository.findAll(
            Specification.where<Vencimento>(null)
                .and { root, _, cb -> cb.greaterThan(root.get("dataVencimento"), LocalDate.now()) }
                .and { root, _, cb -> cb.equal(root.get<Vencimento.StatusVencimento>("status"), Vencimento.StatusVencimento.ABERTA) },
            pageable
        ).content
    }

    private fun tipoSpec(tipo: String): Specification<Vencimento> {
        return Specification { root, _, cb -> cb.equal(root.get<Vencimento.TipoVencimento>("tipo"), Vencimento.TipoVencimento.valueOf(tipo.uppercase())) }
    }

    private fun statusSpec(status: String): Specification<Vencimento> {
        return Specification { root, _, cb -> cb.equal(root.get<Vencimento.StatusVencimento>("status"), Vencimento.StatusVencimento.valueOf(status.uppercase())) }
    }
}
