package com.motycka.shared

import io.github.oshai.kotlinlogging.KLogger
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.http.HttpStatus
import java.util.UUID

private val commonLogger = KotlinLogging.logger {}

data class ApplicationError(
    val traceId: UUID = UUID.randomUUID(),
    val message: String,
    val exception: Throwable?,
    val httpStatus: HttpStatus?
)

fun notFoundError(
    what: String,
    exception: Throwable? = null
) = ApplicationError(
    message = "Not Found: $what",
    exception = exception,
    httpStatus = HttpStatus.NOT_FOUND
)

fun badRequestError(
    why: String,
    exception: Throwable?
) = ApplicationError(
    message = "Bad Request: $why",
    exception = exception,
    httpStatus = HttpStatus.BAD_REQUEST
)

fun internalServerError(
    why: String,
    exception: Throwable?
) = ApplicationError(
    message = "Internal Server Error: $why",
    exception = exception,
    httpStatus = HttpStatus.INTERNAL_SERVER_ERROR
)

fun applicationError(
    why: String,
    exception: Throwable?,
    logger: KLogger = commonLogger
): ApplicationError {
    logger.error(exception) { why }
    return ApplicationError(
        message = why,
        exception = exception,
        httpStatus = HttpStatus.INTERNAL_SERVER_ERROR
    )
}
