package com.motycka.operation.infrastructure

import com.motycka.card.domain.CardStatus
import com.motycka.card.infrastructure.CardEntity
import com.motycka.card.infrastructure.CardRepository
import com.motycka.operation.domain.OperationStatus
import com.motycka.shared.BaseRepositoryTest
import com.motycka.shared.mapToSet
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import org.springframework.beans.factory.annotation.Autowired
import java.time.ZonedDateTime

class CardOperationRepositoryTest : BaseRepositoryTest() {

    @Autowired
    private lateinit var cardOperationRepository: CardOperationRepository

    @Autowired
    private lateinit var operationRepository: OperationRepository

    @Autowired
    private lateinit var cardRepository: CardRepository

    init {
        "CardOperationRepository" - {
            "should create card operations for given operation and card IDs" {
                val operation = operationRepository.save(
                    OperationEntity(
                        id = 0L,
                        status = OperationStatus.PROCESSING,
                        createdAt = ZonedDateTime.now()
                    )
                )

                val card1 = cardRepository.save(CardEntity(name = "Lightning Bolt"))
                val card2 = cardRepository.save(CardEntity(name = "Counterspell"))

                val cardOperations = cardOperationRepository.createCardOperations(
                    operationId = operation.id,
                    cardIds = setOf(card1.id, card2.id)
                )

                cardOperations shouldHaveSize 2
                cardOperations.forEach {
                    it.operationId shouldBe operation.id
                    it.status shouldBe CardStatus.PROCESSING
                }
            }

            "should find card statuses by operation ID" {
                val operation = operationRepository.save(
                    OperationEntity(
                        id = 0L,
                        status = OperationStatus.PROCESSING,
                        createdAt = ZonedDateTime.now()
                    )
                )

                val cards = listOf(
                    CardEntity(id = 0L, name = "Spell 1", pngUrl = null, status = CardStatus.PROCESSING),
                    CardEntity(id = 0L, name = "Spell 2", pngUrl = null, status = CardStatus.PROCESSING),
                    CardEntity(id = 0L, name = "Spell 3", pngUrl = null, status = CardStatus.PROCESSING),
                    CardEntity(id = 0L, name = "Spell 4", pngUrl = "", status = CardStatus.SUCCESS),
                    CardEntity(id = 0L, name = "Spell 5", pngUrl = "", status = CardStatus.SUCCESS),
                    CardEntity(id = 0L, name = "Spell 6", pngUrl = null, status = CardStatus.FAILURE)
                )

                cardRepository.saveAll(cards)

                cardOperationRepository.createCardOperations(
                    operationId = operation.id,
                    cardIds = cards.mapToSet { it.id }
                )

                val statuses = cardOperationRepository.findCardStatusesByOperationId(operation.id)

                statuses shouldBe listOf(CardStatus.PROCESSING)
            }

            "should find operations with cards" {
                val operation = operationRepository.save(
                    OperationEntity(
                        id = 0L,
                        status = OperationStatus.PROCESSING,
                        createdAt = ZonedDateTime.now()
                    )
                )

                val card = cardRepository.save(CardEntity(name = "Lightning Bolt"))

                cardOperationRepository.createCardOperations(
                    operationId = operation.id,
                    cardIds = setOf(card.id)
                )

                val operations = cardOperationRepository.findOperationsWithCards()

                operations shouldHaveSize 1
                with(operations.first()) {
                    operationId shouldBe operation.id
                    operationStatus shouldBe OperationStatus.PROCESSING
                    cardOperationStatus shouldBe CardStatus.PROCESSING
                }
            }

            "should find processing operations cards sorted by age" {
                val olderOperation = operationRepository.save(
                    OperationEntity(
                        id = 0L,
                        status = OperationStatus.PROCESSING,
                        createdAt = ZonedDateTime.now().minusHours(1)
                    )
                )

                val newerOperation = operationRepository.save(
                    OperationEntity(
                        id = 0L,
                        status = OperationStatus.PROCESSING,
                        createdAt = ZonedDateTime.now()
                    )
                )

                val card1 = cardRepository.save(CardEntity(name = "Lightning Bolt"))
                val card2 = cardRepository.save(CardEntity(name = "Counterspell"))

                cardOperationRepository.createCardOperations(
                    operationId = olderOperation.id,
                    cardIds = setOf(card1.id)
                )

                cardOperationRepository.createCardOperations(
                    operationId = newerOperation.id,
                    cardIds = setOf(card2.id)
                )

                val operations = cardOperationRepository.findProcessingOperationsCardsSortedByAge()

                operations shouldHaveSize 2
                operations.first().operationId shouldBe olderOperation.id
                operations.last().operationId shouldBe newerOperation.id
            }
        }
    }
}
