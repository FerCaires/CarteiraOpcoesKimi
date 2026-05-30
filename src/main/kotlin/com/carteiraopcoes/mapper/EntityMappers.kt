package com.carteiraopcoes.mapper

import com.carteiraopcoes.model.dto.*
import com.carteiraopcoes.model.entity.Acao
import com.carteiraopcoes.model.entity.Carteira
import com.carteiraopcoes.model.entity.CarteiraOpcao
import com.carteiraopcoes.model.entity.Opcao
import com.carteiraopcoes.model.entity.Vencimento

fun Acao.toResponse() = AcaoResponse(
    nome = nome,
    nomeCompleto = nomeCompleto,
    dataCriacao = dataCriacao,
    dataAtualizacao = dataAtualizacao
)

fun AcaoRequest.toEntity() = Acao(
    nome = nome.uppercase(),
    nomeCompleto = nomeCompleto
)

fun Vencimento.toResponse() = VencimentoResponse(
    id = id ?: 0,
    dataVencimento = dataVencimento,
    tipo = tipo,
    status = status,
    dataAtualizacao = dataAtualizacao
)

fun VencimentoRequest.toEntity() = Vencimento(
    dataVencimento = dataVencimento ?: throw IllegalArgumentException("Data de vencimento é obrigatória"),
    tipo = tipo ?: throw IllegalArgumentException("Tipo é obrigatório"),
    status = status ?: throw IllegalArgumentException("Status é obrigatório")
)

fun Opcao.toResponse() = OpcaoResponse(
    nome = nome,
    acaoNome = acao.nome,
    tipo = tipo,
    modalidade = modalidade,
    dataVencimento = dataVencimento,
    strike = strike,
    valorPremio = valorPremio,
    status = status,
    dataExpiracao = dataExpiracao,
    dataAtualizacao = dataAtualizacao
)

fun Carteira.toResponse() = CarteiraResponse(
    id = id ?: 0,
    nome = nome,
    status = status,
    dataCriacao = dataCriacao,
    dataAtualizacao = dataAtualizacao
)

fun CarteiraOpcao.toResponse() = CarteiraOpcaoResponse(
    id = id ?: 0,
    carteiraId = carteira.id ?: 0,
    acaoNome = acaoNome,
    opcaoNome = opcao.nome,
    quantidade = quantidade,
    premioRecebido = premioRecebido,
    situacao = situacao,
    dataCriacao = dataCriacao,
    dataAtualizacao = dataAtualizacao
)
