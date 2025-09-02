package com.motycka.card.presentation

import arrow.core.Either
import arrow.core.EitherNel
import arrow.core.left
import arrow.core.nel
import arrow.core.right

data class CardRequest(
    val cardNames: Set<String>
)


sealed class CardValidationError(val message: String) {
    object EmptyCardList : CardValidationError("Specify at least one card name")
    object TooManyCards : CardValidationError("You can fetch a maximum of 100 cards")
    object BlankCardName : CardValidationError("Card names cannot be empty or blank")
}


fun validateCardListNotEmpty(names: Set<String>): EitherNel<CardValidationError, Set<String>> =
    if (names.isNotEmpty()) names.right()
    else CardValidationError.EmptyCardList.nel().left()

fun validateCardListSize(names: Set<String>): EitherNel<CardValidationError, Set<String>> =
    if (names.size <= 100) names.right()
    else CardValidationError.TooManyCards.nel().left()

fun validateNoBlankNames(names: Set<String>): EitherNel<CardValidationError, Set<String>> =
    if (names.all { it.isNotBlank() }) names.right()
    else CardValidationError.BlankCardName.nel().left()

fun validateCardRequest(req: CardRequest): EitherNel<CardValidationError, CardRequest> =
    Either.zipOrAccumulate(
        validateCardListNotEmpty(req.cardNames),
        validateCardListSize(req.cardNames),
        validateNoBlankNames(req.cardNames)
    ) { _, _, _ -> req }
