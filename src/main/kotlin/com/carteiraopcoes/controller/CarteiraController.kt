package com.carteiraopcoes.controller

import com.carteiraopcoes.model.dto.CarteiraRequest
import com.carteiraopcoes.model.dto.CarteiraResponse
import com.carteiraopcoes.service.CarteiraService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/carteiras")
class CarteiraController(
    private val carteiraService: CarteiraService
) {

    @PostMapping
    fun criar(@Valid @RequestBody request: CarteiraRequest): ResponseEntity<CarteiraResponse> {
        return ResponseEntity.status(HttpStatus.CREATED).body(carteiraService.criar(request))
    }

    @GetMapping("/{id}")
    fun buscarPorId(@PathVariable id: Long): ResponseEntity<CarteiraResponse> {
        return ResponseEntity.ok(carteiraService.buscarPorId(id))
    }

    @PutMapping("/{id}")
    fun atualizarNome(
        @PathVariable id: Long,
        @RequestBody request: Map<String, String>
    ): ResponseEntity<CarteiraResponse> {
        val nome = request["nome"] ?: throw IllegalArgumentException("nome é obrigatório")
        return ResponseEntity.ok(carteiraService.atualizarNome(id, nome))
    }

    @DeleteMapping("/{id}")
    fun deletar(@PathVariable id: Long): ResponseEntity<Void> {
        carteiraService.deletar(id)
        return ResponseEntity.noContent().build()
    }
}
