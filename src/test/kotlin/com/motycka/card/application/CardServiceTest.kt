package com.motycka.card.application

import com.motycka.card.domain.CardStatus
import com.motycka.card.infrastructure.CardRepository
import com.motycka.shared.Fixtures
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk

class CardServiceTest : FreeSpec({

    val cardRepository: CardRepository = mockk()

    val cardService = CardService(
        cardRepository = cardRepository
    )

    beforeTest {
        clearAllMocks()
    }

    "should return all cards" {
        val entities = listOf(
            Fixtures.CardEntities.LIGHTNING_BOLT.copy(status = CardStatus.SUCCESS),
            Fixtures.CardEntities.BLACK_LOTUS.copy(status = CardStatus.PROCESSING),
            Fixtures.CardEntities.COUNTERSPELL.copy(status = CardStatus.FAILURE),
        )

        val expected = listOf(
            Fixtures.CardResponses.LIGHTNING_BOLT.copy(status = CardStatus.SUCCESS),
            Fixtures.CardResponses.BLACK_LOTUS.copy(status = CardStatus.PROCESSING),
            Fixtures.CardResponses.COUNTERSPELL.copy(status = CardStatus.FAILURE),
        )

        every { cardRepository.findAll() } returns entities

        cardService.getAllCards()
            .shouldBeRight()
            .shouldBe(expected)
    }

})

