package chatsystem.contacts;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContactTest {

    /**
     * Test that the constructor assigns the values
     */
    @Test
    public void constructorAndGettersTest() {
        System.out.println("--- Starting constructorAndGettersTest ---");
        String nickname = "Alice";
        String ip = "192.168.0.67";

        Contact contact = new Contact(nickname, ip);

        assertEquals("Pseudonym should be equal to the argument given to the constructor", nickname, contact.getNickname());
        assertEquals("IP should be equal to the argument given to the constructor", ip, contact.getIpAddress());
    }

    /**
     * Tests equality between two different objects but having the same values
     */
    @Test
    public void equalsTest() {
        System.out.println("--- Starting equalsTest ---");
        Contact c1 = new Contact("Bob", "10.0.0.1");
        Contact c2 = new Contact("Bob", "10.0.0.1"); // Same data as c1
        Contact c3 = new Contact("Charlie", "10.0.0.1"); // Different pseudonym
        Contact c4 = new Contact("Bob", "10.0.0.2"); // Different IP

        assertEquals("An object should be equal to itself", c1, c1);

        assertEquals("Two contacts with same information should be equal", c1, c2);
        assertEquals("Two contacts with same information should be equal", c2, c1);

        assertNotEquals("Should be different if pseudonym changes", c1, c3);
        assertNotEquals("Should be different if ip changes", c1, c4);

        assertNotEquals("Should not be null", c1, null);
        assertNotEquals("Should not be a string", c1, "Bob");
    }

    /**
     * Testing hashcode
     * If two objects are equal they should have the same hashCode
     */
    @Test
    public void hashCodeTest() {
        System.out.println("--- Starting hashCodeTest ---");
        Contact c1 = new Contact("Alice", "127.0.0.1");
        Contact c2 = new Contact("Alice", "127.0.0.1");

        assertEquals(c1, c2);
        assertEquals("If equals is true, hashCode should be the same", c1.hashCode(), c2.hashCode());
    }

    /**
     * Testing toString() method.
     */
    @Test
    public void toStringTest() {
        System.out.println("--- Starting toStringTest ---");
        Contact c = new Contact("Alice", "12.34.56.78");
        String str = c.toString();

        assertNotNull(str);
        assertTrue("toString should contain pseudonym", str.contains("Alice"));
    }

    /**
     * Testing setters.
     */
    @Test
    public void settersTest() {
        Contact c = new Contact("OldName", "12.34.56.78");

        c.setNickname("NewName");
        assertEquals("NewName", c.getNickname());

        c.setIpAddress("1.1.1.1");
        assertEquals("1.1.1.1", c.getIpAddress());
    }
}
