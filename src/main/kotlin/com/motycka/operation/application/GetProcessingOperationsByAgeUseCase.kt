package com.motycka.operation.application

import arrow.core.Either
import com.motycka.shared.ApplicationError
import com.motycka.shared.applicationError
import com.motycka.operation.domain.CardOperation
import com.motycka.operation.infrastructure.CardOperationRepository
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service

@Service
internal class GetProcessingOperationsByAgeUseCase(
    private val cardOperationJoinRepository: CardOperationRepository,
) {

    operator fun invoke(): Either<ApplicationError, List<CardOperation>> =
        Either.catch {
            cardOperationJoinRepository.findProcessingOperationsCardsSortedByAge()
        }.mapLeft { e ->
            applicationError("Error retrieving PROCESSING operations", e, logger)
        }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}


