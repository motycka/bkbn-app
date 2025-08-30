package com.motycka.card.application

import arrow.core.Either
import com.motycka.card.infrastructure.CardRepository
import com.motycka.card.presentation.CardDetailResponse
import com.motycka.shared.ApplicationError
import com.motycka.shared.applicationError
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service

@Service
class CardService(
    private val cardRepository: CardRepository,
) {

    fun getAllCards(): Either<ApplicationError, List<CardDetailResponse>> = Either.catch {
        cardRepository.findAll().map { card ->
            CardDetailResponse(
                id = card.id,
                name = card.name,
                pngUrl = card.pngUrl,
                status = card.status
            )
        }
    }.mapLeft { e ->
        applicationError(
            why = "Failed to fetch all cards: ${e.message}",
            exception = e,
            logger = logger
        )
    }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}
