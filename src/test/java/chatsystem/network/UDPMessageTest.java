package chatsystem.network;

import chatsystem.contacts.Contact;
import chatsystem.contacts.ContactList;
import chatsystem.contacts.NicknameAlreadyExists;
import org.junit.Test ;
import static org.junit.Assert.*;

/**
 * Tests for UDPMessage class.
 * Testing that the message is formed correctly and is analyzed as the right type of message
 * (Pseudonym message or changing pseudonym or quitting chatsystem)
 */
public class UDPMessageTest {

    //Instantiate a contact list to be able to recognize that the contact is changing nickname
    private final ContactList contactList = ContactList.getInstance();

    @Test
    public void testUDPMessageConstruction() {

        //Initiating contents of the message and verification variables
        String content = "Toto";
        int type = 3 ; //Message is a nickname (first connection of user)
        String senderIp = "192.168.1.14" ;
        Contact contact = new Contact(content, senderIp);

        //Create UDPMessage, the type must be default (0)
        UDPMessage message = new UDPMessage(content, senderIp) ;
        assertEquals(0, message.getMessageType());

        //Analyse content of the message to update message type
        message.analyzeMessageContent();

        //Add contact to the contact list
        try {
            contactList.addContact(contact);
        } catch (NicknameAlreadyExists e) {
            throw new RuntimeException(e);
        }

        assertEquals(type, message.getMessageType());
        assertEquals(content, message.getContent());
        assertEquals(senderIp, message.getSenderAddress());
        assertEquals(content, message.getContact().getNickname());

        //Changing the nickname
        content = "Titi" ;
        type = 2 ; //Message is a change of nickname

        message = new UDPMessage(content, senderIp) ;
        assertEquals(0, message.getMessageType());

        message.analyzeMessageContent();
        contact =  new Contact(content, senderIp);

        assertEquals(type, message.getMessageType());
        assertEquals(content, message.getContent());
        assertEquals(senderIp, message.getSenderAddress());
        assertEquals(content, message.getContact().getNickname());

        try {
            contactList.addContact(contact);
        } catch (NicknameAlreadyExists e) {
            throw new RuntimeException(e);
        }

        //Exiting chatsystem message
        content = "EXIT-CHATSYSTEM" ;
        type = 1 ; //Type is exiting chatsystem app

        message = new UDPMessage(content, senderIp) ;
        assertEquals(0, message.getMessageType());

        message.analyzeMessageContent();

        assertEquals(type, message.getMessageType());
        assertEquals(content, message.getContent());
        assertEquals(senderIp, message.getSenderAddress());
    }
}
