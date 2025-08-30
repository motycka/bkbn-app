package com.motycka.operation.application

import arrow.core.Either
import com.motycka.card.application.OperationStatusNotifier
import com.motycka.card.domain.CardStatus
import com.motycka.operation.domain.OperationId
import com.motycka.operation.domain.OperationStatus
import com.motycka.operation.infrastructure.CardOperationRepository
import com.motycka.operation.infrastructure.OperationRepository
import com.motycka.shared.applicationError
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Component
import java.time.ZonedDateTime

@Component
internal class OperationStatusNotifierImpl(
    private val operationRepository: OperationRepository,
    private val cardOperationJoinRepository: CardOperationRepository,
) : OperationStatusNotifier {

    override fun notifyCardProcessingComplete(operationId: OperationId) {
        Either.catch {
            val operationStatus = cardOperationJoinRepository
                .findCardStatusesByOperationId(operationId = operationId)
                .evaluateStatus()

            operationRepository.updateOperationStatus(
                operationId = operationId,
                status = operationStatus,
                completedAt = ZonedDateTime.now()
            )
        }.mapLeft { e ->
            applicationError(
                why = "Failed to complete operation $operationId",
                exception = e,
                logger = logger
            )
        }
    }

    private fun List<CardStatus>.evaluateStatus(): OperationStatus {
        return when {
            isEmpty() -> OperationStatus.SUCCESS
            all { it == CardStatus.SUCCESS } -> OperationStatus.SUCCESS
            all { it == CardStatus.FAILURE } -> OperationStatus.FAILURE
            none { it == CardStatus.PROCESSING } -> OperationStatus.PARTIAL_SUCCESS
            else -> OperationStatus.PROCESSING
        }
    }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}
