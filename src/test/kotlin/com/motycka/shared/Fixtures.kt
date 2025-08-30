package com.motycka.shared

import com.motycka.card.domain.CardId
import com.motycka.card.domain.CardStatus
import com.motycka.card.infrastructure.CardEntity
import com.motycka.card.presentation.CardDetailResponse
import com.motycka.operation.domain.CardOperation
import com.motycka.operation.domain.OperationId
import com.motycka.operation.domain.OperationStatus
import com.motycka.operation.presentation.OperationResponse
import org.springframework.http.HttpStatus
import java.time.ZonedDateTime
import java.util.*

object Fixtures {

    const val OPERATION_ID = 1L

    fun cardEntity(
        id: CardId,
        name: String = "Test Card",
        pngUrl: String? = null,
        status: CardStatus = CardStatus.PROCESSING
    ) = CardEntity(
        id = id,
        name = name,
        pngUrl = pngUrl,
        status = status
    )

    fun cardDetailResponse(
        id: CardId,
        name: String = "Test Card",
        pngUrl: String? = null,
        status: CardStatus = CardStatus.PROCESSING
    ) = CardDetailResponse(
        id = id,
        name = name,
        pngUrl = pngUrl,
        status = status
    )

    fun cardDetailResponse(
        card: CardEntity
    ) = CardDetailResponse(
        id = card.id,
        name = card.name,
        pngUrl = card.pngUrl,
        status = card.status
    )

    fun cardOperation(
        id: OperationId,
        card: CardEntity,
        operationStatus: OperationStatus,
        createdAt: ZonedDateTime = ZonedDateTime.now(),
    ) = CardOperation(
        operationId = id,
        cardName = card.name,
        cardId = card.id,
        cardPngUrl = card.pngUrl,
        operationStatus = operationStatus,
        cardOperationStatus = card.status,
        createdAt = createdAt,
        completedAt = when (operationStatus) {
            OperationStatus.SUCCESS,
            OperationStatus.PARTIAL_SUCCESS,
            OperationStatus.FAILURE -> ZonedDateTime.now()
            OperationStatus.PROCESSING -> null
        }
    )

    fun operationResponse(
        id: OperationId,
        cards: Set<CardDetailResponse>,
        operationStatus: OperationStatus
    ) = OperationResponse(
        id = id,
        status = operationStatus,
        cards = cards
    )

    val applicationError = ApplicationError(
        traceId = UUID.randomUUID(),
        message = "Oh no! Something went wrong.",
        exception = null,
        httpStatus = HttpStatus.INTERNAL_SERVER_ERROR
    )

    // Specific test cards with realistic Magic: The Gathering names
    object CardEntities {
        val LIGHTNING_BOLT = cardEntity(
            id = 1L,
            name = "Lightning Bolt",
            pngUrl = "http://example.com/lightning_bolt.jpg",
            status = CardStatus.SUCCESS
        )

        val BLACK_LOTUS = cardEntity(
            id = 2L,
            name = "Black Lotus",
            pngUrl = null,
            status = CardStatus.PROCESSING
        )

        val COUNTERSPELL = cardEntity(
            id = 3L,
            name = "Counterspell",
            pngUrl = null,
            status = CardStatus.FAILURE
        )
    }

    object CardResponses {
        val LIGHTNING_BOLT = cardDetailResponse(
            id = 1L,
            name = "Lightning Bolt",
            pngUrl = "http://example.com/lightning_bolt.jpg",
            status = CardStatus.SUCCESS
        )

        val BLACK_LOTUS = cardDetailResponse(
            id = 2L,
            name = "Black Lotus",
            pngUrl = null,
            status = CardStatus.PROCESSING
        )

        val COUNTERSPELL = cardDetailResponse(
            id = 3L,
            name = "Counterspell",
            pngUrl = null,
            status = CardStatus.FAILURE
        )

        val TIME_WALK = cardDetailResponse(
            id = 4L,
            name = "Time Walk",
            pngUrl = null,
            status = CardStatus.FAILURE
        )
    }
}
