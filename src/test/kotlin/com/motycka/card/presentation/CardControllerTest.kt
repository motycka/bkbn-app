package com.motycka.card.presentation

import arrow.core.left
import arrow.core.right
import com.fasterxml.jackson.databind.ObjectMapper
import com.motycka.card.application.CardDownloadService
import com.motycka.card.application.CardService
import com.motycka.shared.Fixtures
import io.kotest.core.spec.style.FreeSpec
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.test.web.servlet.setup.MockMvcBuilders

class CardControllerTest : FreeSpec({

    val cardService = mockk<CardService>()
    val cardDownloadService = mockk<CardDownloadService>()
    val controller = CardController(cardService, cardDownloadService)
    val mockMvc = MockMvcBuilders.standaloneSetup(controller).build()
    val objectMapper = ObjectMapper()

    beforeEach {
        clearAllMocks()
    }

    "CardController" - {

        "POST /api/cards" - {

            "should return 201 CREATED with operation ID when card download starts successfully" {
                val request = CardRequest(
                    cardNames = setOf(
                        Fixtures.CardResponses.LIGHTNING_BOLT.name,
                        Fixtures.CardResponses.COUNTERSPELL.name
                    )
                )

                every {
                    cardDownloadService.startCardDownloads(cardRequest = request)
                } returns CardOperationResponse(operationId = Fixtures.OPERATION_ID).right()

                mockMvc.perform(
                    post("/api/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                )
                    .andExpect(status().isCreated)
                    .andExpect(content().string("""{"operationId":1}"""))

                verify(exactly = 1) {
                    cardDownloadService.startCardDownloads(cardRequest = request)
                }
            }

            "should return 400 BAD REQUEST when request contains invalid data" {
                every {
                    cardDownloadService.startCardDownloads(cardRequest = any())
                } returns Fixtures.applicationError.left()

                mockMvc.perform(
                    post("/api/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""{"cardNames": []}""")
                )
                    .andExpect(status().isBadRequest)

                verify(exactly = 0) {
                    cardDownloadService.startCardDownloads(cardRequest = any())
                }
            }

            "should return 500 INTERNAL SERVER ERROR when service fails" {

                val request = CardRequest(
                    cardNames = setOf(
                        Fixtures.CardResponses.LIGHTNING_BOLT.name
                    )
                )

                every {
                    cardDownloadService.startCardDownloads(cardRequest = any())
                } returns Fixtures.applicationError.left()

                mockMvc.perform(
                    post("/api/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                )
                    .andExpect(status().isInternalServerError)
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.traceId").exists())
                    .andExpect(jsonPath("$.message").value("Oh no! Something went wrong."))
                    .andExpect(jsonPath("$.httpStatus").value(500))

                verify(exactly = 1) {
                    cardDownloadService.startCardDownloads(cardRequest = request)
                }
            }
        }

        "GET /api/cards" - {

            "should return 200 OK with list of cards when cards exist" {
                val response = listOf(
                    Fixtures.CardResponses.LIGHTNING_BOLT,
                    Fixtures.CardResponses.COUNTERSPELL,
                    Fixtures.CardResponses.TIME_WALK,
                )

                every { cardService.getAllCards() } returns response.right()

                mockMvc.perform(get("/api/cards"))
                    .andExpect(status().isOk)
                    .andExpect(jsonPath("$.length()").value(3))
                // TODO verify full response content

                verify(exactly = 1) {
                    cardService.getAllCards()
                }
            }

            "should return 200 OK with empty list when no cards exist" {
                every { cardService.getAllCards() } returns emptyList<CardDetailResponse>().right()

                mockMvc.perform(get("/api/cards"))
                    .andExpect(status().isOk)
                    .andExpect(content().string("[]"))

                verify(exactly = 1) {
                    cardService.getAllCards()
                }
            }

            "should return 500 INTERNAL SERVER ERROR when service fails" {
                val applicationError = Fixtures.applicationError

                every { cardService.getAllCards() } returns applicationError.left()

                mockMvc.perform(get("/api/cards"))
                    .andExpect(status().isInternalServerError)
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.traceId").exists())
                    .andExpect(jsonPath("$.message").value("Oh no! Something went wrong."))
                    .andExpect(jsonPath("$.httpStatus").value(500))

                verify(exactly = 1) {
                    cardService.getAllCards()
                }
            }
        }
    }
})
