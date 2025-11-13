**Please go to ChatSystem repository to get the full project as described below.**

# ChatSystem

Provides a software library to handle the discovery of contacts in the local network with the following features :
* Upon connection, discover connected users in the local network
* Once up and running, detect new users
* Maintain a contact list with the *IP address* and *nickname* of each connected user

## Table of contents

* Overview
* Features 
* Architecture
* How it works
* Installation and usage
* Testing
* Authors

## Overview

ChatSystem is a simple console-based Java application built with **Maven**.
It allows users connected to the same LAN of Wi-Fi network to choose a personal nickname, change it, and access the list of all connected users, with, for each of them, their own IP addresse and nickname, **without a central server**.

Each running instance acts as both:
* A **client**, broadcasting its nickname to the network, and
* A **server**, listening for incoming messages (nicknames) from others

## Features

* Sends and receives messages via UDP broadcast (port 1652)
* Automatically detects available broadcast addresses
* Runs client and server simultaneously in separate threads
* Unit tests on the contact list features
* Graceful shutdown using the **end** keyword
* Simple, lightweight, and dependency-free

## Architecture

    .gitignore
    metadata.yml
    pom.xml
    README.md
    src/
      main/
        java/org.example/
            Main.java -> Application entry point
            BroadcastingClient.java -> Handles UDP message broadcasting
            BroadcastingServer.java -> Listens for incoming UDP messages and manages contact list
            ContactList.java -> Features contact list and its associated methods
            Contact.java -> Features contact object and its associated methods
      test/
        java/
            ContactListTest.kava -> Handles unit tests on the contact list

## How it works
* The server starts and listens on UDP port 1652.
* The client asks the user for a nickname.
* The nickname is sent to **all broadcast addresses** available on the system
* Every running instance receives the nickname and either :
  * Adds it to the contact list (if it is not already in it)
  * If the user's IP address is already in the list under a different nickname, changes its nickname for the new one
  * If the user's Ip address is already in the list with the same nickname, does nothing
* If the user prompts "end", the system closes both server and client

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
java -cp target/classes org.example.Main
```

## Testing
### Run all tests
```bash
mvn compile
mvn test
```
### Tests include :
* Adding a first contact to the contact list
* Adding a second contact to the contact list
* Checking the unicity, and therefore the change of nickname for one user
* adding multiple contacts simultaneously

## Authors
**Alice GRENIER** : grenie@insa-toulouse.fr
**Claire ALIX** : cali@insa-tooulouse.fr
