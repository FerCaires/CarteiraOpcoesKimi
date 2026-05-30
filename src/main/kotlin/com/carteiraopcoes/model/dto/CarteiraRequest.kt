package com.carteiraopcoes.model.dto

import com.carteiraopcoes.model.entity.Carteira
import jakarta.validation.constraints.NotBlank

class CarteiraRequest {
    @field:NotBlank(message = "O nome da carteira é obrigatório")
    val nome: String = ""
}
