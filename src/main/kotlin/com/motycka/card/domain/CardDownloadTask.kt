package com.motycka.card.domain

import com.motycka.operation.domain.OperationId

data class CardDownloadTask(
    val cardId: CardId,
    val cardName: String,
    val operationId: OperationId
)
