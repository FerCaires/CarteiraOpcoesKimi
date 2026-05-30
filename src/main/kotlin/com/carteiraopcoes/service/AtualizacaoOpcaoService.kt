package com.carteiraopcoes.service

import com.carteiraopcoes.client.OpcoesNetClient
import com.carteiraopcoes.model.entity.Acao
import com.carteiraopcoes.model.entity.Opcao
import com.carteiraopcoes.repository.AcaoRepository
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

interface AtualizacaoOpcaoService {
    fun atualizarOpcoes(): Map<String, Any>
}

@Service
class AtualizacaoOpcaoServiceImpl(
    private val opcoesNetClient: OpcoesNetClient,
    private val opcaoService: OpcaoService,
    private val vencimentoService: VencimentoService,
    private val acaoRepository: AcaoRepository
) : AtualizacaoOpcaoService {

    @Scheduled(cron = "0 0 8 * * *", zone = "America/Sao_Paulo")
    @Transactional
    override fun atualizarOpcoes(): Map<String, Any> {
        val vencimentos = vencimentoService.buscarProximosVencimentos(3)
        val acoes = acaoRepository.findAll()

        val recuperadas = mutableListOf<String>()
        val atualizadas = mutableListOf<String>()
        val naoAtualizadas = mutableListOf<Map<String, String>>()

        acoes.forEach { acao ->
            vencimentos.forEach { vencimento ->
                try {
                    val response = opcoesNetClient.buscarOpcoes(
                        idAcao = acao.nome,
                        vencimentos = vencimento.dataVencimento.toString()
                    )

                    if (response.success) {
                        response.data.cotacoesOpcoes.forEach { cotacao ->
                            try {
                                val nomeOpcao = (cotacao[0] as? String)?.split("_")?.firstOrNull()?.uppercase() ?: return@forEach
                                val tipo = when ((cotacao[2] as? String)?.uppercase()) {
                                    "CALL" -> Opcao.TipoOpcao.CALL
                                    "PUT" -> Opcao.TipoOpcao.PUT
                                    else -> return@forEach
                                }
                                val modalidade = when ((cotacao[3] as? String)?.uppercase()) {
                                    "A" -> Opcao.ModalidadeOpcao.AMERICANA
                                    "E" -> Opcao.ModalidadeOpcao.EUROPEIA
                                    else -> return@forEach
                                }
                                val strike = when (val s = cotacao[5]) {
                                    is Number -> BigDecimal(s.toDouble())
                                    else -> BigDecimal.ZERO
                                }.let { if (it <= BigDecimal.ZERO) BigDecimal("0.01") else it }

                                val premio = when (val p = cotacao[8]) {
                                    is Number -> BigDecimal(p.toDouble())
                                    else -> BigDecimal.ZERO
                                }.let { if (it <= BigDecimal.ZERO) BigDecimal("0.01") else it }

                                val opcaoExistente = try {
                                    opcaoService.buscarPorNomeEntity(nomeOpcao)
                                    true
                                } catch (e: Exception) {
                                    false
                                }

                                if (opcaoExistente) {
                                    val opcaoAtual = opcaoService.buscarPorNomeEntity(nomeOpcao)
                                    val atualizada = opcaoAtual.copy(
                                        strike = strike,
                                        valorPremio = premio,
                                        dataAtualizacao = LocalDateTime.now()
                                    )
                                    opcaoService.salvar(atualizada)
                                    atualizadas.add(nomeOpcao)
                                } else {
                                    val novaOpcao = Opcao(
                                        nome = nomeOpcao,
                                        acao = acao,
                                        tipo = tipo,
                                        modalidade = modalidade,
                                        dataVencimento = vencimento.dataVencimento,
                                        strike = strike,
                                        valorPremio = premio,
                                        status = if (vencimento.dataVencimento.isBefore(LocalDate.now())) Opcao.StatusOpcao.VENCIDA else Opcao.StatusOpcao.ABERTA,
                                        dataExpiracao = LocalDate.now().plusMonths(3)
                                    )
                                    opcaoService.salvar(novaOpcao)
                                    atualizadas.add(nomeOpcao)
                                }
                                recuperadas.add(nomeOpcao)
                            } catch (ex: Exception) {
                                naoAtualizadas.add(mapOf("opcao" to (cotacao[0] as? String ?: "desconhecida"), "motivo" to ex.message.orEmpty()))
                            }
                        }
                    }
                } catch (ex: Exception) {
                    naoAtualizadas.add(mapOf("acao" to acao.nome, "vencimento" to vencimento.dataVencimento.toString(), "motivo" to ex.message.orEmpty()))
                }
            }
        }

        return mapOf(
            "recuperadas" to recuperadas.size,
            "atualizadas" to atualizadas.size,
            "naoAtualizadas" to naoAtualizadas.size,
            "detalhesNaoAtualizadas" to naoAtualizadas
        )
    }
}
