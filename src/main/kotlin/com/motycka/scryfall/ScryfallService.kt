package com.motycka.scryfall

import arrow.core.Either
import arrow.core.flatMap
import arrow.core.left
import arrow.core.right
import com.motycka.shared.ApplicationError
import com.motycka.shared.notFoundError
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service

@Service
class ScryfallService(
    private val scryfallClient: ScryfallRestClient
) {

    fun getCardPngUrl(name: String): Either<ApplicationError, String> {
        return scryfallClient.getCardByName(name).flatMap { response ->
            logger.info { "Get card png url: $response" }
            response.imageUris?.normal?.right() ?: notFoundError("url for '$name' card is empty").left()
        }
    }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}
