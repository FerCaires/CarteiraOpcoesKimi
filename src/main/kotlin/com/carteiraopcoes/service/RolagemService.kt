package com.carteiraopcoes.service

import com.carteiraopcoes.exception.RecursoNaoEncontradoException
import com.carteiraopcoes.exception.ValidacaoException
import com.carteiraopcoes.model.entity.Opcao
import com.carteiraopcoes.model.entity.Vencimento
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate

interface RolagemService {
    fun buscarRolagem(opcaoNome: String, vencimentos: List<String>?): List<RolagemResponse>

    data class RolagemResponse(
        val opcaoInformada: String,
        val strikeInformada: BigDecimal,
        val vencimentoInformada: LocalDate,
        val opcaoAnalisada: String,
        val strikeAnalisada: BigDecimal,
        val vencimentoAnalisada: LocalDate,
        val deltaPremio: BigDecimal,
        val deltaStrike: BigDecimal,
        val tipoRolagem: TipoRolagem
    )

    enum class TipoRolagem {
        POSITIVA_COM_REDUCAO_DE_STRIKE,
        POSITIVA_COM_AUMENTO_DE_STRIKE,
        NEGATIVA
    }
}

@Service
class RolagemServiceImpl(
    private val opcaoService: OpcaoService,
    private val vencimentoService: VencimentoService
) : RolagemService {

    @Transactional(readOnly = true)
    override fun buscarRolagem(opcaoNome: String, vencimentos: List<String>?): List<RolagemService.RolagemResponse> {
        if (opcaoNome.isBlank()) {
            throw ValidacaoException("A opção é obrigatória")
        }

        val opcaoInformada = opcaoService.buscarPorNomeEntity(opcaoNome)

        val datasVencimentos = if (vencimentos.isNullOrEmpty()) {
            vencimentoService.buscarProximosVencimentos(3).map { it.dataVencimento }
        } else {
            vencimentos.map { LocalDate.parse(it) }
        }

        val opcoesAnalisadas = opcaoService.listarPorAcaoETipoEVencimentos(
            opcaoInformada.acao.nome,
            opcaoInformada.tipo,
            datasVencimentos
        ).filter { it.nome != opcaoInformada.nome }

        return opcoesAnalisadas.map { opcaoAnalisada ->
            val deltaPremio = opcaoAnalisada.valorPremio.subtract(opcaoInformada.valorPremio)
            val deltaStrike = opcaoAnalisada.strike.subtract(opcaoInformada.strike)
            val tipoRolagem = classificarRolagem(deltaPremio, deltaStrike)

            RolagemService.RolagemResponse(
                opcaoInformada = opcaoInformada.nome,
                strikeInformada = opcaoInformada.strike,
                vencimentoInformada = opcaoInformada.dataVencimento,
                opcaoAnalisada = opcaoAnalisada.nome,
                strikeAnalisada = opcaoAnalisada.strike,
                vencimentoAnalisada = opcaoAnalisada.dataVencimento,
                deltaPremio = deltaPremio,
                deltaStrike = deltaStrike,
                tipoRolagem = tipoRolagem
            )
        }.sortedByDescending { it.deltaPremio }
    }

    private fun classificarRolagem(deltaPremio: BigDecimal, deltaStrike: BigDecimal): RolagemService.TipoRolagem {
        return when {
            deltaPremio > BigDecimal.ZERO && deltaStrike < BigDecimal.ZERO ->
                RolagemService.TipoRolagem.POSITIVA_COM_REDUCAO_DE_STRIKE
            deltaPremio > BigDecimal.ZERO && deltaStrike > BigDecimal.ZERO ->
                RolagemService.TipoRolagem.POSITIVA_COM_AUMENTO_DE_STRIKE
            else ->
                RolagemService.TipoRolagem.NEGATIVA
        }
    }
}
