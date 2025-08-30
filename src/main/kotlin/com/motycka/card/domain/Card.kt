package com.motycka.card.domain

data class Card(
    val id: CardId,
    val name: String,
    val pngUrl: String?,
    val status: CardStatus,
)
