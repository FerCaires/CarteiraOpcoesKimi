package com.carteiraopcoes.model.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "carteiras")
data class Carteira(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    val id: Long? = null,

    @Column(name = "nome", length = 100, nullable = false, unique = true)
    val nome: String,

    @Column(name = "status", length = 10, nullable = false)
    @Enumerated(EnumType.STRING)
    val status: StatusCarteira,

    @Column(name = "data_criacao", nullable = false)
    val dataCriacao: LocalDateTime = LocalDateTime.now(),

    @Column(name = "data_atualizacao", nullable = false)
    var dataAtualizacao: LocalDateTime = LocalDateTime.now()
) {
    enum class StatusCarteira {
        ATIVA, INATIVA
    }
}
