package com.motycka.card.infrastructure

import com.motycka.card.domain.CardId
import com.motycka.card.domain.CardStatus
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "card")
data class CardEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: CardId,

    @Column(nullable = false)
    val name: String,

    @Column(nullable = true)
    val pngUrl: String?,

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    val status: CardStatus,
)  {
    constructor() : this(
        id = 0L,
        name = "",
        pngUrl = null,
        status = CardStatus.PROCESSING,
    )

    constructor(name: String) : this(
        id = 0L,
        name = name,
        pngUrl = null,
        status = CardStatus.PROCESSING,
    )
}
