package com.carteiraopcoes.repository

import com.carteiraopcoes.model.entity.Carteira
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface CarteiraRepository : JpaRepository<Carteira, Long> {
    fun existsByNome(nome: String): Boolean
    fun findByNome(nome: String): Optional<Carteira>
}
