package com.carteiraopcoes.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.LocalDateTime

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException::class)
    fun handleRecursoNaoEncontrado(ex: RecursoNaoEncontradoException): ResponseEntity<ErroResponse> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ErroResponse(LocalDateTime.now(), HttpStatus.NOT_FOUND.value(), ex.message ?: "Recurso não encontrado"))
    }

    @ExceptionHandler(ValidacaoException::class)
    fun handleValidacao(ex: ValidacaoException): ResponseEntity<ErroResponse> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ErroResponse(LocalDateTime.now(), HttpStatus.BAD_REQUEST.value(), ex.message ?: "Erro de validação"))
    }

    @ExceptionHandler(ConflitoException::class)
    fun handleConflito(ex: ConflitoException): ResponseEntity<ErroResponse> {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(ErroResponse(LocalDateTime.now(), HttpStatus.CONFLICT.value(), ex.message ?: "Conflito de dados"))
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleMethodArgumentNotValid(ex: MethodArgumentNotValidException): ResponseEntity<ErroResponse> {
        val mensagens = ex.bindingResult.fieldErrors.map { "${it.field}: ${it.defaultMessage}" }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ErroResponse(LocalDateTime.now(), HttpStatus.BAD_REQUEST.value(), mensagens.joinToString("; ")))
    }

    @ExceptionHandler(Exception::class)
    fun handleGeneric(ex: Exception): ResponseEntity<ErroResponse> {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErroResponse(LocalDateTime.now(), HttpStatus.INTERNAL_SERVER_ERROR.value(), "Erro interno: ${ex.message}"))
    }

    data class ErroResponse(
        val timestamp: LocalDateTime,
        val status: Int,
        val mensagem: String
    )
}
