package com.carteiraopcoes.model.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "opcoes")
data class Opcao(
    @Id
    @Column(name = "nome", length = 8, nullable = false)
    val nome: String,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "acao_nome", nullable = false)
    val acao: Acao,

    @Column(name = "tipo", length = 4, nullable = false)
    @Enumerated(EnumType.STRING)
    val tipo: TipoOpcao,

    @Column(name = "modalidade", length = 10, nullable = false)
    @Enumerated(EnumType.STRING)
    val modalidade: ModalidadeOpcao,

    @Column(name = "data_vencimento", nullable = false)
    val dataVencimento: LocalDate,

    @Column(name = "strike", nullable = false, precision = 10, scale = 2)
    val strike: BigDecimal,

    @Column(name = "valor_premio", nullable = false, precision = 10, scale = 2)
    var valorPremio: BigDecimal,

    @Column(name = "status", length = 10, nullable = false)
    @Enumerated(EnumType.STRING)
    val status: StatusOpcao,

    @Column(name = "data_expiracao", nullable = false)
    val dataExpiracao: LocalDate,

    @Column(name = "data_atualizacao", nullable = false)
    var dataAtualizacao: LocalDateTime = LocalDateTime.now()
) {
    enum class TipoOpcao {
        CALL, PUT
    }

    enum class ModalidadeOpcao {
        AMERICANA, EUROPEIA
    }

    enum class StatusOpcao {
        ABERTA, VENCIDA
    }
}
