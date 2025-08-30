package com.motycka.scryfall

import arrow.core.Either
import arrow.core.left
import arrow.core.right
import com.motycka.shared.ApplicationError
import com.motycka.shared.internalServerError
import com.motycka.shared.notFoundError
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.util.UriComponentsBuilder

@Service
class ScryfallRestClient(
    config: ScryfallConfigurationProperties
) {

    private val restClient = RestClient.builder()
            .baseUrl(config.api.url)
            .defaultHeader("User-Agent", config.api.userAgent)
            .defaultHeader("Accept", "application/json;q=0.9,*/*;q=0.8")
            .build()

    fun getCardByName(name: String): Either<ApplicationError, ScryfallCardResponse> {
        return try {
            val uri = UriComponentsBuilder.fromPath("/cards/named")
                .queryParam("exact", name)
                .build()
                .toString()

            val card = restClient
                .get()
                .uri(uri)
                .retrieve()
                .body(ScryfallCardResponse::class.java)
            card?.right() ?: notFoundError("card '$name'").left()

        } catch (e: Exception) {
            internalServerError("error getting card '$name'", e).left()
        }
    }
}
