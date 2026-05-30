package com.carteiraopcoes.controller

import com.carteiraopcoes.model.dto.CarteiraOpcaoRequest
import com.carteiraopcoes.model.dto.CarteiraOpcaoResponse
import com.carteiraopcoes.service.CarteiraOpcaoService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/carteiras/{carteiraId}/opcoes")
class CarteiraOpcaoController(
    private val carteiraOpcaoService: CarteiraOpcaoService
) {

    @PostMapping
    fun criar(
        @PathVariable carteiraId: Long,
        @Valid @RequestBody request: CarteiraOpcaoRequest
    ): ResponseEntity<CarteiraOpcaoResponse> {
        return ResponseEntity.status(HttpStatus.CREATED).body(carteiraOpcaoService.criar(carteiraId, request))
    }

    @PutMapping("/{opcaoNome}")
    fun atualizar(
        @PathVariable carteiraId: Long,
        @PathVariable opcaoNome: String,
        @Valid @RequestBody request: CarteiraOpcaoRequest
    ): ResponseEntity<CarteiraOpcaoResponse> {
        return ResponseEntity.ok(carteiraOpcaoService.atualizar(carteiraId, opcaoNome, request))
    }
}
