package com.carteiraopcoes.repository

import com.carteiraopcoes.model.entity.Vencimento
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository

@Repository
interface VencimentoRepository : JpaRepository<Vencimento, Long>, JpaSpecificationExecutor<Vencimento>
