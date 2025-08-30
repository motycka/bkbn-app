package com.motycka.operation.infrastructure

import com.motycka.operation.domain.OperationStatus
import com.motycka.shared.BaseRepositoryTest
import io.kotest.matchers.shouldBe
import jakarta.persistence.EntityManager
import org.springframework.beans.factory.annotation.Autowired
import java.time.ZonedDateTime

class OperationRepositoryTest : BaseRepositoryTest() {

    @Autowired
    private lateinit var operationRepository: OperationRepository

    @Autowired
    private lateinit var entityManager: EntityManager

    init {
        "OperationRepository" - {

            "should save and find operation by id" {
                val operation = OperationEntity(
                    id = 0L,
                    status = OperationStatus.PROCESSING,
                    createdAt = ZonedDateTime.now()
                )
                val savedOperation = operationRepository.save(operation)

                val foundOperation = operationRepository.findById(savedOperation.id)

                foundOperation.isPresent shouldBe true
                foundOperation.get().status shouldBe OperationStatus.PROCESSING
            }

            "should update operation status and completedAt" {
                val operation = operationRepository.save(
                    OperationEntity(
                        id = 0L,
                        status = OperationStatus.PROCESSING,
                        createdAt = ZonedDateTime.now()
                    )
                )

                // Flush to ensure it's in the database
                operationRepository.flush()

                val completedAt = ZonedDateTime.now().withNano(0)

                val updatedRows = operationRepository.updateOperationStatus(
                    operationId = operation.id,
                    status = OperationStatus.SUCCESS,
                    completedAt = completedAt
                )

                // Flush the update and clear persistence context to force fresh read
                operationRepository.flush()
                entityManager.clear()

                // Then - verify the update
                updatedRows shouldBe 1

                val updatedOperation = operationRepository.findById(operation.id).get()
                updatedOperation.status shouldBe OperationStatus.SUCCESS
                updatedOperation.completedAt?.toInstant() shouldBe completedAt.toInstant()
            }

            "should not update non-existent operation" {
                val completedAt = ZonedDateTime.now().withNano(0)
                val updatedRows = operationRepository.updateOperationStatus(
                    operationId = 999L,
                    status = OperationStatus.SUCCESS,
                    completedAt = completedAt
                )

                updatedRows shouldBe 0
            }

            "should save operation with all status types" {
                val testCases = listOf(
                    OperationStatus.PROCESSING to null,
                    OperationStatus.SUCCESS to ZonedDateTime.now().withNano(0),
                    OperationStatus.FAILURE to ZonedDateTime.now().withNano(0),
                    OperationStatus.PARTIAL_SUCCESS to ZonedDateTime.now().withNano(0)
                )

                testCases.forEach { (status, completedAt) ->
                    val operation = operationRepository.save(
                        OperationEntity(
                            id = 0L,
                            status = status,
                            createdAt = ZonedDateTime.now(),
                            completedAt = completedAt
                        )
                    )

                    val foundOperation = operationRepository.findById(operation.id).get()
                    foundOperation.status shouldBe status
                    if (completedAt != null) {
                        foundOperation.completedAt?.toInstant() shouldBe completedAt.toInstant()
                    } else {
                        foundOperation.completedAt shouldBe null
                    }
                }
            }
        }
    }
}
