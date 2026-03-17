# Tariff Module Implementation Plan

## Project Overview
This project implements a tariff module server that communicates with a CHF module using gRPC+protobuf. The server will act as the Tarificador that receives messages from the CHF application (client).

## Technical Requirements

### Core Functionality
1. **gRPC Server Implementation**
   - Implement gRPC service endpoints for CreateQuota, UpdateQuota, and ReleaseQuota
   - Handle protobuf message serialization/deserialization
   - Use HTTP/2 protocol for communication

2. **Configuration Management**
   - Host and port configuration (default: localhost:8081)
   - Log file path configuration
   - All configurations should be configurable via external YAML configuration files

3. **Business Logic**
   - CreateQuota: Return successful response with same chargingDataReference and invocationSequenceNumber
   - UpdateQuota: Return successful response with same chargingDataReference and invocationSequenceNumber
   - ReleaseQuota: Return response with same chargingDataReference and invocationSequenceNumber
   - For Create and Update operations:
     - Same number of rating group responses as received
     - Same rating groups
   - Random granted units between 4 MB and 5 MB (converted to bytes). The value will be generated as an integer number of bytes using the formula `value = randomBetween(4,5) * 1024 * 1024`.
     - Validity time of 3600 seconds

4. **Logging**
   - Generate logs in configurable log file path
   - Include proper debugging details for each operation
   - Log request processing, response generation, and any errors

## Implementation Approach

### 1. Project Structure
```
src/
├── main/
│   ├── java/
│   │   └── [package-name]/
│   │       ├── TariffServer.java              # Main server class
│   │       ├── TariffServiceImpl.java         # gRPC service implementation
│   │       ├── ConfigManager.java             # Configuration management
│   │       ├── LoggerManager.java             # Logging setup
│   │       └── utils/
│   │           └── Constants.java             # Constants and utilities
│   └── resources/
│       ├── application.yml                    # Configuration file
│       └── logback.xml                        # Logging configuration
└── test/
    └── java/
        └── [package-name]/
            └── TariffServiceTest.java         # Unit tests (not required per instructions)
```

### 2. Dependencies
- Java 17
- gRPC Java libraries
- Protobuf Java runtime
- SLF4J with Logback for logging
- Maven or Gradle build system

### 3. Key Implementation Details

#### Server Configuration
 - Default host: localhost
 - Default port: 8081
 - Configurable log file path via YAML configuration
 - The server will be configured with a thread pool (default gRPC executor) to safely handle concurrent RPC calls.

#### Request Handling
- CreateQuota: Process rating groups and return responses with random granted units (4-5MB) and validity time (3600s)
- UpdateQuota: Process rating groups and return responses with random granted units (4-5MB) and validity time (3600s)
- ReleaseQuota: Return same chargingDataReference and invocationSequenceNumber as received

#### Logging
- Log incoming requests with parameters
- Log processing steps
- Log response generation
 - Log any errors or exceptions
 - Map unexpected errors to appropriate gRPC status codes (e.g., INTERNAL, INVALID_ARGUMENT) and log the mapping details.

### 4. Development Steps
1. Set up Maven project with Java 17
2. Generate gRPC classes from protobuf definition
3. Implement server configuration management with YAML using SnakeYAML (or Spring Boot's built‑in support) to load `application.yml`.
4. Implement logging infrastructure
5. Implement gRPC service endpoints
6. Implement business logic for all operations
7. Configure build and deployment

### 5. Testing Strategy (optional)
*Testing is optional per user request. If added later, consider unit tests for service logic, integration tests for gRPC endpoints, mocking external dependencies, and validation of configuration loading.*