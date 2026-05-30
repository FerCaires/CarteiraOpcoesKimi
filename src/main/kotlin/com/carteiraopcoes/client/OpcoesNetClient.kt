package com.carteiraopcoes.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam

@FeignClient(
    name = "opcoesNetClient",
    url = "\${opcoes.net.url}",
    fallbackFactory = OpcoesNetClientFallbackFactory::class
)
interface OpcoesNetClient {

    @GetMapping("/listaopcoes/completa")
    fun buscarOpcoes(
        @RequestParam au: Boolean = false,
        @RequestParam uinhc: Int = 0,
        @RequestParam idLista: String = "ML",
        @RequestParam idAcao: String,
        @RequestParam listarVencimentos: Boolean = false,
        @RequestParam cotacoes: Boolean = true,
        @RequestParam vencimentos: String
    ): OpcoesNetResponse
}

data class OpcoesNetResponse(
    val success: Boolean,
    val data: OpcoesNetData
)

data class OpcoesNetData(
    val cotacoesOpcoes: List<List<Any?>>
)
