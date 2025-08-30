package com.motycka.operation.infrastructure

import com.motycka.operation.domain.OperationId
import com.motycka.operation.domain.OperationStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.time.ZonedDateTime

@Repository
interface OperationRepository : JpaRepository<OperationEntity, OperationId> {

    @Modifying
    @Transactional
    @Query(
        """
        UPDATE OperationEntity o 
        SET o.status = :status, 
            o.completedAt = :completedAt
        WHERE o.id = :operationId
        """
    )
    fun updateOperationStatus(
        @Param("operationId") operationId: OperationId,
        @Param("status") status: OperationStatus,
        @Param("completedAt") completedAt: ZonedDateTime
    ): Int
}

