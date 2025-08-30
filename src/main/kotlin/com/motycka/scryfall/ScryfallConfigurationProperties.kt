package com.motycka.scryfall

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "scryfall")
data class ScryfallConfigurationProperties(
    val api: ScryfallApiProperties
)

data class ScryfallApiProperties(
    val url: String,
    val userAgent: String
)
