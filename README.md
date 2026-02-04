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

## Deployment Setup (Windows)

###  Create Delivery Folder & Copy JARs

:: Create the directory
```bash
mkdir C:\JConnect-Delivery
```
:: Copy the JAR files
```bash
copy server\target\server-1.0.0.jar C:\JConnect-Delivery\
```
```bash
copy client\target\client-1.0.0.jar C:\JConnect-Delivery\
```
```bash
copy admin\target\admin-1.0.0.jar C:\JConnect-Delivery\
```

### Create Desktop Launch Scripts (Optional)
##### Create three separate text files on your Desktop, paste the code provided below into them, and save them with the .bat extension.

RunServer.bat
```bash
@echo off
title JConnect Server
echo Starting Server...
java -jar "C:\JConnect-Delivery\server-1.0.0.jar"
pause
```


RunClient.bat
```bash
@echo off
title JConnect Client
echo Starting Client...
start java -jar "C:\JConnect-Delivery\client-1.0.0.jar"
exit
```

RunAdmin.bat
```bash
@echo off
title JConnect Admin
echo Starting Admin Panel...
start java -jar "C:\JConnect-Delivery\admin-1.0.0.jar"
exit
```

---
## Deployment Notes

### Multi-Client Support
- The client uses **dynamic RMI ports** (port 0), allowing multiple instances on the same PC.
- Each client callback is exported on an ephemeral port assigned by the OS.

### Database Setup
1. Create the database using scripts in `server/src/main/resources/database/`
2. Ensure MySQL is running on port 3306