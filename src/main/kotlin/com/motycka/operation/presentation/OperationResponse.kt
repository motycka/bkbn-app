package com.motycka.operation.presentation

import com.motycka.card.presentation.CardDetailResponse
import com.motycka.operation.domain.OperationId
import com.motycka.operation.domain.OperationStatus

data class OperationResponse(
    val id: OperationId,
    val status: OperationStatus,
    val cards: Set<CardDetailResponse>
)

