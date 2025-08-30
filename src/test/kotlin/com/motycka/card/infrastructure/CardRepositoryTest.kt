package com.motycka.card.infrastructure

import com.motycka.card.domain.CardStatus
import com.motycka.shared.BaseRepositoryTest
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.annotation.Rollback
import org.springframework.transaction.annotation.Transactional
import jakarta.persistence.EntityManager

@Transactional
@Rollback
class CardRepositoryTest : BaseRepositoryTest() {

    @Autowired
    private lateinit var cardRepository: CardRepository

    @Autowired
    private lateinit var entityManager: EntityManager

    init {
        "CardRepository" - {
            "should save and find card by id" {
                val card = CardEntity(
                    id = 0L,
                    name = "Lightning Bolt",
                    pngUrl = "http://example.com/lightning_bolt.jpg",
                    status = CardStatus.SUCCESS
                )
                val savedCard = cardRepository.save(card)

                val foundCard = cardRepository.findById(savedCard.id)

                foundCard.isPresent shouldBe true
                foundCard.get().name shouldBe card.name
                foundCard.get().status shouldBe card.status
            }

            "should find cards by name" {
                val lightningBolt = CardEntity(
                    id = 0L,
                    name = "Lightning Bolt",
                    pngUrl = null,
                    status = CardStatus.SUCCESS
                )
                val blackLotus = CardEntity(
                    id = 0L,
                    name = "Black Lotus",
                    pngUrl = null,
                    status = CardStatus.PROCESSING
                )
                val counterspell = CardEntity(
                    id = 0L,
                    name = "Counterspell",
                    pngUrl = null,
                    status = CardStatus.FAILURE
                )

                cardRepository.save(lightningBolt)
                cardRepository.save(blackLotus)
                cardRepository.save(counterspell)

                val foundCards = cardRepository.findByNameIn(
                    names = setOf("Lightning Bolt", "Counterspell")
                )

                foundCards shouldHaveSize 2
                val foundCardNames = foundCards.map { it.name }.toSet()
                foundCardNames shouldBe setOf("Lightning Bolt", "Counterspell")
            }

            "should update card status and pngUrl" {
                val card = cardRepository.save(
                    CardEntity(
                        id = 0L,
                        name = "Lightning Bolt",
                        pngUrl = null,
                        status = CardStatus.PROCESSING
                    )
                )

                cardRepository.flush()

                val updatedRows = cardRepository.updateCard(
                    cardId = card.id,
                    status = CardStatus.SUCCESS,
                    pngUrl = "https://example.com/lightning-bolt.png"
                )

                cardRepository.flush()
                entityManager.clear()

                updatedRows shouldBe 1

                val updatedCard = cardRepository.findById(card.id).get()
                updatedCard.status shouldBe CardStatus.SUCCESS
                updatedCard.pngUrl shouldBe "https://example.com/lightning-bolt.png"
            }

            "getOrCreateCardsByName should return existing cards and create new ones" {
                val existingCard = cardRepository.save(
                    CardEntity(
                        id = 0L,
                        name = "Lightning Bolt",
                        pngUrl = null,
                        status = CardStatus.PROCESSING
                    )
                )

                val cardIds = cardRepository.getOrCreateCardsByName(
                    names = setOf("Lightning Bolt", "Black Lotus", "Counterspell")
                )

                cardIds shouldHaveSize 3
                cardIds shouldContain existingCard.id

                val allCards = cardRepository.findAll()
                allCards shouldHaveSize 3
                val allCardNames = allCards.map { it.name }.toSet()
                allCardNames shouldBe setOf("Lightning Bolt", "Black Lotus", "Counterspell")
            }
        }
    }
}
