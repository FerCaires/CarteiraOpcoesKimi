package com.carteiraopcoes.model.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

class AcaoRequest {
    @field:NotBlank(message = "O nome da ação é obrigatório")
    @field:Size(min = 5, max = 5, message = "O nome da ação deve conter exatamente 5 caracteres")
    val nome: String = ""

    @field:NotBlank(message = "O nome completo é obrigatório")
    @field:Size(min = 4, max = 50, message = "O nome completo deve ter entre 4 e 50 caracteres")
    val nomeCompleto: String = ""
}
