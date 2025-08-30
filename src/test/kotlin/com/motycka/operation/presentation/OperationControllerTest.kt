package com.motycka.operation.presentation

import arrow.core.left
import arrow.core.right
import com.fasterxml.jackson.databind.ObjectMapper
import com.motycka.operation.application.OperationService
import com.motycka.operation.domain.OperationStatus
import com.motycka.shared.Fixtures
import com.motycka.shared.Fixtures.operationResponse
import io.kotest.core.spec.style.FreeSpec
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.test.web.servlet.setup.MockMvcBuilders

class OperationControllerTest : FreeSpec({

    val operationService = mockk<OperationService>()
    val controller = OperationController(operationService)
    val mockMvc = MockMvcBuilders.standaloneSetup(controller).build()
    val objectMapper = ObjectMapper()

    beforeEach {
        clearAllMocks()
    }

    "OperationController" - {

        "GET /api/operations" - {

            "should return 200 OK with list of operations when operations exist" {
                val expectedOperations = listOf(
                    operationResponse(
                        id = 1,
                        cards = setOf(
                            Fixtures.CardResponses.LIGHTNING_BOLT,
                            Fixtures.CardResponses.COUNTERSPELL
                        ),
                        operationStatus = OperationStatus.SUCCESS
                    ),
                    operationResponse(
                        id = 2,
                        cards = setOf(
                            Fixtures.CardResponses.BLACK_LOTUS,
                            Fixtures.CardResponses.COUNTERSPELL
                        ),
                        operationStatus = OperationStatus.SUCCESS
                    )
                )

                every { operationService.getOperations() } returns expectedOperations.right()

                mockMvc.perform(get("/api/operations"))
                    .andExpect(status().isOk)
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].id").value(1))
                    .andExpect(jsonPath("$[0].status").exists())
                    .andExpect(jsonPath("$[0].cards").isArray)

                verify(exactly = 1) {
                    operationService.getOperations()
                }
            }

            "should return 200 OK with empty list when no operations exist" {
                every { operationService.getOperations() } returns emptyList<OperationResponse>().right()

                mockMvc.perform(get("/api/operations"))
                    .andExpect(status().isOk)
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(content().string("[]"))

                verify(exactly = 1) {
                    operationService.getOperations()
                }
            }

            "should return 500 INTERNAL SERVER ERROR when service fails" {
                val applicationError = Fixtures.applicationError

                every { operationService.getOperations() } returns applicationError.left()

                mockMvc.perform(get("/api/operations"))
                    .andExpect(status().isInternalServerError)

                verify(exactly = 1) {
                    operationService.getOperations()
                }
            }
        }

        "GET /api/operations/{operationId}" - {

            "should return 200 OK with operation details when operation exists" {
                val operationId = 1L
                val expectedOperation = operationResponse(
                    id = 1,
                    cards = setOf(
                        Fixtures.CardResponses.LIGHTNING_BOLT,
                        Fixtures.CardResponses.COUNTERSPELL
                    ),
                    operationStatus = OperationStatus.SUCCESS
                )

                every { operationService.getOperation(operationId) } returns expectedOperation.right()

                mockMvc.perform(get("/api/operations/$operationId"))
                    .andExpect(status().isOk)
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.id").value(operationId))
                    .andExpect(jsonPath("$.status").value("SUCCESS"))
                    .andExpect(jsonPath("$.cards").isArray)
                    .andExpect(jsonPath("$.cards.length()").value(2))

                verify(exactly = 1) {
                    operationService.getOperation(operationId = operationId)
                }
            }

            "should return 404 NOT FOUND when operation does not exist" {
                val operationId = 999L
                val notFoundError = com.motycka.shared.notFoundError("Operation $operationId not found")

                every { operationService.getOperation(operationId) } returns notFoundError.left()

                mockMvc.perform(get("/api/operations/$operationId"))
                    .andExpect(status().isNotFound)

                verify(exactly = 1) {
                    operationService.getOperation(operationId = operationId)
                }
            }

            "should return 500 INTERNAL SERVER ERROR when service fails" {
                val operationId = Fixtures.OPERATION_ID
                val applicationError = Fixtures.applicationError

                every { operationService.getOperation(operationId) } returns applicationError.left()

                mockMvc.perform(get("/api/operations/$operationId"))
                    .andExpect(status().isInternalServerError)

                verify(exactly = 1) {
                    operationService.getOperation(operationId = operationId)
                }
            }

            "should handle invalid operation ID format" {
                mockMvc.perform(get("/api/operations/invalid"))
                    .andExpect(status().isBadRequest)

                verify(exactly = 0) {
                    operationService.getOperation(operationId = any())
                }
            }
        }
    }
})
