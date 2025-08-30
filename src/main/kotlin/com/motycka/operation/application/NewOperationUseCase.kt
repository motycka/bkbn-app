package com.motycka.operation.application

import arrow.core.Either
import com.motycka.card.domain.CardId
import com.motycka.shared.ApplicationError
import com.motycka.shared.applicationError
import com.motycka.operation.domain.OperationId
import com.motycka.operation.infrastructure.CardOperationRepository
import com.motycka.operation.infrastructure.OperationEntity
import com.motycka.operation.infrastructure.OperationRepository
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service

@Service
internal class NewOperationUseCase(
    private val operationRepository: OperationRepository,
    private val cardOperationJoinRepository: CardOperationRepository,
) {

    operator fun invoke(cardIds: Set<CardId>): Either<ApplicationError, OperationId> =
        Either.catch {
            val operationId = operationRepository.save(OperationEntity()).id
            cardOperationJoinRepository.createCardOperations(operationId, cardIds)
            operationId
        }.mapLeft { e ->
            applicationError(
                why = "Error creating operation for cards $cardIds",
                exception = e,
                logger = logger
            )
        }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}


