package com.motycka.operation.infrastructure

import com.motycka.card.domain.CardStatus
import com.motycka.operation.domain.CardOperation
import com.motycka.operation.domain.OperationId
import com.motycka.operation.domain.OperationStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Repository
interface CardOperationRepository : JpaRepository<CardOperationEntity, Long> {

    @Transactional
    fun createCardOperations(
        operationId: OperationId,
        cardIds: Set<Long>
    ): List<CardOperationEntity>{
        return cardIds.map { cardId ->
            save(CardOperationEntity(
                operationId = operationId,
                cardId = cardId,
                status = CardStatus.PROCESSING
            ))
        }
    }

    @Query(
        """
        SELECT new com.motycka.operation.domain.CardOperation(
            o.id,
            o.status,
            c.id,
            c.name,
            c.pngUrl,
            co.status,
            o.createdAt,
            o.completedAt
        )
        FROM com.motycka.operation.infrastructure.OperationEntity o
        JOIN com.motycka.operation.infrastructure.CardOperationEntity co ON o.id = co.id.operationId
        JOIN com.motycka.card.infrastructure.CardEntity c ON co.id.cardId = c.id
        ORDER BY c.name
    """
    )
    fun findOperationsWithCards(): List<CardOperation>

    @Query(
        """
        SELECT new com.motycka.operation.domain.CardOperation(
            o.id,
            o.status,
            c.id,
            c.name,
            c.pngUrl,
            co.status,
            o.createdAt,
            o.completedAt
        )
        FROM com.motycka.operation.infrastructure.OperationEntity o
        JOIN com.motycka.operation.infrastructure.CardOperationEntity co ON o.id = co.id.operationId
        JOIN com.motycka.card.infrastructure.CardEntity c ON co.id.cardId = c.id
        WHERE o.id = :operationId
        ORDER BY o.id
    """
    )
    fun findOperationWithCards(@Param("operationId") operationId: OperationId): List<CardOperation>

    @Query(
        """
        SELECT new com.motycka.operation.domain.CardOperation(
            o.id,
            o.status,
            c.id,
            c.name,
            c.pngUrl,
            co.status,
            o.createdAt,
            o.completedAt
        )
        FROM com.motycka.operation.infrastructure.OperationEntity o
        JOIN com.motycka.operation.infrastructure.CardOperationEntity co ON o.id = co.id.operationId
        JOIN com.motycka.card.infrastructure.CardEntity c ON co.id.cardId = c.id
        WHERE o.status = :operationStatus
        AND co.status = :cardStatus
        ORDER BY o.createdAt ASC, c.name
    """
    )
    fun findProcessingOperationsCardsSortedByAge(
        @Param("operationStatus") operationStatus: OperationStatus = OperationStatus.PROCESSING,
        @Param("cardStatus") cardStatus: CardStatus = CardStatus.PROCESSING
    ): List<CardOperation>

    @Query(
        """
        SELECT DISTINCT co.status
        FROM com.motycka.operation.infrastructure.CardOperationEntity co 
        WHERE co.id.operationId = :operationId
        """
    )
    fun findCardStatusesByOperationId(@Param("operationId") operationId: OperationId): List<CardStatus>

    @Modifying
    @Transactional
    @Query(
        """
        UPDATE CardOperationEntity co
        SET co.status = :status
        WHERE co.id.operationId = :operationId AND co.id.cardId = :cardId
        """
    )
    fun updateCardOperationStatus(
        @Param("operationId") operationId: OperationId,
        @Param("cardId") cardId: Long,
        @Param("status") status: CardStatus
    ): Int
}
