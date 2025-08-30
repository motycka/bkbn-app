package com.motycka.operation.infrastructure

import com.motycka.card.domain.CardId
import com.motycka.card.domain.CardStatus
import com.motycka.operation.domain.OperationId
import jakarta.persistence.*

@Entity
@Table(name = "card_operation")
data class CardOperationEntity(
    @EmbeddedId
    val id: CardOperationId = CardOperationId(),

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    val status: CardStatus = CardStatus.PROCESSING
) {
    constructor() : this(
        id = CardOperationId(),
        status = CardStatus.PROCESSING
    )

    constructor(
        operationId: OperationId,
        cardId: CardId,
        status: CardStatus
    ) : this(
        id = CardOperationId(
            operationId = operationId,
            cardId = cardId
        ),
        status = status
    )

    val operationId: OperationId
        get() = id.operationId

    val cardId: CardId
        get() = id.cardId
}

@Embeddable
data class CardOperationId(
    @Column(name = "operation_id")
    val operationId: OperationId = 0L,

    @Column(name = "card_id")
    val cardId: CardId = 0L
) : java.io.Serializable {
    constructor() : this(
        operationId = 0L,
        cardId = 0L
    )
}
