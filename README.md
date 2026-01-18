# ChatSystem

**Chatsystem** is a decentralized chat application built in Java. It allows users on the same local network to communicate within chatting sessions without a central server.

It handles user discovery via UDP broadcasting, manages active chatting sessions via TCP and stores conversation history using an SQLite database.

Javadoc for this project can be found at :
https://insa-4ir-chatsystem.github.io/chatsystem-2526-b2-alix-grenier/

## Table of Contents
1. [Overview](#overview)
2. [Features](#features)
3. [Architecture](#architecture)
4. [How it Works](#how-it-works)
5. [Installation and Usage](#installation-and-usage)
6. [Testing](#testing)
7. [Authors](#authors)

## Overview

ChatSystem has evolved from a console-based prototype only handling contact discovery to a complete GUI application using **Java Swing**.
It implements the **MVC (Model-View-Controller)** pattern to separate network logic, data management, and the user interface.

Each running instance of the ChatSystem acts as a peer in a P2P app:
* **Discovery:** Broadcasts presence to other users on the network and manages a dynamic list of connected users.
* **Messaging:** Establishes TCP connections for private conversations between peers.
* **Persistence:** Stores chat history and known contacts locally in an SQLite database.

As users are identified by their unique IP address and chat history is stored locally, it is assumed that users always work on the same machine.

## Features
* **User Identification:** Unique nickname verification upon login via UDP broadcast, users are identified by unique IP address.
* **Dynamic Discovery:** Automatically detects new users, disconnections, and nickname changes.
* **Private Messaging:** Reliable one-on-one chat using TCP sockets and separate threads.
* **Chat History:** Automatic saving and loading of messages using a local SQLite database.
* **Contact Management:** Visual distinction between "online" and "offline" users.
* **Graphical Interface:** User-friendly Swing GUI (login, contact list, chat window).
* **Concurrency:** Multi-threaded architecture to handle UI, network listener, and active sessions simultaneously.

## Architecture
The project is structured around the Model-View-Controller (MVC) pattern:
Roles are separated in different packages to ensure low-coupling throughout the application. The class DatabaseManager, found in a separate package is also part of the Model.
* Package contacts implements the Model which describes the business logic of the application and handles data. 
* Package ui implements the view. It focuses on displaying the app, retrieves variables and data to work out how to display them.
* Package controller manages the exchanges with the user and acts as an intermediary between the model and the view. It asks the Model to perform actions on the data and adapts it for the View to display.
* Package network is the network layer of the app. It handles UDP and TCP exchanges. It acts as a service driven by the controller via observers.

```text
src/
  main/
    java/chatsystem/
        Main.java                   -> Application entry point (launches UI)
        
        contacts/           # Model
            Contact.java                -> Represents a user (IP, nickname, status)
            ContactList.java            -> Singleton managing the list of active users (observer pattern to notify observers of changes)
            NicknameAlreadyExists.java  -> Custom exception for collision handling on online nicknames
            
        controller/         # Controller
            ControllerConnection.java   -> Handles login logic and events
            ControllerMenu.java         -> Manages the main contact list and user interactions
            ControllerChat.java         -> Manages active chat sessions and message history
            UDPServerController.java    -> Handles incoming UDP network events (login/logout)
            BroadcastWorker.java        -> Background SwingWorker for nickname validation
            
        network/            # Network Layer
            UDPClient.java / UDPServer.java -> Low-level UDP broadcasting & listening
            TCPClient.java / TCPServer.java -> Low-level TCP connection management
            MessagingSession.java           -> Thread handling a specific chat conversation
            UDPMessage.java                 -> Protocol parser (#QUIT#, #CHANGE#, etc.)
            NetworkUtils.java               -> Static helpers for local IP address detection
            MessageListener.java            -> Interface for TCP message callbacks
            ServerListener.java             -> Interface for TCP connection callbacks
            
        ui/                 # View (Swing)
            ViewManager.java            -> Static manager handling the main JFrame and view switching
            ViewConnection.java         -> Login screen (JPanel)
            ViewMenu.java               -> Main dashboard / Contact list (JPanel)
            ViewChat.java               -> Chat window (JFrame)
            AvatarGenerator.java          -> Generates avatars based on nicknames
            
        util/               # Utilities
            database/DatabaseManager.java -> SQLite singleton for persistence of data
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
4.  If unique (no negative response received), the user logs in. If taken, an error is displayed.

### 2. Main Menu & Discovery (UDP)
* The application listens on **UDP Port 1652** for broadcasts from other users.
* **Protocol Handling:**
    * `#LOGIN`: A new user is detected and added to the `ContactList`.
    * `#CHANGE#`: Updates an existing contact's nickname.
    * `#QUIT#`: Marks the contact as offline.
* **Persistence:** All discovered contacts are automatically saved to `chatsystem.db` via the `DatabaseManager`.

### 3. Chat Session (TCP)
* Double-clicking a contact initiates a **TCP connection**.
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
