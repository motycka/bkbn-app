package com.motycka.operation.application

import com.motycka.card.domain.CardStatus
import com.motycka.operation.domain.OperationStatus
import com.motycka.operation.infrastructure.CardOperationEntity
import com.motycka.operation.infrastructure.CardOperationRepository
import com.motycka.operation.infrastructure.OperationEntity
import com.motycka.operation.infrastructure.OperationRepository
import java.time.ZonedDateTime
import com.motycka.shared.Fixtures
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import io.mockk.*

class NewOperationUseCaseTest : FreeSpec({

    val operationRepository: OperationRepository = mockk()
    val cardOperationRepository: CardOperationRepository = mockk()
    val useCase = NewOperationUseCase(
        operationRepository = operationRepository,
        cardOperationJoinRepository = cardOperationRepository
    )

    beforeEach {
        clearAllMocks()
    }

    "NewOperationUseCase" - {

        "should create new operation and card operations successfully" {
            val cardIds = setOf(1L, 2L, 3L)
            val expectedOperationId = Fixtures.OPERATION_ID

            every {
                operationRepository.save(any())
            } returns OperationEntity(
                id = expectedOperationId,
                status = OperationStatus.PROCESSING,
                createdAt = ZonedDateTime.now()
            )
            every {
                cardOperationRepository.createCardOperations(
                    operationId = any(),
                    cardIds = any()
                )
            } returns listOf(
                CardOperationEntity(
                    operationId = expectedOperationId,
                    cardId = 1L,
                    status = CardStatus.PROCESSING
                )
            )

            useCase(cardIds).shouldBeRight(expectedOperationId)

            verify(exactly = 1) {
                operationRepository.save(any())
                cardOperationRepository.createCardOperations(
                    operationId = expectedOperationId,
                    cardIds = cardIds
                )
            }
        }

        "should return error when operation repository fails" {
            val cardIds = setOf(1L, 2L)
            val exception = RuntimeException("Database connection failed")

            every { operationRepository.save(any()) } throws exception

            useCase(cardIds).shouldBeLeft().also { error ->
                error.message shouldBe "Error creating operation for cards [1, 2]"
                error.exception shouldBe exception
            }

            verify(exactly = 1) {
                operationRepository.save(any())
            }

            verify(exactly = 0) {
                cardOperationRepository.createCardOperations(
                    operationId = any(),
                    cardIds = any()
                )
            }
        }

        "should return error when card operation creation fails" {
            val exception = RuntimeException("Failed to create card operations")

            every { operationRepository.save(any()) } returns OperationEntity(
                id = 1L,
                status = OperationStatus.PROCESSING,
                createdAt = ZonedDateTime.now()
            )
            every {
                cardOperationRepository.createCardOperations(
                    operationId = any(),
                    cardIds = any()
                )
            } throws exception

            useCase(setOf(4L, 5L)).shouldBeLeft().also { error ->
                error.message shouldBe "Error creating operation for cards [4, 5]"
                error.exception shouldBe exception

            }

            verify(exactly = 1) {
                operationRepository.save(any())
                cardOperationRepository.createCardOperations(
                    operationId = any(),
                    cardIds = any()
                )
            }
        }

        "should handle empty card IDs set" {
            val cardIds = emptySet<Long>()
            val expectedOperationId = 5L
            val operationEntity = OperationEntity(
                id = expectedOperationId,
                status = OperationStatus.PROCESSING,
                createdAt = ZonedDateTime.now()
            )

            every { operationRepository.save(any()) } returns operationEntity
            every {
                cardOperationRepository.createCardOperations(
                    operationId = any(),
                    cardIds = any()
                )
            } returns emptyList()

            useCase(cardIds).shouldBeRight(expectedOperationId)

            verify(exactly = 1) {
                operationRepository.save(any())
                cardOperationRepository.createCardOperations(
                    operationId = expectedOperationId,
                    cardIds = cardIds
                )
            }
        }

        "should handle single card ID" {
            val cardIds = setOf(42L)
            val expectedOperationId = 6L
            val operationEntity = OperationEntity(
                id = expectedOperationId,
                status = OperationStatus.SUCCESS,
                createdAt = ZonedDateTime.now()
            )

            every { operationRepository.save(any()) } returns operationEntity
            every {
                cardOperationRepository.createCardOperations(
                    operationId = any(),
                    cardIds = any()
                )
            } returns listOf(
                CardOperationEntity(
                    operationId = expectedOperationId,
                    cardId = 42L,
                    status = CardStatus.PROCESSING
                )
            )

            useCase(cardIds).shouldBeRight(expectedOperationId)

            verify(exactly = 1) {
                operationRepository.save(any())
                cardOperationRepository.createCardOperations(expectedOperationId, cardIds)
            }
        }
    }
})
