package com.motycka.operation.infrastructure

import com.motycka.operation.domain.OperationId
import com.motycka.operation.domain.OperationStatus
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.ZonedDateTime

@Entity
@Table(name = "operation")
data class OperationEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: OperationId,

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    val status: OperationStatus,

    @Column(nullable = false)
    val createdAt: ZonedDateTime,

    @Column(nullable = true)
    val completedAt: ZonedDateTime? = null,
) {
    constructor() : this(
        id = 0L,
        status = OperationStatus.PROCESSING,
        createdAt = ZonedDateTime.now(),
        completedAt = null,
    )
}
