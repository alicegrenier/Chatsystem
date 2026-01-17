# Tech stack
- tech stack: motivation for using each of the technologies that appear in the 
- project (TCP/UDP, mysql, swing, ...). Even if you feel you didn't have the choice,
- you should present reasonable reasons why you need it and why this technology is 
- pertinent (you may also criticize it). Two/three sentences by technology. Assume 
- the reader knows it.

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

- testing: the `chatsystem.TCPTest` class 
- code structure -> the `MessagingSession` and its listener `MessageListener`
- correctness -> synchronized access of contact list
- error handling -> ...
- thread safety
