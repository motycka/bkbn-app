package com.motycka.operation.application

import com.motycka.operation.domain.OperationStatus
import com.motycka.operation.infrastructure.CardOperationRepository
import com.motycka.shared.Fixtures
import com.motycka.shared.Fixtures.cardOperation
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify

class GetProcessingOperationsByAgeUseCaseTest : FreeSpec({

    val cardOperationRepository: CardOperationRepository = mockk()
    val useCase = GetProcessingOperationsByAgeUseCase(
        cardOperationJoinRepository = cardOperationRepository
    )

    beforeEach {
        clearAllMocks()
    }

    "GetProcessingOperationsByAgeUseCase" - {

        "should call findProcessingOperationsCardsSortedByAge" {
            val operations = listOf(
                cardOperation(
                    id = 1,
                    card = Fixtures.CardEntities.LIGHTNING_BOLT,
                    operationStatus = OperationStatus.PROCESSING,
                ),
                cardOperation(
                    id = 2,
                    card = Fixtures.CardEntities.BLACK_LOTUS,
                    operationStatus = OperationStatus.PROCESSING,
                )
            )

            every {
                cardOperationRepository.findProcessingOperationsCardsSortedByAge()
            } returns operations

            useCase().shouldBeRight(operations)

            verify(exactly = 1) {
                cardOperationRepository.findProcessingOperationsCardsSortedByAge()
            }
        }

        "should return empty list when no processing operations exist" {
            every {
                cardOperationRepository.findProcessingOperationsCardsSortedByAge()
            } returns emptyList()

            useCase().shouldBeRight(emptyList())

            verify(exactly = 1) {
                cardOperationRepository.findProcessingOperationsCardsSortedByAge()
            }
        }

        "should return error when repository throws exception" {
            val exception = RuntimeException("Database connection timeout")

            every { cardOperationRepository.findProcessingOperationsCardsSortedByAge() } throws exception

            useCase().shouldBeLeft().also { error ->
                error.message shouldBe "Error retrieving PROCESSING operations"
                error.exception shouldBe exception
            }

            verify(exactly = 1) {
                cardOperationRepository.findProcessingOperationsCardsSortedByAge()
            }
        }
    }
})
