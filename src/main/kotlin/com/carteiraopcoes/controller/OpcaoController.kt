package com.carteiraopcoes.controller

import com.carteiraopcoes.model.dto.OpcaoRequest
import com.carteiraopcoes.model.dto.OpcaoResponse
import com.carteiraopcoes.service.OpcaoService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/opcoes")
class OpcaoController(
    private val opcaoService: OpcaoService
) {

    @PostMapping
    fun criar(@Valid @RequestBody request: OpcaoRequest): ResponseEntity<OpcaoResponse> {
        return ResponseEntity.status(HttpStatus.CREATED).body(opcaoService.criar(request))
    }

    @PostMapping("/lote")
    fun criarLote(@RequestBody requests: List<OpcaoRequest>): ResponseEntity<Map<String, Any>> {
        return ResponseEntity.status(HttpStatus.CREATED).body(opcaoService.criarLote(requests))
    }

    @GetMapping("/{nome}")
    fun buscarPorNome(@PathVariable nome: String): ResponseEntity<OpcaoResponse> {
        return ResponseEntity.ok(opcaoService.buscarPorNome(nome))
    }

    @GetMapping
    fun listar(
        @RequestParam(required = false) acao: String?,
        @RequestParam(required = false) vencimentos: List<String>?
    ): ResponseEntity<List<OpcaoResponse>> {
        return ResponseEntity.ok(opcaoService.listar(acao, vencimentos))
    }

    @PutMapping("/{nome}")
    fun atualizar(
        @PathVariable nome: String,
        @Valid @RequestBody request: OpcaoRequest
    ): ResponseEntity<OpcaoResponse> {
        return ResponseEntity.ok(opcaoService.atualizar(nome, request))
    }
}
