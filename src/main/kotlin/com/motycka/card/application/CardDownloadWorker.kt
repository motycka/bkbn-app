package com.motycka.card.application

import arrow.core.raise.either
import com.motycka.card.domain.CardDownloadTask
import com.motycka.card.domain.CardId
import com.motycka.card.domain.CardStatus
import com.motycka.card.infrastructure.CardRepository
import com.motycka.config.ApplicationConfigurationProperties
import com.motycka.operation.domain.CardOperation
import com.motycka.operation.domain.OperationId
import com.motycka.operation.infrastructure.CardOperationRepository
import com.motycka.scryfall.ScryfallService
import com.motycka.shared.applicationError
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Component
import java.util.concurrent.BlockingQueue
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.atomic.AtomicBoolean

@Component
internal class CardDownloadWorker(
    private val cardRepository: CardRepository,
    private val cardOperationRepository: CardOperationRepository,
    private val scryfallService: ScryfallService,
    private val operationStatusNotifier: OperationStatusNotifier,
    private val config: ApplicationConfigurationProperties,
) {

    // Global queue for all card download tasks across all operations
    private val downloadQueue: BlockingQueue<CardDownloadTask> = LinkedBlockingQueue()

    // Track active operations to prevent duplicate processing
    private val activeOperations = ConcurrentHashMap.newKeySet<OperationId>()

    // Single consumer worker running flag, supports only one worker at a time
    private val workerRunning = AtomicBoolean(false)

    fun queueCardsForProcessing(cardOperations: List<CardOperation>) {
        cardOperations.groupBy { it.operationId }.forEach { (operationId, cards) ->
            if (activeOperations.add(operationId)) {
                logger.info { "Queuing ${cards.size} cards for operation $operationId" }
                cards.forEach { cardOp ->
                    val task = CardDownloadTask(
                        cardId = cardOp.cardId,
                        cardName = cardOp.cardName,
                        operationId = cardOp.operationId
                    )
                    downloadQueue.offer(task)
                    logger.debug { "Queued card '${cardOp.cardName}' for operation $operationId" }
                }
            }
        }
    }

    fun startWorkerIfNotRunning() {
        if (workerRunning.compareAndSet(false, true)) {
            logger.info { "Starting card download worker" }
            CompletableFuture.runAsync {
                logger.info { "Card download worker started. Download queue size = ${downloadQueue.size}" }

                while (true) {
                    val task = downloadQueue.take()
                    logger.debug { "Processing card '${task.cardName}' from operation ${task.operationId}" }

                    processCard(task)

                    // Rate limiting - wait before processing the next card.
                    Thread.sleep(config.downloadDelayMs)
                }

            }.whenComplete { _, throwable ->
                workerRunning.set(false)
                throwable?.let { logger.error(throwable) { "Card download worker failed" } }
            }
        }
    }

    private fun processCard(task: CardDownloadTask) {
        logger.debug { "Downloading card: ${task.cardName}" }

        either {
            scryfallService.getCardPngUrl(task.cardName).bind()
        }.fold(
            ifLeft = { error ->
                logger.error { "Failed to download card '${task.cardName}': ${error.message}" }
                updateCard(task.cardId, task.operationId, CardStatus.FAILURE, null)
            },
            ifRight = { pngUrl ->
                logger.debug { "Successfully downloaded card '${task.cardName}'" }
                updateCard(task.cardId, task.operationId, CardStatus.SUCCESS, pngUrl)
            }
        )

        operationStatusNotifier.notifyCardProcessingComplete(task.operationId)
    }

    private fun updateCard(cardId: CardId, operationId: OperationId, status: CardStatus, pngUrl: String?) = arrow.core.Either.catch {
        // Update the card entity
        val cardUpdated = cardRepository.updateCard(cardId, status, pngUrl)
        logger.debug { "Updated card $cardId status to $status (rows affected: $cardUpdated)" }
        
        // Update the card operation entity
        val cardOpUpdated = cardOperationRepository.updateCardOperationStatus(operationId, cardId, status)
        logger.debug { "Updated card operation $operationId-$cardId status to $status (rows affected: $cardOpUpdated)" }
        
        cardUpdated + cardOpUpdated
    }.mapLeft { e ->
        applicationError(
            why = "Failed to update card status for card $cardId in operation $operationId",
            exception = e,
            logger = logger
        )
    }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}
