package com.motycka.operation.application

import com.motycka.card.domain.CardStatus
import com.motycka.operation.domain.OperationStatus
import com.motycka.operation.infrastructure.CardOperationRepository
import com.motycka.shared.Fixtures
import com.motycka.shared.Fixtures.cardDetailResponse
import com.motycka.shared.Fixtures.cardOperation
import com.motycka.shared.Fixtures.operationResponse
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify

class OperationServiceTest : FreeSpec({

    val cardOperationRepository = mockk<CardOperationRepository>()
    val service = OperationService(cardOperationRepository)

    beforeEach {
        clearAllMocks()
    }

    "OperationService" - {

        "getOperations should return list of operations" - {

            "should return list of operations" - {

                "SUCCESS" {
                    val cardOperations = listOf(
                        cardOperation(
                            id = 1,
                            card = Fixtures.CardEntities.LIGHTNING_BOLT,
                            operationStatus = OperationStatus.SUCCESS
                        ),
                        cardOperation(
                            id = 2,
                            card = Fixtures.CardEntities.BLACK_LOTUS,
                            operationStatus = OperationStatus.SUCCESS
                        ),
                        cardOperation(
                            id = 3,
                            card = Fixtures.CardEntities.COUNTERSPELL,
                            operationStatus = OperationStatus.SUCCESS
                        )
                    )

                    val expected = listOf(
                        operationResponse(
                            id = 1,
                            cards = setOf(Fixtures.CardResponses.LIGHTNING_BOLT),
                            operationStatus = OperationStatus.SUCCESS
                        ),
                        operationResponse(
                            id = 2,
                            cards = setOf(Fixtures.CardResponses.BLACK_LOTUS),
                            operationStatus = OperationStatus.SUCCESS
                        ),
                        operationResponse(
                            id = 3,
                            cards = setOf(Fixtures.CardResponses.COUNTERSPELL),
                            operationStatus = OperationStatus.SUCCESS
                        ),
                    )

                    every { cardOperationRepository.findOperationsWithCards() } returns cardOperations

                    service.getOperations().shouldBeRight(expected)

                    verify(exactly = 1) {
                        cardOperationRepository.findOperationsWithCards()
                    }
                }

                "PROCESSING" {
                    val cardOperations = listOf(
                        cardOperation(
                            id = 1,
                            card = Fixtures.CardEntities.LIGHTNING_BOLT.copy(status = CardStatus.SUCCESS),
                            operationStatus = OperationStatus.PROCESSING
                        ),
                        cardOperation(
                            id = 1,
                            card = Fixtures.CardEntities.BLACK_LOTUS.copy(status = CardStatus.SUCCESS),
                            operationStatus = OperationStatus.PROCESSING
                        ),
                        cardOperation(
                            id = 1,
                            card = Fixtures.CardEntities.COUNTERSPELL.copy(status = CardStatus.PROCESSING),
                            operationStatus = OperationStatus.PROCESSING
                        ),
                    )

                    val expected = listOf(
                        operationResponse(
                            id = 1,
                            cards = setOf(
                                Fixtures.CardResponses.LIGHTNING_BOLT.copy(status = CardStatus.SUCCESS),
                                Fixtures.CardResponses.BLACK_LOTUS.copy(status = CardStatus.SUCCESS),
                                Fixtures.CardResponses.COUNTERSPELL.copy(status = CardStatus.PROCESSING),
                            ),
                            operationStatus = OperationStatus.PROCESSING
                        )
                    )

                    every { cardOperationRepository.findOperationsWithCards() } returns cardOperations

                    service.getOperations().shouldBeRight(expected)

                    verify(exactly = 1) {
                        cardOperationRepository.findOperationsWithCards()
                    }
                }

                "PARTIAL_SUCCESS" {
                    val cardOperations = listOf(
                        cardOperation(
                            id = 1,
                            card = Fixtures.CardEntities.LIGHTNING_BOLT.copy(status = CardStatus.SUCCESS),
                            operationStatus = OperationStatus.PARTIAL_SUCCESS
                        ),
                        cardOperation(
                            id = 1,
                            card = Fixtures.CardEntities.BLACK_LOTUS.copy(status = CardStatus.SUCCESS),
                            operationStatus = OperationStatus.PARTIAL_SUCCESS
                        ),
                        cardOperation(
                            id = 1,
                            card = Fixtures.CardEntities.COUNTERSPELL.copy(status = CardStatus.FAILURE),
                            operationStatus = OperationStatus.PARTIAL_SUCCESS
                        ),
                    )

                    val expected = listOf(
                        operationResponse(
                            id = 1,
                            cards = setOf(
                                Fixtures.CardResponses.LIGHTNING_BOLT.copy(status = CardStatus.SUCCESS),
                                Fixtures.CardResponses.BLACK_LOTUS.copy(status = CardStatus.SUCCESS),
                                Fixtures.CardResponses.COUNTERSPELL.copy(status = CardStatus.FAILURE),
                            ),
                            operationStatus = OperationStatus.PARTIAL_SUCCESS
                        )
                    )

                    every { cardOperationRepository.findOperationsWithCards() } returns cardOperations

                    service.getOperations().shouldBeRight(expected)

                    verify(exactly = 1) {
                        cardOperationRepository.findOperationsWithCards()
                    }
                }

                "FAILURE" {
                    val cardOperations = listOf(
                        cardOperation(
                            id = 1,
                            card = Fixtures.CardEntities.LIGHTNING_BOLT.copy(status = CardStatus.FAILURE),
                            operationStatus = OperationStatus.FAILURE
                        ),
                        cardOperation(
                            id = 1,
                            card = Fixtures.CardEntities.BLACK_LOTUS.copy(status = CardStatus.FAILURE),
                            operationStatus = OperationStatus.FAILURE
                        ),
                        cardOperation(
                            id = 1,
                            card = Fixtures.CardEntities.COUNTERSPELL.copy(status = CardStatus.FAILURE),
                            operationStatus = OperationStatus.FAILURE
                        ),
                    )

                    val expected = listOf(
                        operationResponse(
                            id = 1,
                            cards = setOf(
                                Fixtures.CardResponses.LIGHTNING_BOLT.copy(status = CardStatus.FAILURE),
                                Fixtures.CardResponses.BLACK_LOTUS.copy(status = CardStatus.FAILURE),
                                Fixtures.CardResponses.COUNTERSPELL.copy(status = CardStatus.FAILURE),
                            ),
                            operationStatus = OperationStatus.FAILURE
                        )
                    )

                    every { cardOperationRepository.findOperationsWithCards() } returns cardOperations

                    service.getOperations().shouldBeRight(expected)

                    verify(exactly = 1) {
                        cardOperationRepository.findOperationsWithCards()
                    }
                }
            }

            "should return empty list when no operations exist" {
                every { cardOperationRepository.findOperationsWithCards() } returns emptyList()

                service.getOperations()
                    .shouldBeRight(emptyList())

                verify(exactly = 1) {
                    cardOperationRepository.findOperationsWithCards()
                }
            }

            "should return error when repository throws exception" {
                val exception = RuntimeException("Database connection failed")

                every { cardOperationRepository.findOperationsWithCards() } throws exception

                service.getOperations().shouldBeLeft().also { error ->
                    error.message shouldBe "Error retrieving operations"
                    error.exception shouldBe exception
                }

                verify(exactly = 1) {
                    cardOperationRepository.findOperationsWithCards()
                }
            }

//            "should group multiple operations correctly" {
//                val cardOperations = listOf(
//                    Fixtures.CardOperations.LIGHTNING_BOLT_OPERATION,
//                    Fixtures.CardOperations.BLACK_LOTUS_OPERATION.copy(operationId = operation456),
//                    Fixtures.CardOperations.COUNTERSPELL_OPERATION.copy(operationId = operation456)
//                )
//
//                val expected = listOf(
//                    Fixtures.OperationResponses.PROCESSING_OPERATION,
//                    Fixtures.OperationResponses.SUCCESSFUL_OPERATION.copy(id = operation456),
//                    Fixtures.OperationResponses.FAILED_OPERATION.copy(id = operation456)
//                )
//
//                every { cardOperationRepository.findOperationsWithCards() } returns cardOperations
//
//                service.getOperations().shouldBeRight(expected)
//
////                result
////                result.fold(
////                    ifLeft = { error ->
////                        throw AssertionError("Expected success but got error: ${error.message}")
////                    },
////                    ifRight = { operations ->
////                        operations shouldHaveSize 2 // Two different operation IDs
////
////                        val op123 = operations.find { it.id == Fixtures.OPERATION_ID_123 }
////                        val op456 = operations.find { it.id == operation456 }
////
////                        op123?.cards shouldHaveSize 1
////                        op456?.cards shouldHaveSize 2
////                    }
////                )
//
//                verify(exactly = 1) {
//                    cardOperationRepository.findOperationsWithCards()
//                }
//            }
//        }

            "getOperation" - {

                "should return operation when it exists" {
                    val operationId = 1L
                    val cardOperations = listOf(
                        cardOperation(
                            id = 1,
                            card = Fixtures.CardEntities.LIGHTNING_BOLT,
                            operationStatus = OperationStatus.SUCCESS
                        ),
                        cardOperation(
                            id = 2,
                            card = Fixtures.CardEntities.BLACK_LOTUS,
                            operationStatus = OperationStatus.SUCCESS
                        ),
                        cardOperation(
                            id = 3,
                            card = Fixtures.CardEntities.COUNTERSPELL,
                            operationStatus = OperationStatus.SUCCESS
                        ),
                    )

                    val expected = operationResponse(
                        id = 1,
                        cards = setOf(
                            cardDetailResponse(card = Fixtures.CardEntities.LIGHTNING_BOLT),
                        ),
                        operationStatus = OperationStatus.SUCCESS
                    )

                    every { cardOperationRepository.findOperationWithCards(operationId = operationId) } returns cardOperations

                    service.getOperation(operationId = operationId).shouldBeRight(expected)

                    verify(exactly = 1) {
                        cardOperationRepository.findOperationWithCards(operationId = operationId)
                    }
                }

                "should return not found error when operation does not exist" {
                    val operationId = 999L

                    every { cardOperationRepository.findOperationWithCards(operationId = operationId) } returns emptyList()

                    val result = service.getOperation(operationId = operationId)

                    result.shouldBeLeft(
//                    applicationError("Operation not found")
                    )
//                result.fold(
//                    ifLeft = { error ->
//                        error.message shouldBe "Operation $operationId not found"
//                    },
//                    ifRight = { operation ->
//                        throw AssertionError("Expected error but got operation: $operation")
//                    }
//                )

                    verify(exactly = 1) {
                        cardOperationRepository.findOperationWithCards(operationId = operationId)
                    }
                }

                "should return error when repository throws exception" {
                    val operationId = Fixtures.OPERATION_ID
                    val exception = RuntimeException("Database timeout")

                    every { cardOperationRepository.findOperationWithCards(operationId) } throws exception

                    val result = service.getOperation(operationId = operationId)

                    with(result.shouldBeLeft()) {
                        message shouldBe "Error retrieving operations"
                        this.exception shouldBe exception
                    }

                    verify(exactly = 1) {
                        cardOperationRepository.findOperationWithCards(operationId = operationId)
                    }
                }
            }
        }
    }
})
