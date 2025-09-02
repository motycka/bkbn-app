package com.motycka.card.application

import arrow.core.Either
import arrow.core.raise.either
import arrow.core.right
import com.motycka.card.infrastructure.CardRepository
import com.motycka.card.presentation.CardOperationResponse
import com.motycka.card.presentation.CardRequest
import com.motycka.operation.application.GetCardOperationsByOperationIdUseCase
import com.motycka.operation.application.GetProcessingOperationsByAgeUseCase
import com.motycka.operation.application.NewOperationUseCase
import com.motycka.shared.ApplicationError
import com.motycka.shared.applicationError
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Service

@Service
class CardDownloadService internal constructor(
    private val cardRepository: CardRepository,
    private val newOperation: NewOperationUseCase,
    private val getCardOperationsByOperationId: GetCardOperationsByOperationIdUseCase,
    private val getProcessingOperationsByAge: GetProcessingOperationsByAgeUseCase,
    private val cardDownloadWorker: CardDownloadWorker
) {

    @EventListener
    fun handleApplicationReady(event: ApplicationReadyEvent) {
        either {
            logger.info { "Starting card download worker on application ready" }
            val cardOperations = getProcessingOperationsByAge().bind()
            cardDownloadWorker.queueCardsForProcessing(cardOperations)
            cardDownloadWorker.startWorkerIfNotRunning()
        }
    }

    fun startCardDownloads(cardRequest: CardRequest): Either<ApplicationError, CardOperationResponse> = either {
        val cardsIds = getOrCreateCards(cardRequest.cardNames).bind()
        val operationId = newOperation(cardIds = cardsIds).bind()

        logger.info { "Queueing cards for new operation: $operationId" }

        val cardOperations = getCardOperationsByOperationId(operationId).bind()
        cardDownloadWorker.queueCardsForProcessing(cardOperations)
        cardDownloadWorker.startWorkerIfNotRunning()

        return CardOperationResponse(
            operationId = operationId
        ).right()
    }


    private fun getOrCreateCards(cardNames: Set<String>) = Either.catch {
        cardRepository.getOrCreateCardsByName(cardNames)
    }.mapLeft { e ->
        applicationError(
            why = "Failed to upsert cards",
            exception = e,
            logger = logger
        )
    }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}
