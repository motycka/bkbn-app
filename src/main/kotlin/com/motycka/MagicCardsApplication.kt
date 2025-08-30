package com.motycka

import com.motycka.config.ApplicationConfigurationProperties
import com.motycka.scryfall.ScryfallConfigurationProperties
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableAsync

@SpringBootApplication
@EnableAsync
@EnableConfigurationProperties(
    ApplicationConfigurationProperties::class,
    ScryfallConfigurationProperties::class
)
class MagicCardsApplication

fun main(args: Array<String>) {
    runApplication<MagicCardsApplication>(*args)
}
