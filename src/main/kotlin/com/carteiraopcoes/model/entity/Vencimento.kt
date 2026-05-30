package com.carteiraopcoes.model.entity

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "vencimentos")
data class Vencimento(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    val id: Long? = null,

    @Column(name = "data_vencimento", nullable = false)
    val dataVencimento: LocalDate,

    @Column(name = "tipo", length = 10, nullable = false)
    @Enumerated(EnumType.STRING)
    val tipo: TipoVencimento,

    @Column(name = "status", length = 10, nullable = false)
    @Enumerated(EnumType.STRING)
    val status: StatusVencimento,

    @Column(name = "data_atualizacao", nullable = false)
    var dataAtualizacao: LocalDateTime = LocalDateTime.now()
) {
    enum class TipoVencimento {
        SEMANAL, MENSAL
    }

    enum class StatusVencimento {
        ABERTA, FINALIZADA
    }
}
