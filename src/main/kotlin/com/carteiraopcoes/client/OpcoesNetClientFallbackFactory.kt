package com.carteiraopcoes.client

import org.springframework.cloud.openfeign.FallbackFactory
import org.springframework.stereotype.Component

@Component
class OpcoesNetClientFallbackFactory : FallbackFactory<OpcoesNetClient> {
    override fun create(cause: Throwable): OpcoesNetClient {
        return object : OpcoesNetClient {
            override fun buscarOpcoes(
                au: Boolean,
                uinhc: Int,
                idLista: String,
                idAcao: String,
                listarVencimentos: Boolean,
                cotacoes: Boolean,
                vencimentos: String
            ): OpcoesNetResponse {
                throw RuntimeException("API opcoes.net.br indisponível: ${cause.message}")
            }
        }
    }
}
