package com.carteiraopcoes.controller

import com.carteiraopcoes.service.RolagemService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/rolagem")
class RolagemController(
    private val rolagemService: RolagemService
) {

    @GetMapping
    fun buscarRolagem(
        @RequestParam opcao: String,
        @RequestParam(required = false) vencimentos: List<String>?
    ): ResponseEntity<List<RolagemService.RolagemResponse>> {
        return ResponseEntity.ok(rolagemService.buscarRolagem(opcao, vencimentos))
    }
}
