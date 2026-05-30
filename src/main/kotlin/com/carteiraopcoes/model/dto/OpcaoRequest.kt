package com.carteiraopcoes.model.dto

import com.carteiraopcoes.model.entity.Opcao
import jakarta.validation.constraints.*
import java.math.BigDecimal
import java.time.LocalDate

class OpcaoRequest {
    @field:NotBlank(message = "O nome da opção é obrigatório")
    @field:Size(min = 6, max = 8, message = "O nome da opção deve ter entre 6 e 8 caracteres")
    val nome: String = ""

    @field:NotBlank(message = "A ação é obrigatória")
    @field:Size(min = 5, max = 6, message = "A ação deve ter entre 5 e 6 caracteres")
    val acaoNome: String = ""

    @field:NotNull(message = "O tipo é obrigatório")
    val tipo: Opcao.TipoOpcao? = null

    @field:NotNull(message = "A modalidade é obrigatória")
    val modalidade: Opcao.ModalidadeOpcao? = null

    @field:NotNull(message = "A data de vencimento é obrigatória")
    val dataVencimento: LocalDate? = null

    @field:NotNull(message = "O strike é obrigatório")
    @field:DecimalMin(value = "0.01", inclusive = true, message = "O strike deve ser maior que zero")
    val strike: BigDecimal? = null

    @field:NotNull(message = "O valor do prêmio é obrigatório")
    @field:DecimalMin(value = "0.01", inclusive = true, message = "O valor do prêmio deve ser maior que zero")
    val valorPremio: BigDecimal? = null

    @field:NotNull(message = "O status é obrigatório")
    val status: Opcao.StatusOpcao? = null

    val dataExpiracao: LocalDate? = null
}
