# JConnect Chat Application

A multi-user chat application built with Java RMI and JavaFX.

## Project Structure

| Module | Description |
|--------|-------------|
| `common` | Shared DTOs, interfaces, and utilities |
| `server` | RMI server with database connectivity |
| `client` | JavaFX chat client |
| `admin` | JavaFX admin panel |

---

## Building Executable JARs

### Prerequisites
- Java 23+
- Maven 3.9+

### Build Command

```bash
mvn clean package -DskipTests
```

This creates fat JARs (with all dependencies bundled) in each module's `target/` folder:

| Output JAR | Location |
|------------|----------|
| `server-1.0.0.jar` | `server/target/` |
| `client-1.0.0.jar` | `client/target/` |
| `admin-1.0.0.jar` | `admin/target/` |

---

## Running the JARs

### 1. Start the Server

```bash
java -jar server-1.0.0.jar
```

Expected output:
```
Hello, Server!
Server is up and services are re-exported.
Server is up on port 1099
```

### 2. Start Client(s)

```bash
java -jar client-1.0.0.jar
```

> **Note:** You can run multiple client instances on the same machine without port conflicts.

### 3. Start Admin Panel

```bash
java -jar admin-1.0.0.jar
```

---

## Deployment Notes

### Multi-Client Support
- The client uses **dynamic RMI ports** (port 0), allowing multiple instances on the same PC.
- Each client callback is exported on an ephemeral port assigned by the OS.

### Database Setup
1. Create the database using scripts in `server/src/main/resources/database/`
2. Ensure MySQL is running on port 3306