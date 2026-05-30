package com.carteiraopcoes.controller

import com.carteiraopcoes.model.dto.AcaoRequest
import com.carteiraopcoes.model.dto.AcaoResponse
import com.carteiraopcoes.service.AcaoService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/acoes")
class AcaoController(
    private val acaoService: AcaoService
) {

    @PostMapping
    fun criar(@Valid @RequestBody request: AcaoRequest): ResponseEntity<AcaoResponse> {
        return ResponseEntity.status(HttpStatus.CREATED).body(acaoService.criar(request))
    }

    @GetMapping
    fun listarTodas(): ResponseEntity<List<AcaoResponse>> {
        return ResponseEntity.ok(acaoService.listarTodas())
    }

    @GetMapping("/{nome}")
    fun buscarPorNome(@PathVariable nome: String): ResponseEntity<AcaoResponse> {
        return ResponseEntity.ok(acaoService.buscarPorNome(nome))
    }

    @PutMapping("/{nome}")
    fun atualizar(
        @PathVariable nome: String,
        @RequestBody request: Map<String, String>
    ): ResponseEntity<AcaoResponse> {
        val nomeCompleto = request["nomeCompleto"] ?: throw IllegalArgumentException("nomeCompleto é obrigatório")
        return ResponseEntity.ok(acaoService.atualizar(nome, nomeCompleto))
    }

    @DeleteMapping("/{nome}")
    fun deletar(@PathVariable nome: String): ResponseEntity<Void> {
        acaoService.deletar(nome)
        return ResponseEntity.noContent().build()
    }
}
