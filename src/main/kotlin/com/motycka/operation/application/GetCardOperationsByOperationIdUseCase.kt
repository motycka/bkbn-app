package com.motycka.operation.application

import arrow.core.Either
import com.motycka.shared.ApplicationError
import com.motycka.shared.applicationError
import com.motycka.operation.domain.CardOperation
import com.motycka.operation.domain.OperationId
import com.motycka.operation.infrastructure.CardOperationRepository
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service

@Service
internal class GetCardOperationsByOperationIdUseCase(
    private val cardOperationRepository: CardOperationRepository,
) {

    operator fun invoke(operationId: OperationId): Either<ApplicationError, List<CardOperation>> =
        Either.catch {
            cardOperationRepository.findOperationWithCards(operationId = operationId)
        }.mapLeft { e ->
            applicationError("Error retrieving operation $operationId", e, logger)
        }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}


