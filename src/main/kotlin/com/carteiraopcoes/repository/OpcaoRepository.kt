package com.carteiraopcoes.repository

import com.carteiraopcoes.model.entity.Opcao
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository

@Repository
interface OpcaoRepository : JpaRepository<Opcao, String>, JpaSpecificationExecutor<Opcao>
