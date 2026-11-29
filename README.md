# KYU Campus Grade Management System

A Java-based distributed student grade management system developed using **Java Remote Method Invocation (Java RMI)**. The system enables lecturers to submit and publish student marks while allowing students to retrieve their marks and receive notifications when new marks are published.

## 1. Project Overview

The KYU Campus Grade Management System demonstrates the use of distributed computing concepts to support communication between multiple clients and a central server.

The system consists of three main components:

- **Server:** Manages grade records, handles client requests and coordinates notifications.
- **Lecturer Client:** Allows lecturers to submit student marks and publish marks for specific units.
- **Student Client:** Allows students to retrieve their marks and subscribe to notifications about published marks.

Java RMI enables the clients to invoke methods on a remote server as though they were interacting with local objects.

## 2. Key Features

### Lecturer Features
- Connect to the central grade management server.
- Submit student marks using a student ID and unit code.
- Validate submitted marks to ensure they fall between 0 and 100.
- Publish marks for a particular unit.
- Use unique request IDs to prevent duplicate submissions during retries.

### Student Features
- Connect to the central server.
- Retrieve marks using a student ID and unit code.
- Receive a message when marks for a unit are published.
- Subscribe to mark publication notifications.
- Unsubscribe from notifications when finished.
- Use time-limited subscriptions that automatically expire.

### Server Features
- Provide remote access to grade management services.
- Store submitted marks using concurrent data structures.
- Handle multiple client requests.
- Process notifications asynchronously using a thread pool.
- Remove expired subscriptions.
- Detect unreachable student clients and remove their subscriptions.
- Record notification and server startup failures in a log file.

## 3. Technologies Used

| Technology | Purpose |
|---|---|
| Java | Main programming language |
| Java RMI | Remote communication between clients and server |
| Java RMI Registry | Locates and provides access to remote services |
| ConcurrentHashMap | Manages shared grade, request and subscription data |
| ExecutorService | Handles asynchronous notification tasks |
| UUID | Generates unique request identifiers |

**Requirements:** Java Development Kit (JDK 8 or later).

## 4. System Architecture

The system follows a client-server architecture.

```text
             KYU CAMPUS GRADE MANAGEMENT SYSTEM

                    +-------------------+
                    |    RMI SERVER     |
                    |                   |
                    |  GradeServiceImpl |
                    |                   |
                    |  - Store marks    |
                    |  - Publish marks  |
                    |  - Manage users   |
                    |  - Send alerts    |
                    +---------+---------+
                              |
                    Java RMI Communication
                              |
               +--------------+--------------+
               |                             |
      +--------v---------+          +--------v---------+
      | LECTURER CLIENT  |          |  STUDENT CLIENT  |
      |                  |          |                  |
      | Submit marks     |          | Retrieve marks   |
      | Publish marks    |          | Subscribe        |
      |                  |          | Receive alerts   |
      +------------------+          +------------------+
```

### How the System Works

1. The server starts and creates an RMI registry.
2. The grade management service is registered under the name `KYUCampusGrade`.
3. A lecturer connects to the server and submits a student's mark.
4. The server validates and stores the mark.
5. The lecturer publishes marks for the relevant unit.
6. The server identifies students with active subscriptions.
7. Notifications are sent asynchronously to subscribed students.
8. Students can retrieve their marks and unsubscribe from notifications.

## 5. Project Structure

```text
CSthreads/
│
├── README.md
├── TEAM.md
│
└── src/
    ├── clients/
    │   ├── LecturerClient.java
    │   ├── StudentClient.java
    │   └── StudentCallback.java
    │
    ├── interfaces/
    │   ├── GradeService.java
    │   └── StudentListener.java
    │
    └── server/
        ├── Server.java
        ├── GradeServiceImpl.java
        └── FailureLogger.java
```

### Main Components

| File | Responsibility |
|---|---|
| `Server.java` | Starts the RMI registry and registers the grade service. |
| `GradeServiceImpl.java` | Implements grade submission, retrieval, publication and subscription operations. |
| `GradeService.java` | Defines the remote methods available to clients. |
| `StudentListener.java` | Defines the callback method used for student notifications. |
| `LecturerClient.java` | Handles lecturer interactions with the server. |
| `StudentClient.java` | Handles student interactions with the server. |
| `StudentCallback.java` | Receives mark publication notifications from the server. |
| `FailureLogger.java` | Records failures in a log file. |

## 6. Installation and Setup

### Prerequisites

Before running the project, ensure that you have:

- Java Development Kit (JDK) 8 or later installed.
- A terminal or command prompt.
- Git installed (if cloning the repository).

Verify your Java installation:

```bash
java -version
javac -version
```

### Step 1: Clone the Repository

```bash
git clone https://github.com/Ndiravic/CSthreads.git
```

Navigate into the project directory:

```bash
cd CSthreads
```

### Step 2: Compile the Source Files

Create an output directory and compile all Java source files:

```bash
mkdir out
javac -d out src/interfaces/*.java src/server/*.java src/clients/*.java
```

The compiled classes will be placed in the `out` directory.

## 7. Running the Application

The server must be running before either client can connect.

### Step 1: Start the Server

Open a terminal in the project directory and execute:

```bash
java -cp out server.Server
```

The server starts using port `1099` by default.

Expected output:

```text
KYUCampusGrade Server is running...
Registry port: 1099
Waiting for clients...
```

### Step 2: Start the Lecturer Client

Open another terminal and execute:

```bash
java -cp out clients.LecturerClient
```

The lecturer will be prompted to enter:

- Student ID
- Unit Code
- Student Mark

After entering the information, the lecturer submits the mark and publishes marks for the specified unit.

### Step 3: Start the Student Client

Open another terminal and execute:

```bash
java -cp out clients.StudentClient
```

The student will be prompted to enter:

- Student ID
- Unit Code

The system retrieves the student's mark. If no mark exists, the system displays an appropriate message.

The student is then subscribed to mark publication notifications for five minutes.

To unsubscribe and exit, press ENTER.

### Connecting to a Different Server

Both clients accept an optional server hostname and port.

For example:

```bash
java -cp out clients.StudentClient localhost 1099
```

For another server, replace `localhost` with its hostname or IP address. Network connectivity and Java RMI configuration must also permit the remote connection.

## 8. Distributed Systems Concepts Demonstrated

This project demonstrates several important distributed systems concepts:

**1. Remote Procedure Call (RPC)**

Java RMI allows clients to invoke methods hosted on a remote server. The clients do not need to implement the server's internal operations.

**2. Client-Server Architecture**

The server provides centralized grade management services, while lecturers and students interact with those services through separate client applications.

**3. Remote Callbacks**

The `StudentListener` interface enables the server to call a method on a student client when marks are published.

**4. Concurrency**

`ConcurrentHashMap` supports concurrent access to shared data, while `ExecutorService` allows notifications to be processed by multiple threads.

**5. Fault Handling**

The system handles remote communication failures and removes unreachable subscribers. It also records certain failures in a log file.

**6. Idempotency**

Unique request IDs help prevent duplicate mark submissions when the same request is retried.

**7. Lease-Based Subscriptions**

Subscriptions have an expiry time, allowing the server to remove subscriptions that are no longer active.

## 9. Limitations

The current implementation has some limitations:

- Grade records are stored in memory and are lost when the server stops.
- The system does not currently implement user authentication or role-based access control.
- Students and lecturers interact through a command-line interface.
- Subscription management is based on student IDs, allowing one active subscription per student.
- Mark publication notifications inform students that marks are available; students must retrieve their marks separately.
- The system requires the server to be running for clients to access its services.

These limitations provide opportunities for future improvements.


## 10. Development Team

The project was developed by:

- Victor Ndira
- Moses Mwangi
- Farzan Lunalo
- Felista Mungai
- Penina Karinguri

## 11. License

No license has currently been specified for this project. Please contact the project maintainers regarding permission to use, modify or distribute the source code.

---

**Repository:** [Ndiravic/CSthreads](https://github.com/Ndiravic/CSthreads)

**Project:** KYU Campus Grade Management System

**Programming Language:** Java

**Communication Technology:** Java RMI