package com.motycka.card.presentation

data class CardRequest(
    val cardNames: Set<String>
) {
    init {
        require(cardNames.isNotEmpty()) { "Specify at least one card name" }
        require(cardNames.size <= 100) { "You can fetch maximum of 100 cards" }
    }
}

