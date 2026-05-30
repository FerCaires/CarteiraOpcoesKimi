package com.carteiraopcoes.repository

import com.carteiraopcoes.model.entity.Acao
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface AcaoRepository : JpaRepository<Acao, String>
