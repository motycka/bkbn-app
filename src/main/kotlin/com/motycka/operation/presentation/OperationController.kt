package com.motycka.operation.presentation

import com.motycka.shared.toResponseEntity
import com.motycka.operation.domain.OperationId
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController


@RestController
@RequestMapping("/api/operations")
class OperationController(
    private val operationService: com.motycka.operation.application.OperationService,
) {

    @GetMapping
    fun getCardOperations(): ResponseEntity<List<OperationResponse>> {
        return operationService.getOperations().toResponseEntity()
    }

    @GetMapping("/{$OPERATION_ID}")
    fun getCardOperation(
        @PathVariable(OPERATION_ID) operationId: OperationId,
    ): ResponseEntity<OperationResponse> {
        return operationService.getOperation(operationId).toResponseEntity()
    }

    companion object {
        const val OPERATION_ID = "operationId"
    }

}
