package com.motycka.shared

import arrow.core.Either
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity

fun <T> Either<ApplicationError, T>.toResponseEntity(
    successStatus: HttpStatus = HttpStatus.OK
): ResponseEntity<T> {
    return when (this) {
        is Either.Left -> {
            val httpStatus = value.httpStatus ?: HttpStatus.INTERNAL_SERVER_ERROR
            ResponseEntity.status(httpStatus).build()
        }
        is Either.Right -> ResponseEntity.status(successStatus).body(value)
    }
}
