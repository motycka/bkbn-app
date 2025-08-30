package com.motycka.operation.domain

import com.motycka.card.domain.CardId
import com.motycka.card.domain.CardStatus
import java.time.ZonedDateTime

data class CardOperation(
    val operationId: OperationId,
    val operationStatus: OperationStatus,
    val cardId: CardId,
    val cardName: String,
    val cardPngUrl: String?,
    val cardOperationStatus: CardStatus,
    val createdAt: ZonedDateTime,
    val completedAt: ZonedDateTime?
)
