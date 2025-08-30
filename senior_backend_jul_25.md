# Senior Backend Engineer Take-home Assignment

Thank you for your interest in joining the TECH team at BKBN! This assignment is designed to evaluate your ability to design, implement, and deliver a small but meaningful backend feature. We look forward to seeing your approach.

---

## Overview

You will create a small Spring Boot application (in **Java** or **Kotlin**) that:

1. Exposes a REST API for receiving a list of Magic: The Gathering (MtG) card names. This request should be handled asynchronously (non-blocking).
2. Fetches the **PNG image URLs** for each card from the [Scryfall API](https://scryfall.com/docs/api) in the background.
3. Stores the operation results (including partial or complete failures) in a database (H2 or PostgreSQL container).
4. Allows subsequent calls to check the status of the ongoing operation by its ID.

---

## Requirements & Deliverables

### 1. Self-contained Project

- **Spring Boot** application in **Java** or **Kotlin**.
- Should be runnable via:
  - A single **JAR** (`mvn spring-boot:run` or `./gradlew bootRun`).
  - **Docker** container (`docker build` and `docker run`).
- Include a short **README** (such as this file) with instructions on how to build and run.

### 2. Non-blocking REST Endpoint

- **Endpoint**: Receives a list of MtG card names (e.g., `["Lightning Bolt", "Counterspell"]`) and returns an **operation ID** immediately.
- The request should **not** block while fetching data from Scryfall.  

### 3. Asynchronous Fetching & Persistence

- After receiving the list of card names, the application must:
  1. Fetch the **PNG URL** for each card from the Scryfall API.
  2. Store the operation’s state and results in a database (H2, PostgreSQL, or your preferred embedded DB).
  3. Handle failure cases (unreachable Scryfall, invalid card names, etc.) gracefully.

### 4. Operation Status Endpoint

- Provide a way to check the status of the operation:
  - **PROCESSING**: if still processing.
  - **SUCCESS**: with the resulting list of PNG URLs.
  - **FAILURE**: if all requests failed, with an error description.
  - **PARTIAL_SUCCESS**: if some requests succeeded but others failed.

---

## Suggested Implementation Details

- **Database**: 
  - H2 (in-memory or file-based) is sufficient. 
  - PostgreSQL via Docker is fine as well (include instructions). 
  - Flyway/Liquibase migrations are optional but welcome.

- **Concurrency/Threading**: 
  - The endpoint will receive between 1 and 100 cards. 
  - Design your asynchronous solution accordingly.
  - Avoid blocking threads while waiting for external I/O (i.e., Scryfall requests).

- **Scryfall API**:
  - Scryfall offers a free-to-use API with generous rate limits.  
  - Handle possible request failures robustly.

---

## Example Usage

### 1. Submit Operation (`POST /cards`)

**Request**:

```json
{
  "cardNames": ["Lightning Bolt", "Black Lotus", "Counterspell"]
}
```

**Response**:

```json
{
  "operationId": "some-generated-id"
}
```

### 2. Check Status (`GET /cards/{operationId}`)

**In-Progress Example**:

```json
{
  "operationId": "some-generated-id",
  "status": "PROCESSING"
}
```

**Success Example**:

```json
{
  "operationId": "some-generated-id",
  "status": "SUCCESS",
  "results": [
    {
      "cardName": "Lightning Bolt",
      "pngUrl": "https://..."
    }
  ]
}
```

**Partial Success Example**:

```json
{
  "operationId": "some-generated-id",
  "status": "PARTIAL_SUCCESS",
  "results": [
    {
      "cardName": "Lightning Bolt",
      "pngUrl": "https://..."
    }
  ],
  "failures": [
    {
      "cardName": "Black Lotus",
      "error": "Card not found"
    }
  ]
}
```

**Failure Example**:

```json
{
  "operationId": "some-generated-id",
  "status": "FAILURE",
  "error": "All requests failed"
}
```

---

## Testing Expectations

We don't require tests, but feel free to include unit tests you deem important. If minimal testing is provided, briefly explain your choice.

---

## Evaluation Criteria

- **Clean, maintainable code**: clear structure, readability.
- **Async / Non-blocking design**: proper asynchronous handling.
- **Robust error handling**: edge cases, external failures.
- **Persistence**: effective database storage of results.
- **Architecture**: sensible separation of concerns.

---

## Submission Guidelines

- Complete the assignment according to the above requirements.
- Provide source code (e.g., GitHub repository or Zip).
- Ensure your submission runs out of the box.

If you have any questions or need clarification, don't hesitate to ask.

Good luck—we look forward to talking to you about your solution!