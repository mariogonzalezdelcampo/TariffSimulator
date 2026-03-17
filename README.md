# Tariff Simulator

## Overview

This project implements a **tariff module server** that communicates with a CHF module using **gRPC** and **Protocol Buffers**. The server acts as the *Tarificador* and provides three RPC methods:

- `CreateQuota`
- `UpdateQuota`
- `ReleaseQuota`

The implementation follows the requirements described in `AGENTS.md`:

- Host and port are configurable (default `localhost:8081`).
- Logs are written to a configurable file (`logs/tariff.log`).
- For `CreateQuota` and `UpdateQuota` the server returns a response that:
  - Echoes the received `chargingDataReference` and `invocationSequenceNumber`.
  - Returns the same number of rating‑group elements as received.
  - Uses the same rating‑group IDs.
  - Generates a **random granted units** value between **4 MB and 5 MB** (converted to bytes).
  - Sets a **validity time** of **3600 seconds**.
- `ReleaseQuota` simply echoes the `chargingDataReference` and `invocationSequenceNumber`.
- All operations are logged with detailed request/response information and any errors are mapped to appropriate gRPC status codes.

## Technology Stack

- **Java 17**
- **Maven** for build and dependency management
- **gRPC Java** (`grpc-netty-shaded`, `grpc-protobuf`, `grpc-stub`)
- **Protocol Buffers** (`protobuf-java`)
- **SLF4J** with **Logback** for logging
- **SnakeYAML** for loading the YAML configuration file
- **javax.annotation-api** (required for generated gRPC code)

## Project Structure

```
TariffSimulator/
├─ src/
│  ├─ main/
│  │  ├─ java/com/example/tariff/
│  │  │  ├─ TariffServer.java          # Starts the gRPC server
│  │  │  ├─ TariffServiceImpl.java     # Service implementation (business logic)
│  │  │  ├─ ConfigManager.java         # Loads `application.yml`
│  │  │  └─ LoggerManager.java (optional) – configures Logback
│  │  └─ resources/
│  │     ├─ application.yml           # Host, port and log file path
│  │     └─ logback.xml               # Logback configuration
│  └─ proto/
│     └─ ccs_charging.proto          # Protobuf contract
├─ pom.xml                               # Maven configuration
├─ README.md                             # This file
└─ .gitignore                            # Ignored files/folders
```

## Installation & Build

### Prerequisites

- **Java Development Kit (JDK) 17** or newer
- **Maven 3.8+**

### Steps

1. **Clone the repository** (or copy the project folder).
2. Open a terminal in the project root (`TariffSimulator`).
3. **Compile the project** and generate the protobuf sources:
   ```bash
   mvn -B compile
   ```
4. **Package the application** (optional, creates an executable JAR):
   ```bash
   mvn -B package
   ```
   The JAR will be located at `target/tariff-simulator-1.0.0-SNAPSHOT.jar`.

## Running the Server

You can start the server directly from the compiled classes or from the packaged JAR.

### From compiled classes
```bash
mvn -B exec:java -Dexec.mainClass=com.example.tariff.TariffServer
```

### From the JAR
```bash
java -jar target/tariff-simulator-1.0.0-SNAPSHOT.jar
```

The server will read `src/main/resources/application.yml` for the host, port and log file location. By default it listens on **localhost:8081** and writes logs to `logs/tariff.log`.

## Testing the Service

No unit tests are included (as per the requirements), but you can manually test the RPC methods using **grpcurl** or by writing a small client.

### Using grpcurl
1. Install `grpcurl` (see https://github.com/fullstorydev/grpcurl).
2. Test `CreateQuota` (replace `<host>` and `<port>` if you changed them):
   ```bash
   grpcurl -plaintext -d '{
     "chargingDataReference": "ref123",
     "invocationSequenceNumber": 1,
     "subscriberIdentifier": "sub001",
     "invocationTimestamp": 1700000000000,
     "ratingGroups": [{"ratingGroup": 1, "requestedUnits": 0}],
     "mcc": "001",
     "mnc": "01"
   }' <host>:<port> ccs.charging.ChargingService/CreateQuota
   ```
3. Similarly you can call `UpdateQuota` and `ReleaseQuota` by adjusting the JSON payload.

The response will contain the echoed fields and a list of `ratingGroup` entries with random `grantedUnits` (between 4 MB and 5 MB) and `validityTime` set to **3600**.

## Logging

All requests, responses and errors are logged to the file defined in `application.yml` (`logs/tariff.log`). The Logback configuration (`logback.xml`) formats each entry with a timestamp, log level and logger name.

## Customisation

- **Configuration**: Edit `src/main/resources/application.yml` to change the host, port or log file path.
- **Logging**: Adjust `logback.xml` for different log levels or appenders (e.g., console output).
- **Business Logic**: Modify `TariffServiceImpl.java` if you need different quota calculation rules.

---

*This README was generated automatically to document the current implementation.*
