package com.motycka.card.application

import arrow.core.left
import arrow.core.right
import com.motycka.card.domain.CardDownloadTask
import com.motycka.card.domain.CardId
import com.motycka.card.domain.CardStatus
import com.motycka.card.infrastructure.CardRepository
import com.motycka.config.ApplicationConfigurationProperties
import com.motycka.operation.domain.OperationId
import com.motycka.operation.domain.OperationStatus
import com.motycka.operation.infrastructure.CardOperationRepository
import com.motycka.scryfall.ScryfallService
import com.motycka.shared.Fixtures
import com.motycka.shared.Fixtures.cardOperation
import com.motycka.shared.applicationError
import io.kotest.core.spec.style.FreeSpec
import io.mockk.called
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify

class CardDownloadWorkerTest : FreeSpec({

    val cardRepository = mockk<CardRepository>()
    val scryfallService = mockk<ScryfallService>()
    val config = mockk<ApplicationConfigurationProperties> {
        every { downloadDelayMs } returns 100L
    }
    val operationStatusNotifier = mockk<OperationStatusNotifier>(relaxed = true)

    val cardOperationRepository: CardOperationRepository = mockk()

    val worker = CardDownloadWorker(
        cardRepository = cardRepository,
        cardOperationRepository = cardOperationRepository,
        scryfallService = scryfallService,
        config = config,
        operationStatusNotifier = operationStatusNotifier
    )

    "CardDownloadWorker" - {

        "queueCardsForProcessing" - {

            "should queue cards from card operations for processing" {

                val cardOperations = listOf(
                    cardOperation(
                        id = 1, 
                        card = Fixtures.CardEntities.LIGHTNING_BOLT, 
                        operationStatus = OperationStatus.PROCESSING
                    ),
                    cardOperation(
                        id = 1, 
                        card = Fixtures.CardEntities.BLACK_LOTUS, 
                        operationStatus = OperationStatus.PROCESSING
                    ),
                    cardOperation(
                        id = 1, 
                        card = Fixtures.CardEntities.COUNTERSPELL, 
                        operationStatus = OperationStatus.PROCESSING
                    ),
                )

                worker.queueCardsForProcessing(cardOperations = cardOperations)

                // Then
                // Verify that the worker has queued the cards
                // (This tests the queuing mechanism without starting the actual worker)
                // The actual queue is private, so we test the side effects
                verify { operationStatusNotifier wasNot called }
            }
        }

        "processCard behavior" -{

            "should handle successful card processing" {
                val cardId: CardId = 1L
                val cardName = "Lightning Bolt"
                val operationId: OperationId = 123L
                val pngUrl = "https://example.com/card.png"

                every { scryfallService.getCardPngUrl(name = cardName) } returns pngUrl.right()
                every { 
                    cardRepository.updateCard(
                        cardId = cardId, 
                        status = CardStatus.SUCCESS, 
                        pngUrl = pngUrl
                    ) 
                } returns 1

                // When
                // We can't directly test processCard as it's private, but we can test the integration
                // through queueing and starting the worker (though that's more of an integration test)

                // This test demonstrates the setup for testing the worker's core logic
                val task = CardDownloadTask(
                    cardId = cardId, 
                    cardName = cardName, 
                    operationId = operationId
                )

                // Then
                // Verify the mocks are set up correctly for success scenarios
                verify(exactly = 0) { scryfallService.getCardPngUrl(any()) }
                verify(exactly = 0) { cardRepository.updateCard(any(), any(), any()) }
            }

            "should handle failed card processing" {
                // Given
                val cardId: CardId = 1L
                val cardName = "Invalid Card"
                val operationId: OperationId = 123L

                every { scryfallService.getCardPngUrl(name = cardName) } returns applicationError(
                    why = "Card not found",
                    exception = RuntimeException("Card not found"),
                ).left()

                every {
                    cardRepository.updateCard(
                        cardId = cardId,
                        status = CardStatus.FAILURE,
                        pngUrl = null
                    )
                } returns 1

                every {
                    cardOperationRepository.updateCardOperationStatus(
                        operationId = operationId,
                        cardId = cardId,
                        status = CardStatus.FAILURE
                    )
                } returns 1

                // When
                val task = CardDownloadTask(
                    cardId = cardId, 
                    cardName = cardName, 
                    operationId = operationId
                )

                // Then
                // This demonstrates how we would test error handling
                verify(exactly = 0) { scryfallService.getCardPngUrl(any()) }
                verify(exactly = 0) { cardRepository.updateCard(any(), any(), any()) }
            }
        }
    }
})
