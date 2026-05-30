package com.carteiraopcoes.model.dto

import java.time.LocalDateTime

class AcaoResponse(
    val nome: String,
    val nomeCompleto: String,
    val dataCriacao: LocalDateTime,
    val dataAtualizacao: LocalDateTime
)
