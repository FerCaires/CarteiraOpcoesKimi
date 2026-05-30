package com.carteiraopcoes.model.dto

import com.carteiraopcoes.model.entity.CarteiraOpcao
import jakarta.validation.constraints.*
import java.math.BigDecimal

class CarteiraOpcaoRequest {
    @field:NotBlank(message = "O nome da ação é obrigatório")
    val acaoNome: String = ""

    @field:NotBlank(message = "O nome da opção é obrigatório")
    val opcaoNome: String = ""

    @field:NotNull(message = "A quantidade é obrigatória")
    @field:Min(value = 1, message = "A quantidade deve ser maior que zero")
    @field:AssertTrue(message = "A quantidade deve ser múltiplo de 100")
    val quantidade: Int? = null

    @field:NotNull(message = "O prêmio recebido é obrigatório")
    @field:DecimalMin(value = "0.01", inclusive = true, message = "O prêmio recebido deve ser maior que zero")
    val premioRecebido: BigDecimal? = null

    @field:NotNull(message = "A situação é obrigatória")
    val situacao: CarteiraOpcao.SituacaoCarteiraOpcao? = null
}
