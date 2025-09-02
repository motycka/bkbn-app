package com.motycka.card.presentation

import arrow.core.Either
import com.motycka.card.application.CardDownloadService
import com.motycka.card.application.CardService
import com.motycka.shared.toResponseEntity
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*


@RestController
@RequestMapping("/api/cards")
class CardController(
    private val cardService: CardService,
    private val cardDownloadService: CardDownloadService
) {

    @PostMapping
    fun postCards(
        @RequestBody request: CardRequest,
    ): ResponseEntity<Any> {
        return when (val result = validateCardRequest(request)) {
            is Either.Right -> {
                cardDownloadService.startCardDownloads(cardRequest = request)
                    .toResponseEntity(HttpStatus.CREATED)
            }
            is Either.Left -> {
                val errors = result.value.map { it.message }
                ResponseEntity.badRequest().body(mapOf("errors" to errors))
            }

        }
    }

    @GetMapping
    fun getCards(): ResponseEntity<Any> {
        return cardService.getAllCards()
            .toResponseEntity(HttpStatus.OK)
    }

}
