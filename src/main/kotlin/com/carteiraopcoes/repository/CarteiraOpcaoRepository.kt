package com.carteiraopcoes.repository

import com.carteiraopcoes.model.entity.CarteiraOpcao
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface CarteiraOpcaoRepository : JpaRepository<CarteiraOpcao, Long> {
    fun existsByCarteiraIdAndOpcaoNome(carteiraId: Long, opcaoNome: String): Boolean
    fun findByCarteiraIdAndOpcaoNome(carteiraId: Long, opcaoNome: String): Optional<CarteiraOpcao>
}
