package com.carteiraopcoes.model.dto

import com.carteiraopcoes.model.entity.Vencimento
import jakarta.validation.constraints.NotNull
import java.time.LocalDate

class VencimentoRequest {
    @field:NotNull(message = "A data de vencimento é obrigatória")
    val dataVencimento: LocalDate? = null

    @field:NotNull(message = "O tipo é obrigatório")
    val tipo: Vencimento.TipoVencimento? = null

    @field:NotNull(message = "O status é obrigatório")
    val status: Vencimento.StatusVencimento? = null
}
