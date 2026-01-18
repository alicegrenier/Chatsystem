# Tech stack
To develop this project, we used varying technologies. First of all, as platform independance was also a requirement of the system, Java language appeared as the most-fitting language to use for this project. As a consequence, ChatSystem can run seamlessly on Linux or Windows. 

We also exploited Java's networking capabilities which simplify socket management. UDP (User Datagram Protocol) is used for contact discovery and disconnection messages. Even though it it provides no delivery garantee, it supports broadcasting allowing us to reach all machiens connected on the local network without knowing their IP addresses. In the meantime, TCP (Transmission Control Protocol) is used for establishing sessions between different users in the network to be able to exchange synchronous messages. TCP was, for private messaging the best-fitting choice because it guarantees reliability and packet ordering. Unlike UDP, TCP establishes a persistent connection that ensures no message is lost, duplicated, or arrived out of order, which is a requirement for a coherent text conversation in ChatSystem.

We selected SQLite for data persistence because it is serverless and stores data in a single local file. This matches our decentralized architecture and the requirements of the project, allowing every client to manage its own history autonomously without the overhead of installing and configuring a heavy database.

[TO-DO] Java Swing (User Interface) Swing was chosen to implement the GUI as it is part of the standard Java library (no external dependencies required). Although it is considered a legacy technology compared to JavaFX, its mature Event Dispatch Thread (EDT) model provided a robust foundation for handling asynchronous updates triggered by our network threads.

JUnit 4 was used for testing, it was essential for implementing our automated test suite, allowing us to validate isolated classes, logic and complex integration scenarios. Its lifecycle methods (@Before, @After) were critical for managing the state of the singletons and cleaning up the database between tests.

# Testing policy
## Global testing strategy
With testing for the ChatSystem project, our main goal was to validate individual, isolated components before validating their interactions in the system. Given the nature of the project (network layer, concurrent threads...), we also introduced integration tests including more complex scenarios. The tests are automated using JUnit 4 and Maven.

## Unit testing
The first layer of testing focused on testing Model classes which are critical as they implement the business logic and handle data. They also are independent of external factors such as the network. The tests are designed to cover all methods implemented and verify the logic associated.

## Integration testing
Some integration tests for the UDPServerController oallowed us to validate interactions between the controllers, the network layer and the database. As these tests don't verify isolated objects, they presented major challenges such as handling global state and avoiding dependency between tests. As our application relies heavily on two singleton classes (ContactList and DatabaseManager), a standard test execution would have caused data pollution (tests affecting each other). As a solution, we implemented a teardown method in each and every testing class to start with a brand-new environment. We used Java Reflection to force-reset the private static instances of our singletons to null.

However, other controller classes were not tested using Junit tests as they are tightly coupled to the GUI. In order to test these we would have needed to simulate mouse clicks or use complex frameworks.

## Network Simulation
Validating correct delivery of TCP and UDP messages through the application was fairly critical. To test the networking layer (TCP sessions and UDP broadcasts) without needing multiple physical machines, we used the localhost loopback interface. We simulated senders and receivers in separate threads within the same JUnit test.
This allowed us to verify the full lifecycle of a chat session: connection establishment, message exchange and disconnection.

## System & Manual Testing (GUI Testing)
Finally, because the User Interface is tightly coupled with user experience, we performed manual validation for the GUI.
We ran multiple instances of the application on the different machines to visualy validate the display of the application components. For example, we validated the transition of a user from the online contact list to the offline contact list when it disconnects.

# Highlights

- testing: the `chatsystem.TCPTest` class.
- code structure -> the implementation of the observer pattern in `MessagingSession` via its listener interface `MessageListener`
This piece of code demonstrates the separation of concerns: the network layer does not depend on the controllers or the GUI. `MessagingSession` simply notifies observers (who implement the interface `MessageListener` of events. This allows `ControllerChat` to properly react to those events.
[TO DO] autre exemple
- correctness -> synchronized access of contact list
- error handling -> ...
- thread safety
