package com.carteiraopcoes.model.dto

import com.carteiraopcoes.model.entity.Opcao
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

class OpcaoResponse(
    val nome: String,
    val acaoNome: String,
    val tipo: Opcao.TipoOpcao,
    val modalidade: Opcao.ModalidadeOpcao,
    val dataVencimento: LocalDate,
    val strike: BigDecimal,
    val valorPremio: BigDecimal,
    val status: Opcao.StatusOpcao,
    val dataExpiracao: LocalDate,
    val dataAtualizacao: LocalDateTime
)
