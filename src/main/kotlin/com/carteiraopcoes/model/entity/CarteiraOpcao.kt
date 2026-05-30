package com.carteiraopcoes.model.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(
    name = "carteira_opcoes",
    uniqueConstraints = [
        UniqueConstraint(columnNames = ["carteira_id", "opcao_nome"])
    ]
)
data class CarteiraOpcao(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carteira_id", nullable = false)
    val carteira: Carteira,

    @Column(name = "acao_nome", length = 5, nullable = false)
    val acaoNome: String,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "opcao_nome", nullable = false)
    val opcao: Opcao,

    @Column(name = "quantidade", nullable = false)
    val quantidade: Int,

    @Column(name = "premio_recebido", nullable = false, precision = 10, scale = 2)
    val premioRecebido: BigDecimal,

    @Column(name = "situacao", length = 15, nullable = false)
    @Enumerated(EnumType.STRING)
    val situacao: SituacaoCarteiraOpcao,

    @Column(name = "data_criacao", nullable = false)
    val dataCriacao: LocalDateTime = LocalDateTime.now(),

    @Column(name = "data_atualizacao", nullable = false)
    var dataAtualizacao: LocalDateTime = LocalDateTime.now()
) {
    enum class SituacaoCarteiraOpcao {
        ABERTA, EXERCIDA, ROLADA, FINALIZADA
    }
}
