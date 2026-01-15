package chatsystem.contacts;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for the {@link Contact} class.
 * <p>
 * This class verifies the behavior of Contact objects, including:
 * <ul>
 * <li>Initialization and data cleaning (IP formatting)</li>
 * <li>Equality logic based strictly on IP addresses</li>
 * <li>HashCode consistency</li>
 * <li>String representation</li>
 * <li>State mutation via setters</li>
 * </ul>
 */
public class ContactTest {

    /**
     * Verifies that the constructor correctly initializes fields and cleans IP address from leading slashes.
     * <p>
     * Specifically checks:
     * 1. Arguments are correctly assigned.
     * 2. The default online status is set to true.
     * 3. IP addresses starting with a slash (e.g., from InetAddress.toString()) are cleaned.
     */
    @Test
    public void constructorAndGettersTest() {
        System.out.println("--- Starting constructorAndGettersTest ---");

        // Case 1: Standard IP.
        String nickname = "Alice";
        String ip = "192.168.0.67";
        Contact contact1 = new Contact(nickname, ip);

        assertEquals("Pseudonym should be equal to the argument", nickname, contact1.getNickname());
        assertEquals("IP should be equal to the argument", ip, contact1.getIpAddress());
        assertTrue("New contact should be online by default", contact1.isOnline());

        // Case 2: IP starting with "/" (InetAddress format).
        Contact contact2 = new Contact("Bob", "/192.168.0.68");
        assertEquals("Leading slash should be removed from IP", "192.168.0.68", contact2.getIpAddress());
    }

    /**
     * Verifies the equality contract of Contact objects.
     * <p>
     * <b>Critical Logic:</b> Two contacts are considered equal if and only if
     * they verify the same unique identifier (IP Address).
     * The nickname is not part of the equality check.
     */
    @Test
    public void equalsTest() {
        System.out.println("--- Starting equalsTest ---");
        Contact c1 = new Contact("Bob", "10.0.0.1");
        Contact c2 = new Contact("Bob", "10.0.0.1"); // Same data as c1.
        Contact c3 = new Contact("Charlie", "10.0.0.1"); // Different nickname, same IP.
        Contact c4 = new Contact("Bob", "10.0.0.2"); // Different IP.

        // Reflexivity check.
        assertEquals("An object should be equal to itself", c1, c1);

        // Value check.
        assertEquals("Two contacts with exact same information should be equal", c1, c2);
        assertEquals("Two contacts with exact same information should be equal", c2, c1);

        // Nickname is ignored for equality
        assertEquals("Contact with same ip but different nicknames should be considered equal (same user)", c1, c3);

        // Ip difference check.
        assertNotEquals("Should be different if ip changes", c1, c4);

        // Null and Class checks.
        assertNotEquals("Should not be null", null, c1);
        assertNotEquals("Should not be a string", "Bob", c1);
    }

    /**
     * Verifies the hashCode contract.
     * <p>
     * If two objects are equal according to {@code equals(Object)},
     * they must verify the same integer hash code.
     */
    @Test
    public void hashCodeTest() {
        System.out.println("--- Starting hashCodeTest ---");
        Contact c1 = new Contact("Alice", "127.0.0.1");
        Contact c2 = new Contact("Charlie", "127.0.0.1"); // Same IP as c1.

        assertEquals(c1, c2);
        assertEquals("If equals is true, hashCode should be the same", c1.hashCode(), c2.hashCode());
    }

    /**
     * Verifies that {@code toString()} produces a readable string
     * containing key object information (nickname and IP).
     */
    @Test
    public void toStringTest() {
        System.out.println("--- Starting toStringTest ---");
        Contact c = new Contact("Alice", "12.34.56.78");
        String str = c.toString();

        assertNotNull("toString should not return null", str);
        assertTrue("toString should contain pseudonym", str.contains("Alice"));
        assertTrue("toString should contain IP", str.contains("12.34.56.78"));
    }

    /**
     * Verifies that setters correctly update the object's state
     * and apply necessary formatting rules (IP cleaning).
     */
    @Test
    public void settersTest() {
        Contact c = new Contact("OldName", "12.34.56.78");

        // Test Nickname Setter.
        c.setNickname("NewName");
        assertEquals("NewName", c.getNickname());

        // Test IP Setter (and ensure it cleans the IP too).
        c.setIpAddress("/1.1.1.1");
        assertEquals("Setter should clean the IP (remove slash)","1.1.1.1", c.getIpAddress());

        // Test online status.
        assertTrue("Should be online", c.isOnline());
        c.setOnline(false);
        assertFalse("Should be offline", c.isOnline());
        c.setOnline(true);
        assertTrue("Should be online", c.isOnline());
    }
}
