package com.carteiraopcoes.model.dto

import com.carteiraopcoes.model.entity.CarteiraOpcao
import java.math.BigDecimal
import java.time.LocalDateTime

class CarteiraOpcaoResponse(
    val id: Long,
    val carteiraId: Long,
    val acaoNome: String,
    val opcaoNome: String,
    val quantidade: Int,
    val premioRecebido: BigDecimal,
    val situacao: CarteiraOpcao.SituacaoCarteiraOpcao,
    val dataCriacao: LocalDateTime,
    val dataAtualizacao: LocalDateTime
)
