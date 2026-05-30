package com.carteiraopcoes.model.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "acoes")
data class Acao(
    @Id
    @Column(name = "nome", length = 5, nullable = false)
    val nome: String,

    @Column(name = "nome_completo", length = 50, nullable = false)
    val nomeCompleto: String,

    @Column(name = "data_criacao", nullable = false)
    val dataCriacao: LocalDateTime = LocalDateTime.now(),

    @Column(name = "data_atualizacao", nullable = false)
    var dataAtualizacao: LocalDateTime = LocalDateTime.now()
)
