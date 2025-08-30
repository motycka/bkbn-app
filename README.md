# Magic Cards Application

## Foreword

I realize for this application, some of the architectural choices may be **significant overkill**.
The initial implementation was fairly quick and simple, but I wanted to try something new. 
And because I enjoyed working on it, I decided to delve deeper and spend more time on it.

### Things I Explored

1. **Arrow-kt for Functional Error Handling**  
   I haven't used Arrow before, so I expect to have made mistakes. The `Either<ApplicationError, T>` pattern for type-safe error handling was enjoyable to work with. Review and feedback are welcome.

2. **JPA/Hibernate with Spring Data**  
   I don't work with JPA/Hibernate regularly and have limited experience. I focused on learning proper repository patterns, custom queries, and entity lifecycle management.

3. **Clean Architecture / Domain-driven Design**  
   I wanted to try hexagonal architecture but found it overkill for this scope. Instead, I chose to structure the code by domain (card, operation, scryfall, shared). While this is also overkill for a simple app, most real-world applications benefit from this approach, so I wanted to demonstrate DDD knowledge.

4. **Asynchronous Processing with Worker Pattern**  
   Implemented a background worker system with queue-based processing, rate limiting, and operation status tracking.

## Architecture Overview

### Clean Architecture Implementation

The project follows clean architecture principles with clear separation of concerns:

```
src/main/kotlin/com/motycka/
├── card/
│   ├── application/     # Use cases and services
│   ├── domain/         # Domain entities and value objects
│   ├── infrastructure/ # JPA entities and repositories
│   └── presentation/   # REST controllers and DTOs
├── operation/
│   ├── application/
│   ├── domain/
│   ├── infrastructure/
│   └── presentation/
├── scryfall/          # External API integration
└── shared/            # Common utilities and error handling
```

### Key Architectural Patterns

1. **Repository Pattern**: Custom repository methods with JPA query abstractions
2. **Use Case Pattern**: Single-purpose application services (`NewOperationUseCase`, `GetProcessingOperationsByAgeUseCase`)
3. **Worker Pattern**: Asynchronous background processing with `CardDownloadWorker`
4. **Observer Pattern**: Event-driven processing with Spring's `ApplicationReadyEvent`
5. **Functional Error Handling**: Arrow's `Either` for type-safe error propagation

### Domain-Driven Design Elements

#### Bounded Contexts
- **Card Context**: Card entities with status management and metadata
- **Operation Context**: Operation tracking with card relationships  
- **Scryfall Integration Context**: External API interaction boundary

#### Domain Modeling
- **Entities**: `Card`, `CardOperation` with proper identity and lifecycle
- **Value Objects**: `CardId`, `OperationId` providing type safety
- **Aggregates**: Operation as aggregate root managing related card operations
- **Domain Services**: Business logic encapsulated in service classes

### Model Types and Separation

The application uses three distinct model types:

1. **Domain Models**: Pure domain entities and value objects (`Card`, `OperationId`, `CardStatus`)
2. **Infrastructure Models**: JPA entities for persistence (`CardEntity`, `OperationEntity`) 
3. **Presentation Models**: API contracts (`CardRequest`, `CardDetailResponse`, `OperationResponse`)

This separation allows independent evolution of:
- Database schema (infrastructure)
- REST API contracts (presentation)  
- Business logic (domain)

Services handle conversion between these model types, maintaining clear boundaries.

To promote keeping the domains separate, I used `internal` visibility modifiers where appropriate, preventing accidental cross-domain access.

**Note:**
I also use typealiases for IDs (e.g., `typealias CardId = Long`) to avoid primitive obsession and enhance type safety.
This allows for easy refactoring if the underlying type changes (e.g., switching to UUIDs). 
It is also convenient when searching for usages of specific ID types.

## Error Handling Strategy

### Functional Error Handling with Arrow

I used Arrow's `Either` type for comprehensive error handling across layers. All errors are represented by a unified `ApplicationError` class:

```kotlin
data class ApplicationError(
    val traceId: UUID = UUID.randomUUID(),
    val message: String,
    val exception: Throwable?,
    val httpStatus: HttpStatus?
)
```

## Asynchronous Processing Architecture

### Background Worker System

The `CardDownloadWorker` implements async processing:

**Architectural decisions:**
- Single global queue for all operations (LinkedBlockingQueue)
- One consumer worker thread with CompletableFuture
- Rate limiting with configurable delays (respects Scryfall API limits)
- Operation deduplication with ConcurrentHashMap
- Graceful failure handling and status updates

**Processing Flow:**
1. API request creates operation and queues card download tasks
2. Background worker processes tasks with rate limiting
3. Each card download updates both `CardEntity` and `CardOperationEntity` status
4. Operation status computed and persisted based on card completion states
5. API provides real-time operation and card status

## Data Persistence Strategy

### Database Design

Well-normalized relational schema:
```sql
-- Core tables with proper relationships
card              # Card entities with metadata and status
operation         # Operation tracking with timestamps  
card_operation    # Many-to-many relationship with composite keys
```

### JPA/Hibernate Configuration
- **Database**: H2 file-based for development with easy setup
- **Migration**: Flyway for schema versioning and reproducible deployments
- **Validation**: `hibernate.ddl-auto: validate` ensuring schema consistency
- **Performance**: Virtual threads enabled for improved concurrency

### Repository Pattern Implementation
- **Custom query methods** using JPQL for complex joins and filtering
- **Transactional operations** ensuring data consistency across entities
- **Batch operations** for improved performance during bulk operations
- **Type-safe queries** returning domain objects directly from repositories

## REST API Design

### RESTful Resource Architecture

**Card Endpoints:**
- `POST /api/cards` - Initiate card downloads (returns operation ID for tracking)
- `GET /api/cards` - Retrieve all cards with current status and metadata

**Operation Endpoints:**
- `GET /api/operations` - List all operations with detailed card information
- `GET /api/operations/{operationId}` - Get specific operation details and progress

### API Design Principles
- **Resource-oriented URLs** following REST conventions
- **Consistent response structure** with proper HTTP status codes
- **Type-safe path variables** using domain-specific types (`OperationId`)
- **Clear separation** between request/response DTOs and domain models
- **Comprehensive error responses** mapped from `Either` types

## Testing Strategy

### Testing Framework Stack
- **Kotest**: BDD-style specifications with descriptive, readable test structure
- **MockK**: Kotlin-first mocking with comprehensive verification capabilities
- **Arrow Test Extensions**: Testing support for `Either` types and functional patterns
- **Spring Test**: Integration testing with test slices and application context

### Testing Architecture

**Unit Testing:**
- **Service Layer**: Full business logic coverage with mocked dependencies
- **Repository Layer**: Database integration tests with `BaseRepositoryTest`
- **Controller Layer**: Web layer testing with MockMvc and Spring test slices

**Test Data Management:**
- **Centralized fixtures** (`Fixtures.kt`) for consistent test data
- **Entity refresh patterns** for proper JPA testing with `EntityManager.clear()`
- **Type-safe test builders** for complex domain objects

## Technology Choices and Rationale

### Core Stack
- **Kotlin 2.2.0**: Null safety, concise syntax, and excellent Spring Boot integration
- **Spring Boot 3.5.0**: Modern framework with virtual threads and reactive capabilities
- **JPA/Hibernate**: Mature ORM with powerful query capabilities and caching
- **H2 Database**: Fast development setup with file persistence for data retention

### Key Libraries
- **Arrow 1.2.0**: Functional programming patterns and type-safe error handling
- **Spring Data JPA**: Repository abstraction reducing boilerplate code
- **Flyway**: Database migration management for production deployments
- **Kotest**: Modern testing framework with excellent Kotlin integration

### Configuration Management
- **Property-based configuration** with `@ConfigurationProperties` for type safety
- **Environment-specific settings** through Spring profiles
- **Externalized configuration** for API URLs, rate limiting, and operational parameters

## Configuration

### Scryfall API Integration
The Scryfall API requires Good Citizenship practices:
- **Custom User-Agent header** for API identification
- **Rate limiting** (10 requests/second max, configurable delay)
- **Error handling** for API failures and network issues

All API configuration is externalized:
```yaml
scryfall:
  api:
    url: https://api.scryfall.com
    user-agent: Motycka-App/1.0

application:
  download-delay-ms: 1000  # Rate limiting delay
  download-max-cards: 5    # Processing limits
```

## API Changes from Original Assignment

I made several improvements to make the API more RESTful and user-friendly:

1. **Enhanced REST design**: Operations have their own endpoint (`/operations/{id}`) rather than mixing with cards
2. **Added card listing**: `GET /cards` to view all downloaded cards with status
3. **Added operation listing**: `GET /operations` to track all processing operations
4. **Improved response structure**: Consistent JSON structure with proper HTTP status codes

## Notable Design Decisions and Trade-offs

### Architectural Strengths
1. **Functional Error Handling**: Comprehensive, type-safe error management
2. **Clean Architecture**: Well-separated concerns enabling independent evolution
3. **Strong Typing**: Value objects and domain types preventing primitive obsession
4. **Comprehensive Testing**: High coverage with modern testing practices
5. **Async Processing**: Robust background processing respecting external API limits

### Design Trade-offs Made
1. **Single Worker Thread**: Simplified concurrency model vs. parallel processing complexity
2. **In-Memory Queue**: Simple implementation vs. persistent queue durability
3. **H2 Database**: Easy development setup vs. production database features
4. **Domain Coupling**: Used interface injection vs. full domain event pattern

### Domain Dependencies

There's an intentional dependency between card and operation domains, handled through:
- **Interface Segregation**: `OperationStatusNotifier` interface for loose coupling
- **Dependency Inversion**: IoC container manages the dependency injection

**Alternative Approaches Considered:**
- **Domain Events**: Would provide full decoupling but seemed overkill for this scope
- **Port/Adapter Pattern**: Full hexagonal architecture compliance but added complexity
- **Message Queues**: External event system for distributed processing

## Future Improvements

### Observability and Operations
- **Metrics and Monitoring**: Application metrics, performance dashboards
- **Distributed Tracing**: Request correlation across async operations
- **Health Checks**: Detailed application health endpoints
- **Structured Logging**: Enhanced log correlation and search capabilities

### Resilience and Scalability  
- **Circuit Breakers**: Fault tolerance for external API dependencies
- **Retry Mechanisms**: Configurable retry logic with exponential backoff
- **Multiple Workers**: Parallel processing with controlled concurrency
- **Distributed Processing**: Message queue integration for horizontal scaling

### Production Readiness
- **Production Database**: PostgreSQL with connection pooling and transactions
- **Security**: Authentication, authorization, and API key management
- **Caching**: Redis integration for improved performance
- **Container Deployment**: Docker containerization with Kubernetes manifests

## Running the Application

### Prerequisites
- Java 23+ (virtual threads support)
- Gradle 8.14+

### Development Setup
```bash
# Build the application
./gradlew build

# Run tests
./gradlew test

# Start the application
./gradlew bootRun
```

### API Usage
```bash
# Start card downloads
curl -X POST http://localhost:8080/api/cards \
  -H "Content-Type: application/json" \
  -d '{"cardNames": ["Lightning Bolt", "Black Lotus"]}'

# Check operation status  
curl http://localhost:8080/api/operations/{operationId}

# List all cards
curl http://localhost:8080/api/cards
```
