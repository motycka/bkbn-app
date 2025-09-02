package com.motycka.card.application

import arrow.core.left
import arrow.core.right
import com.motycka.card.infrastructure.CardRepository
import com.motycka.card.presentation.CardOperationResponse
import com.motycka.card.presentation.CardRequest
import com.motycka.operation.application.GetCardOperationsByOperationIdUseCase
import com.motycka.operation.application.GetProcessingOperationsByAgeUseCase
import com.motycka.operation.application.NewOperationUseCase
import com.motycka.operation.domain.OperationStatus
import com.motycka.shared.Fixtures
import com.motycka.shared.Fixtures.cardOperation
import com.motycka.shared.mapToSet
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import io.mockk.*

class CardDownloadServiceTest : FreeSpec({

    val cardRepository: CardRepository = mockk()
    val newOperation: NewOperationUseCase = mockk()
    val getCardOperationsByOperationId: GetCardOperationsByOperationIdUseCase = mockk()
    val getProcessingOperationsByAge: GetProcessingOperationsByAgeUseCase = mockk()
    val cardDownloadWorker: CardDownloadWorker = mockk()

    val service = CardDownloadService(
        cardRepository = cardRepository,
        newOperation = newOperation,
        getCardOperationsByOperationId = getCardOperationsByOperationId,
        getProcessingOperationsByAge = getProcessingOperationsByAge,
        cardDownloadWorker = cardDownloadWorker
    )

    val operationId = Fixtures.OPERATION_ID
    val cards = setOf(
        Fixtures.CardResponses.LIGHTNING_BOLT,
        Fixtures.CardResponses.BLACK_LOTUS,
        Fixtures.CardResponses.COUNTERSPELL,
    )
    val cardNames = cards.mapToSet { it.name }
    val cardIds = cards.mapToSet { it.id }
    val cardRequest = CardRequest(cardNames = cardNames)

    val cardOperations = listOf(
        cardOperation(
            id = operationId,
            card = Fixtures.CardEntities.LIGHTNING_BOLT,
            operationStatus = OperationStatus.PROCESSING
        ),
        cardOperation(
            id = operationId,
            card = Fixtures.CardEntities.BLACK_LOTUS,
            operationStatus = OperationStatus.PROCESSING
        ),
        cardOperation(
            id = operationId,
            card = Fixtures.CardEntities.COUNTERSPELL,
            operationStatus = OperationStatus.PROCESSING
        )
    )

    beforeEach {
        clearAllMocks()
    }

    "CardDownloadService" - {

        "startCardDownloads" - {

            "should successfully start card downloads and return operation ID" {

                every { cardRepository.getOrCreateCardsByName(names = any()) } returns cardIds
                every { newOperation(cardIds = any()) } returns operationId.right()
                every { getCardOperationsByOperationId(operationId = any()) } returns cardOperations.right()
                every { cardDownloadWorker.queueCardsForProcessing(cardOperations = any()) } just Runs
                every { cardDownloadWorker.startWorkerIfNotRunning() } just Runs

                service.startCardDownloads(cardRequest = cardRequest)
                    .shouldBeRight(
                        CardOperationResponse(
                            operationId = operationId
                        )
                    )

                verify(exactly = 1) {
                    cardDownloadWorker.queueCardsForProcessing(cardOperations = cardOperations)
                    cardDownloadWorker.startWorkerIfNotRunning()
                    cardRepository.getOrCreateCardsByName(names = cardNames)
                    newOperation(cardIds = cardIds)
                    getCardOperationsByOperationId(operationId = operationId)
                }
            }

            "should return error when card repository fails" {
                val runtimeException = RuntimeException("Database connection failed")

                every {
                    cardRepository.getOrCreateCardsByName(names = cardNames)
                } throws runtimeException

                val result = service.startCardDownloads(cardRequest)

                with(result.shouldBeLeft()) {
                    message shouldBe "Failed to upsert cards"
                    exception shouldBe runtimeException
                }

                verify(exactly = 1) {
                    cardRepository.getOrCreateCardsByName(names = cardNames)
                }

                verify(exactly = 0) {
                    newOperation(cardIds = any())
                    getCardOperationsByOperationId(operationId = any())
                    cardDownloadWorker.queueCardsForProcessing(cardOperations = any())
                    cardDownloadWorker.startWorkerIfNotRunning()
                }
            }


        }

        "should return error when new operation use case fails" {

            every { cardRepository.getOrCreateCardsByName(names = any()) } returns cardIds
            every { newOperation(cardIds = any()) } returns Fixtures.applicationError.left()

            val result = service.startCardDownloads(cardRequest)

            result shouldBeLeft Fixtures.applicationError

            verify(exactly = 1) {
                cardRepository.getOrCreateCardsByName(cardNames)
                newOperation(cardIds)
            }

            verify(exactly = 0) {
                getCardOperationsByOperationId(operationId = any())
                cardDownloadWorker.queueCardsForProcessing(cardOperations = any())
                cardDownloadWorker.startWorkerIfNotRunning()
            }
        }

        "should return error when getting card operations fails" {
            every { cardRepository.getOrCreateCardsByName(names = any()) } returns cardIds
            every { newOperation(cardIds = any()) } returns operationId.right()
            every { getCardOperationsByOperationId(operationId = any()) } returns Fixtures.applicationError.left()

            val result = service.startCardDownloads(cardRequest = cardRequest)

            result shouldBeLeft Fixtures.applicationError

            verify(exactly = 1) {
                cardRepository.getOrCreateCardsByName(names = cardNames)
                newOperation(cardIds = cardIds)
                getCardOperationsByOperationId(operationId = operationId)
            }

            verify(exactly = 0) {
                cardDownloadWorker.queueCardsForProcessing(cardOperations = any())
                cardDownloadWorker.startWorkerIfNotRunning()
            }
        }
    }

    "handleApplicationReady" - {
        "should queue processing operations and start worker" {

            every { getProcessingOperationsByAge() } returns cardOperations.right()
            every { cardDownloadWorker.queueCardsForProcessing(cardOperations = cardOperations) } just Runs
            every { cardDownloadWorker.startWorkerIfNotRunning() } just Runs

            service.handleApplicationReady(event = mockk())

            verify(exactly = 1) {
                getProcessingOperationsByAge()
                cardDownloadWorker.queueCardsForProcessing(cardOperations = cardOperations)
                cardDownloadWorker.startWorkerIfNotRunning()
            }
        }
    }
})
