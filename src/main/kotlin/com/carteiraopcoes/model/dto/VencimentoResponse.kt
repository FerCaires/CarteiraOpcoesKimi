package com.carteiraopcoes.model.dto

import com.carteiraopcoes.model.entity.Vencimento
import java.time.LocalDate
import java.time.LocalDateTime

class VencimentoResponse(
    val id: Long,
    val dataVencimento: LocalDate,
    val tipo: Vencimento.TipoVencimento,
    val status: Vencimento.StatusVencimento,
    val dataAtualizacao: LocalDateTime
)
