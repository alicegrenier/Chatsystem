# ChatSystem

**Chatsystem** is a decentralized chat application built in Java. It allows users on the same local network to communicate withing chatting sessions without a central server.

It handles user discovery via UDP broadcasting, manages active chatting sessions via TCP and stores conversation history using an SQLite database.

## Table of Contents
1. [Overview](#overview)
2. [Features](#features)
3. [Architecture](#architecture)
4. [How it Works](#how-it-works)
5. [Installation and Usage](#installation-and-usage)
6. [Testing](#testing)
7. [Authors](#authors)

## Overview

ChatSystem has evolved from a console-based prototype to a complete GUI application using **Java Swing**.
It implements the **MVC (Model-View-Controller)** pattern to separate network logic, data management, and the user interface.

Each running instance of the ChatSystem acts as a peer in a P2P app:
* **Discovery:** Broadcasts presence to other users on the network and manages a dynamic list of connected users.
* **Messaging:** Establishes TCP connections for private conversations between peers.
* **Persistence:** Stores chat history and known contacts locally.

## Features
* **User Identification:** Unique nickname verification upon login via UDP broadcast.
* **Dynamic Discovery:** Automatically detects new users, disconnections, and nickname changes.
* **Private Messaging:** Reliable one-on-one chat using TCP sockets.
* **Chat History:** Automatic saving and loading of messages using a local SQLite database.
* **Contact Management:** Visual distinction between "Online" and "Offline" users.
* **Graphical Interface:** User-friendly Swing GUI (Login, Contact List, Chat Window).
* **Concurrency:** Multi-threaded architecture to handle UI, Network Listener, and Active Sessions simultaneously.

## Architecture
The project is structured around the Model-View-Controller (MVC) pattern:

```text
src/
  main/
    java/chatsystem/
        Main.java                   -> Application entry point (launches UI)
        
        contacts/           # Model
            Contact.java                -> Represents a user (IP, Nickname, Status)
            ContactList.java            -> Singleton managing the list of active users (Observer Pattern)
            NicknameAlreadyExists.java  -> Custom exception for collision handling
            
        controller/         # Controller
            ControllerConnection.java   -> Handles Login logic and events
            ControllerMenu.java         -> Manages the main contact list and user interactions
            ControllerChat.java         -> Manages active chat sessions and message history
            UDPServerController.java    -> Handles incoming UDP network events (Login/Logout)
            BroadcastWorker.java        -> Background SwingWorker for nickname validation
            
        network/            # Network Layer
            UDPClient.java / UDPServer.java -> Low-level UDP Broadcasting & Listening
            TCPClient.java / TCPServer.java -> Low-level TCP Connection management
            MessagingSession.java           -> Thread handling a specific chat conversation
            UDPMessage.java                 -> Protocol parser (#QUIT#, #CHANGE#, etc.)
            NetworkUtils.java               -> Static helpers for local IP detection
            MessageListener.java            -> Interface for TCP message callbacks
            ServerListener.java             -> Interface for TCP connection callbacks
            
        ui/                 # View (Swing)
            ViewManager.java            -> Static manager handling the main JFrame and view switching
            ViewConnection.java         -> Login Screen (JPanel)
            ViewMenu.java               -> Main Dashboard / Contact List (JPanel)
            ViewChat.java               -> Chat Window (JFrame)
            AvatarGenerator.java          -> Generates deterministic avatars based on nicknames
            
        util/               # Utilities
            database/DatabaseManager.java -> SQLite Singleton for persistence
            dto/ResultValidation.java     -> Data Transfer Object for login validation state
  test/
    java/chatsystem/
        contacts/ContactTest.java
        contacts/ContactListTest.java
        network/UDPNetworkTest.java
        network/TCPTest.java
        network/UDPMessageTest.java
        controller/UDPServerControllerTest.java
        util/database/DatabaseManagerTest.java
```

## How it works

### 1. Connection Phase
1.  The user opens the app and enters a nickname.
2.  The application initiates a **BroadcastWorker** background task.
3.  It broadcasts the nickname via UDP (Port 1652) to check availability.
4.  If unique (no response received), the user logs in. If taken, an error is displayed.

### 2. Main Menu & Discovery (UDP)
* The application listens on **UDP Port 1652** for broadcasts from other users.
* **Protocol Handling:**
    * `#LOGIN`: A new user is detected and added to the `ContactList`.
    * `#CHANGE#`: Updates an existing contact's nickname.
    * `#QUIT#`: Marks the contact as offline.
* **Persistence:** All discovered contacts are automatically saved to `chatsystem.db` via the `DatabaseManager`.

### 3. Chat Session (TCP)
* Double-clicking a contact initiates a **TCP connection** (also on Port 1652).
* A dedicated `MessagingSession` thread is created to handle bidirectional communication without blocking the UI.
* Messages are displayed in real-time and simultaneously inserted into the `Message` table in the SQLite database for history retrieval.

## Installation and usage

1. Clone the repository :
```bash
git clone https://github.com/insa-4ir-chatsystem/chatsystem-2526-b2-alix-grenier
```
2. Build the project
```bash
mvn compile
```
3. Run the application
```bash
mvn exec:java -Dexec.mainClass="chatsystem.Main" 

```

## Testing

The project includes a set of JUnit unit and integration tests covering business logic, network features, and persistence with database.

### Run all tests
```bash
mvn compile
mvn test
```

### Test coverage :
* Unit Tests:
  * `ContactTest`: Logic, IP cleaning (removing leading slashes) and equality.
  * `ContactListTest`: Singleton behavior, adding/removing users, Observer pattern on the contact list.
  * `UDPMessageTest`: Parsing of protocol flags (#QUIT#, #CHANGE#).
* Integration Tests:
  * `TCPTest`: Full messaging session lifecycle (Connection, Message exchange, Disconnection, Concurrency). 
  * `UDPNetworkTest`: Broadcast and Unicast transmission validation.
  * `DatabaseManagerTest`: Message history retrieval and upsert logic on contacts.
  * `UDPServerControllerTest`: Business logic for incoming UDP packets.

## Authors
**Alice GRENIER** : grenie@insa-toulouse.fr
**Claire ALIX** : cali@insa-toulouse.fr
