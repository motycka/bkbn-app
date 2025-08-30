package com.motycka.card.infrastructure

import com.motycka.card.domain.CardId
import com.motycka.card.domain.CardStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Repository
interface CardRepository : JpaRepository<CardEntity, CardId> {
    fun findByNameIn(names: Set<String>): Set<CardEntity>

    fun findByName(name: String): CardEntity?

    @Transactional
    fun getOrCreateCardsByName(names: Set<String>): Set<CardId> {
        // Get existing cards
        val existing = findByNameIn(names = names)
        val existingNames = existing.map { it.name }.toSet()

        // Create new cards for names that don't exist
        val newNames = names - existingNames
        val newCards = newNames.map { name ->
            saveAndFlush(CardEntity(name = name))
        }

        // Return all IDs
        return (existing + newCards).map { it.id }.toSet()
    }

    @Modifying
    @Transactional
    @Query("""
        UPDATE CardEntity c 
        SET c.status = :status, 
            c.pngUrl = :pngUrl
        WHERE c.id = :cardId
    """)
    fun updateCard(
        @Param("cardId") cardId: CardId,
        @Param("status") status: CardStatus,
        @Param("pngUrl") pngUrl: String?,
    ): Int
}

