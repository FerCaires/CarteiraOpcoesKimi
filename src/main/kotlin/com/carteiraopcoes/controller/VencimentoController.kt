package com.carteiraopcoes.controller

import com.carteiraopcoes.model.dto.VencimentoRequest
import com.carteiraopcoes.model.dto.VencimentoResponse
import com.carteiraopcoes.service.VencimentoService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/vencimentos")
class VencimentoController(
    private val vencimentoService: VencimentoService
) {

    @PostMapping
    fun criar(@Valid @RequestBody request: VencimentoRequest): ResponseEntity<VencimentoResponse> {
        return ResponseEntity.status(HttpStatus.CREATED).body(vencimentoService.criar(request))
    }

    @GetMapping
    fun listar(
        @RequestParam(required = false) tipo: String?,
        @RequestParam(required = false) status: String?
    ): ResponseEntity<List<VencimentoResponse>> {
        return ResponseEntity.ok(vencimentoService.listar(tipo, status))
    }

    @GetMapping("/{id}")
    fun buscarPorId(@PathVariable id: Long): ResponseEntity<VencimentoResponse> {
        return ResponseEntity.ok(vencimentoService.buscarPorId(id))
    }

    @PutMapping("/{id}")
    fun atualizar(
        @PathVariable id: Long,
        @Valid @RequestBody request: VencimentoRequest
    ): ResponseEntity<VencimentoResponse> {
        return ResponseEntity.ok(vencimentoService.atualizar(id, request))
    }

    @DeleteMapping("/{id}")
    fun deletar(@PathVariable id: Long): ResponseEntity<Void> {
        vencimentoService.deletar(id)
        return ResponseEntity.noContent().build()
    }
}
