# Tech stack
To develop this project, we used varying technologies. First of all, as platform independance was also a requirement of the system, Java language appeared as the most-fitting language to use for this project. As a consequence, ChatSystem can run seamlessly on Linux or Windows. 

We also exploited Java's networking capabilities which simplify socket management. UDP (User Datagram Protocol) is used for contact discovery and disconnection messages. Even though it it provides no delivery garantee, it supports broadcasting allowing us to reach all machiens connected on the local network without knowing their IP addresses. In the meantime, TCP (Transmission Control Protocol) is used for establishing sessions between different users in the network to be able to exchange synchronous messages. TCP was, for private messaging the best-fitting choice because it guarantees reliability and packet ordering. Unlike UDP, TCP establishes a persistent connection that ensures no message is lost, duplicated, or arrived out of order, which is a requirement for a coherent text conversation in ChatSystem.

We selected SQLite for data persistence because it is serverless and stores data in a single local file. This matches our decentralized architecture and the requirements of the project, allowing every client to manage its own history autonomously without the overhead of installing and configuring a heavy database.

Java Swing (User Interface) Swing was chosen to implement the GUI as it is part of the standard Java library (no external dependencies required). Its mature Event Dispatch Thread (EDT) model provided a robust foundation for handling asynchronous updates triggered by our network threads. This has proven to be very useful for our network application: we can manage the heavy operations (TCP/UDP reception) in the background while updating the user interface smoothly and securely thanks to SwingUtilities.invokeLater. The use of Java 2D (AWT) allows to personalize the user experience. It allows to programmatically draw advanced graphic components, such as dynamically generated avatars and message bubbles with rounded corners, offering a more modern interface than a simple standard dialog box. Finally, the structure of the Swing components facilitates the implementation of the Model-View-Controller (MVC) design pattern. This allowed us to separate the business logic (the Network Controllers) from the GUI (the Swing Views), making the code more modular and easier to maintain.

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
## testing
The `chatsystem.TCPTest` class. While unit tests verify individual methods, we chose to add the TCPTest class that is an integration Test. It verifies that multiple components (client, server, sockets, threads) work together correctly in the real-time environment. These tests coordinate threads, manage complex system resources, and validate the integrity of TCP communication on the local loopback interface.

## Code structure
The implementation of the observer pattern in `MessagingSession` via its listener interface `MessageListener`
This piece of code demonstrates the separation of concerns: the network layer does not depend on the controllers or the GUI. `MessagingSession` simply notifies observers (who implement the interface `MessageListener` of events. This allows `ControllerChat` to properly react to those events.

The implementation of the Observer pattern in the ControllerMenu allows a dynamic and automatic update of the graphical interface. The contact list reacts in real time to network events (connections, disconnections) without strong coupling between the UDP network layer and the user interface.

The application ensures the fluidity of the user interface (UI) by deporting blocking operations. Using BroadcastWorker (based on SwingWorker) for network discovery prevents login window freezes, while the systematic use of SwingUtilities.invokeLater in controllers ensures that all graphics changes adhere to Swing’s Single Thread model.

The ViewManager class acts as a single point of entry for navigation. It efficiently manages the window life cycle (transition from Login to Menu) and maintains a register of open sessions, thus avoiding the opening of multiple windows for the same interlocutor.

The UDPServerController isolates the network protocol logic (processing QUIT, LOGIN, CHANGE messages) from the display. It acts as a filter that updates the data model (ContactList and DatabaseManager) before the interface is notified, ensuring the integrity of the displayed data.

## Correctness
The upsert logic implemented in `DatabaseManager` for contact storage. To garantee data consistency and avoid duplicates, we implemented a method that checks if the contact (identifies by its IP address) is already stored in the database before inserting it. If it is, the contact's information is simply updated whereas if it is not present, the contact is inserted.

The strict message parsing validation in the UDPMessage class. The system validates the format of every incoming packet (checking for specific flags like #LOGIN#, #CHANGE# or #QUIT#) before processing it. This ensures Protocol Correctness: malformed or malicious packets are discarded early, preventing the application from entering an undefined or invalid state.

## Error handling
Use of a custom exception `NicknameAlreadyExists` during the login phase. instead of using predifined Java exception, we defined our own. The `BroadcastWorker`throws this specific error when a collision of nickname in the online contact list is detected. The controller catches the exception explicitely to trigger a specific UI behavior (warning the user that the nickname is currently used by someone else. 

## Thread safety
Thread-safety in the ContactList singleton. Since the application is multi-threaded (accesses to the contact list from multiple points of the program, to update it or to read it), simultaneous access could cause Race conditions. We used synchronized methods whenever required to ensure data integrity.

In addition, the application complies with Swing’s Single Thread Model rule. Controllers use SwingUtilities.invokeLater(...) to switch the execution of graphical updates (such as displaying a new message or contact) to the Event Dispatch Thread (EDT). This avoids race conditions and interface freezes when events occur from network threads (TCP/UDP).conditions and UI freezing or artifacts.

Moreover, long or blocking network operations are systematically deported in dedicated threads. The UDPServer runs in its own thread to listen in loop without blocking the application. Similarly, Start-Up Nick Validation uses a SwingWorker (BroadcastWorker) to handle the 2-second background timeout, ensuring that the login window remains responsive.
