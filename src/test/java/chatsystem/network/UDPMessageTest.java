package chatsystem.network;

import chatsystem.contacts.Contact;
import org.junit.Test ;
import static org.junit.Assert.*;

/**
 * Unit tests for the {@link UDPMessage} class.
 * <p>
 * Verifies that raw strings received from the network are correctly parsed into
 * message types (Login, Change Nickname, Quit) and that payloads are extracted correctly.
 */
public class UDPMessageTest {

    /**
     * Verifies the parsing of a standard Discovery/Login message (Type 3).
     * <p>
     * Any message that does not start with a specific protocol prefix (#QUIT#, #CHANGE#)
     * should be interpreted as a simple nickname broadcast (Type 3).
     */
    @Test
    public void discoveryMessageTest() {
        System.out.println("--- Starting discoveryMessageTest ---");

        // Initiating contents of the message and verification variables.
        String content = "Alice";
        String senderIp = "192.168.1.14";

        // Create UDPMessage, default type should be 0 before analysis of message.
        UDPMessage message = new UDPMessage(content, senderIp);
        assertEquals("Default message type should be 0", 0, message.getMessageType());

        //Analyse content of the message to update message type.
        message.analyzeMessageContent();

        // 3. Verification
        assertEquals("Message type should be 3 (Discovery/Login) for standard strings",
                3, message.getMessageType());

        assertEquals("Content should remain unchanged", content, message.getContent());
        assertEquals("Sender IP should be preserved", senderIp, message.getSenderAddress());

        // Verify the Contact object generation.
        Contact generatedContact = message.getContact();
        assertEquals("Alice", generatedContact.getNickname());
        assertEquals(senderIp, generatedContact.getIpAddress());
    }

    /**
     * Verifies the parsing of a Nickname Change message (Type 2).
     * <p>
     * Input format must be "#CHANGE#NewNickname".
     * After analysis, the type should be 2, and the content should be stripped of the prefix.
     */
    @Test
    public void changeNicknameMessageTest() {
        System.out.println("--- Starting testChangeNicknameMessage ---");

        // The protocol requires the prefix #CHANGE#.
        String content = "#CHANGE#Bob";
        String senderIp = "192.168.1.15";

        UDPMessage message = new UDPMessage(content, senderIp);
        assertEquals(0, message.getMessageType());
        message.analyzeMessageContent();

        // Verify Type.
        assertEquals("Message starting with #CHANGE# should be type 2",
                2, message.getMessageType());

        // Verify Payload Extraction.
        // In UDPMessage class, analyzeMessageContent updates 'this.content' using getPayload() to remove the prefix.
        assertEquals("The content should be updated to remove the prefix",
                "Bob", message.getContent());

        // Verify that Contact generation uses the cleaned nickname.
        assertEquals("Contact nickname should be the cleaned payload",
                "Bob", message.getContact().getNickname());
    }

    /**
     * Verifies the parsing of a Quit message (Type 1).
     * <p>
     * Input format must start with "#QUIT#".
     */
    @Test
    public void quitMessageTest() {
        System.out.println("--- Starting quitMessageTest ---");

        // The protocol requires the prefix #QUIT#.
        String content = "#QUIT#";
        String senderIp = "192.168.1.16";

        UDPMessage message = new UDPMessage(content, senderIp);
        assertEquals(0, message.getMessageType());
        message.analyzeMessageContent();

        assertEquals("Message starting with #QUIT# should be type 1",
                1, message.getMessageType());

        // Method getPayload() should return the empty string or stripped content.
        String payload = message.getPayload();
        assertEquals("Payload should be empty or stripped for simple quit message",
                "", payload);
    }

    /**
     * Verifies equality logic for UDPMessage.
     * Two messages are equal if they have the same content and same sender IP.
     */
    @Test
    public void equalityTest() {
        System.out.println("--- Starting equalityTest ---");

        UDPMessage m1 = new UDPMessage("Hello", "1.1.1.1");
        UDPMessage m2 = new UDPMessage("Hello", "1.1.1.1");
        UDPMessage m3 = new UDPMessage("Bye", "1.1.1.1");
        UDPMessage m4 = new UDPMessage("Hello", "2.2.2.2");

        assertEquals("Same content and IP messages should be equal", m1, m2);
        assertNotEquals("Different content messages should not be equal", m1, m3);
        assertNotEquals("Different IP messages should not be equal", m1, m4);
    }
}