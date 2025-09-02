package com.motycka.shared

import arrow.core.Either
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity

fun <T> Either<ApplicationError, T>.toResponseEntity(
    successStatus: HttpStatus = HttpStatus.OK
): ResponseEntity<Any> {
    return when (this) {
        is Either.Left -> {
            val httpStatus = value.httpStatus ?: HttpStatus.INTERNAL_SERVER_ERROR
            val errorResponse = value.toErrorResponse()
            ResponseEntity.status(httpStatus).body(errorResponse)
        }
        is Either.Right -> ResponseEntity.status(successStatus).body(value)
    }
}
