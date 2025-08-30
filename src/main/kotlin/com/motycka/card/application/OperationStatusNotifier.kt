package com.motycka.card.application

import com.motycka.operation.domain.OperationId

interface OperationStatusNotifier {
    fun notifyCardProcessingComplete(operationId: OperationId)
}
