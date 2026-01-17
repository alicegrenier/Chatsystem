- tech stack: motivation for using each of the technologies that appear in the 
- project (TCP/UDP, mysql, swing, ...). Even if you feel you didn't have the choice,
- you should present reasonable reasons why you need it and why this technology is 
- pertinent (you may also criticize it). Two/three sentences by technology. Assume 
- the reader knows it.
- testing policy: present what has been done to test your project. Please do not 
- list your unit tests. Rather say you how approached testing your project 
- (unit tests being hopefully a part of the process).
- highlights (optional): list of a few parts of the code that you want us to look 
- at to assess your abilities


# Tech stack

# Testing policy
For the ChatSystem project, unit testing mainly applied to the Model classes which are critical as they implement the business logic and handle data.
The tests are designed to cover all methods implemented and verify the logic associated.
When testing Singleton classes (ContactList and DatabaseManager), the main trouble was resetting the singleton in between tests to avoid dependency.
Integration testing has also been done for the network layer as ensuring that the messages are correctly delivered is critical to the app.
Finally, UDPServerController also benefited from extensive integration tests to validate the protocol logic. Those are not unit tests as they test coupled components and not isolated objects. These tests verify that the controller for UDP messages correctly communicates with the app's memory.
However, the other controller classes were not tested using Junit tests as they are tightly coupled to the GUI. In order to test these we would need to simulate mouse clicks or use complex frameworks.




# Highlights



Example:
- testing -> the `chatsystem.DatabaseTest` class
- code structure -> the ContactList class and its observer pattern
- correctness -> synchronized access of contact list
- error handling -> ...
  ...