package com.motycka.shared

import org.springframework.http.HttpStatus
import java.util.UUID

data class ApplicationErrorResponse(
    val traceId: UUID,
    val message: String,
    val httpStatus: Int
)

fun ApplicationError.toErrorResponse() = ApplicationErrorResponse(
    traceId = this.traceId,
    message = this.message,
    httpStatus = this.httpStatus?.value() ?: HttpStatus.INTERNAL_SERVER_ERROR.value()
)
