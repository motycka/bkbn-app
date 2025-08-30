package com.motycka.card.presentation

import com.motycka.card.application.CardDownloadService
import com.motycka.card.application.CardService
import com.motycka.operation.domain.OperationId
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
        @RequestBody cardRequest: CardRequest,
    ): ResponseEntity<OperationId> {
        return cardDownloadService.startCardDownloads(cardRequest = cardRequest)
            .toResponseEntity(HttpStatus.CREATED)
    }

    @GetMapping
    fun getCards(): ResponseEntity<List<CardDetailResponse>> {
        return cardService.getAllCards()
            .toResponseEntity(HttpStatus.OK)
    }

}
