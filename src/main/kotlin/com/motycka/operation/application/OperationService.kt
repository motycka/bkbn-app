package com.motycka.operation.application

import arrow.core.Either
import arrow.core.flatMap
import arrow.core.left
import arrow.core.right
import com.motycka.card.presentation.CardDetailResponse
import com.motycka.operation.domain.CardOperation
import com.motycka.operation.domain.OperationId
import com.motycka.operation.domain.OperationStatus
import com.motycka.operation.infrastructure.CardOperationRepository
import com.motycka.operation.presentation.OperationResponse
import com.motycka.shared.ApplicationError
import com.motycka.shared.applicationError
import com.motycka.shared.notFoundError
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service

@Service
class OperationService(
    private val cardOperationJoinRepository: CardOperationRepository,
) {

    fun getOperations(): Either<ApplicationError, List<OperationResponse>> =
        Either.catch {
            cardOperationJoinRepository.findOperationsWithCards().toOperationResponse()
        }.mapLeft { e ->
            applicationError(
                why = "Error retrieving operations",
                exception = e,
                logger = logger
            )
        }

    fun getOperation(operationId: OperationId): Either<ApplicationError, OperationResponse> {
        return Either.catch {
            cardOperationJoinRepository.findOperationWithCards(operationId = operationId)
        }.mapLeft { e ->
            applicationError(
                why = "Error retrieving operations",
                exception = e,
                logger = logger
            )
        }.flatMap {
            it.toOperationResponse().firstOrNull()?.right()
                ?: notFoundError("Operation $operationId not found").left()
        }
    }

    private fun List<CardOperation>.toOperationResponse() = groupBy { it.operationId }
        .map { (operationId, cards) ->
            OperationResponse(
                id = operationId,
                status = evaluateStatus(),
                cards = cards.map {
                    CardDetailResponse(
                        id = it.cardId,
                        name = it.cardName,
                        pngUrl = it.cardPngUrl,
                        status = it.cardOperationStatus,
                    )
                }.toSet()
            )
        }

    private fun List<CardOperation>.evaluateStatus(): OperationStatus {
        val states = map { it.operationStatus }
        return when {
            states.isEmpty() -> OperationStatus.SUCCESS
            states.all { it == OperationStatus.SUCCESS } -> OperationStatus.SUCCESS
            states.all { it == OperationStatus.FAILURE } -> OperationStatus.FAILURE
            states.none { it == OperationStatus.PROCESSING } -> OperationStatus.PARTIAL_SUCCESS
            else -> OperationStatus.PROCESSING
        }
    }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}


