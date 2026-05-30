package com.carteiraopcoes.model.dto

import com.carteiraopcoes.model.entity.Carteira
import java.time.LocalDateTime

class CarteiraResponse(
    val id: Long,
    val nome: String,
    val status: Carteira.StatusCarteira,
    val dataCriacao: LocalDateTime,
    val dataAtualizacao: LocalDateTime
)
