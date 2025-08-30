package com.motycka.operation.application

import com.motycka.operation.domain.OperationStatus
import com.motycka.operation.infrastructure.CardOperationRepository
import com.motycka.shared.Fixtures
import com.motycka.shared.Fixtures.cardOperation
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk

class GetCardOperationsByOperationIdUseCaseTest : FreeSpec({

    val cardOperationRepository: CardOperationRepository = mockk()

    val getCardOperationsByOperationIdUseCase = GetCardOperationsByOperationIdUseCase(
        cardOperationRepository = cardOperationRepository
    )

    val operationId = Fixtures.OPERATION_ID
    val cardOperations = listOf(
        cardOperation(
            id = operationId,
            card = Fixtures.CardEntities.LIGHTNING_BOLT,
            operationStatus = OperationStatus.SUCCESS
        ),
        cardOperation(
            id = operationId,
            card = Fixtures.CardEntities.BLACK_LOTUS,
            operationStatus = OperationStatus.SUCCESS
        ),
        cardOperation(
            id = operationId,
            card = Fixtures.CardEntities.COUNTERSPELL,
            operationStatus = OperationStatus.PROCESSING
        ),
    )

    "GetCardOperationsByOperationIdUseCase" - {

        "should retrieve card operations by operation ID" {
            every { cardOperationRepository.findOperationWithCards(any()) } returns cardOperations

            getCardOperationsByOperationIdUseCase(operationId = operationId)
                .shouldBeRight()
                .shouldBe(cardOperations)
        }

        "should return empty list if no operations found" {
            every { cardOperationRepository.findOperationWithCards(any()) } returns emptyList()

            getCardOperationsByOperationIdUseCase(operationId = operationId)
                .shouldBeRight()
                .shouldBe(emptyList())
        }

        "should handle repository exceptions gracefully" {
            val runtimeException = RuntimeException("Database error")

            every {
                cardOperationRepository.findOperationWithCards(operationId = any())
            } throws runtimeException

            val result = getCardOperationsByOperationIdUseCase(operationId = operationId)

            with(result.shouldBeLeft()) {
                message shouldBe "Error retrieving operation $operationId"
                exception shouldBe runtimeException
            }
        }
    }
})
