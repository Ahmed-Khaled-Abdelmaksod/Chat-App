# JConnect Chat Application

A multi-user chat application built with Java RMI and JavaFX.



## Features

* **User Management:** Registration, Login, and Friend invitations.
* **Communication:** Private chat and Group chat capabilities.
* **Media:** File and media sharing support.
* **Real-time Updates:** Notifications and status updates via RMI callbacks.
* **Administration:** Dedicated Admin Panel for system management.

## Architecture & Design

### Technical Overview
The system is built on **Java RMI** utilizing a **Duplex Communication model**:
* **Client to Server:** Standard RMI calls for registration, login, and fetching data.
* **Server to Client:** RMI Callbacks used to push real-time messages, notifications, and status updates.
* **Multi-Client Support:** Clients use **dynamic RMI ports (port 0)**, allowing multiple instances to run on the same machine without conflict.

  ### Design Patterns
1.  **Singleton:** For Database Connections and DAO Implementations.
2.  **DAO Pattern:** For data persistence and separation of logic.
3.  **Factory Pattern:** For RMI service exporting.
4.  **DTO Pattern:** Efficient packaging of data for network transmission.

### Tech Stack & Third-Party APIs
* **Language:** Java 23+
* **UI Framework:** JavaFX
* **Database:** MySQL (Connector/J)
* **Email Service:** Jakarta Mail (SMTP for invitations)
* **jBCrypt:** For secure password hashing and verification.
* **Build Tool:** Maven 3.9+


## Project Structure

| Module | Description |
|--------|-------------|
| `common` | Shared DTOs, interfaces, and utilities |
| `server` | RMI server with database connectivity |
| `client` | JavaFX chat client |
| `admin` | JavaFX admin panel |

---

## Prerequisites & Configuration

### 1. Environment Requirements
* **Java:** JDK 23 or higher
* **Maven:** 3.9 or higher
* **MySQL:** Running on port `3306`

### 2. Database Setup
1.  Ensure MySQL is running.
2.  Execute the scripts located in:  
    `server/src/main/resources/database/`

### 3. Application Configuration
Ensure you have configured the following before running (check configuration files):
* Database credentials.
* Email sender account (App Password) for Jakarta Mail.

---


## Building Executable JARs

### Build Command

Run the following command in the root directory to create fat JARs (bundled with dependencies):

```bash
mvn clean package -DskipTests
```
This creates fat JARs (with all dependencies bundled) in each module's `target/` folder:

| Output JAR | Location |
| --- | --- |
| `server-1.0.0.jar` | `server/target/` |
| `client-1.0.0.jar` | `client/target/` |
| `admin-1.0.0.jar` | `admin/target/` |

---

## Running the JARs

### 1. Start the Server

```bash
java -jar server-1.0.0.jar

```

**Expected output:**

```text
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

## Optional Deployment Setup (Windows)

### Create Delivery Folder & Copy JARs

:: Create the directory

```batch
mkdir C:\JConnect-Delivery

```

:: Copy the JAR files

```batch
copy server\target\server-1.0.0.jar C:\JConnect-Delivery\
copy client\target\client-1.0.0.jar C:\JConnect-Delivery\
copy admin\target\admin-1.0.0.jar C:\JConnect-Delivery\

```

### Create Desktop Launch Scripts (Optional)

##### Create these three .bat files on your Desktop for easy access.

**RunServer.bat**

```batch
@echo off
title JConnect Server
echo Starting Server...
java -jar "C:\JConnect-Delivery\server-1.0.0.jar"
pause

```

**RunClient.bat**

```batch
@echo off
title JConnect Client
echo Starting Client...
start java -jar "C:\JConnect-Delivery\client-1.0.0.jar"
exit

```

**RunAdmin.bat**

```batch
@echo off
title JConnect Admin
echo Starting Admin Panel...
start java -jar "C:\JConnect-Delivery\admin-1.0.0.jar"
exit

```
---

## Team Members
1. Abdelrahman Emad Elsheikh
2. Ahmed Abdelrahman Abdelhameeed
3. Ahmed Khaled Abdelmaksod
4. Ahmed Ramadan Ahmed
5. Sarah Sameh Noshy
