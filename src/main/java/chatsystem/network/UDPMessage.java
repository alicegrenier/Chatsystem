package chatsystem.network;

import chatsystem.contacts.Contact;
import java.util.Objects;

/**
 * Represents a parsed UDP datagram received from the network.
 * <p>
 * This class encapsulates the raw message content and the sender's IP.
 * It also includes logic to analyze the content string to determine the type of system event
 * (e.g., user login, disconnection, or nickname change).
 */
public class UDPMessage {

    /** The content of the message (may include protocol prefixes like #QUIT#). */
    public String content ;

    /** The IP address of the sender. */
    public final String senderAddress ;

    /**
     * Internal code representing the message intent.
     * 0: Default/Undefined
     * 1: User quitting (#QUIT#)
     * 2: Nickname change (#CHANGE#)
     * 3: User login/Discovery (Standard nickname broadcast)
     */
    private int messageType;

    /**
     * Constructs a raw UDP message object.
     *
     * @param content       The raw text received.
     * @param senderAddress The IP address of the sender.
     */
    public UDPMessage(String content, String senderAddress) {
        this.content = content ;
        this.senderAddress = senderAddress ;
        this.messageType = 0 ; // Default initialized to 0.
    }

    /**
     * Gets the current content string.
     *
     * @return The message content.
     */
    public String getContent() {
        return this.content ;
    }

    /**
     * Gets the IP address of the sender.
     *
     * @return The sender's IP string.
     */
    public String getSenderAddress() {
        return this.senderAddress ;
    }

    /**
     * Gets the detected message type code.
     *
     * @return The integer type code (1=Quit, 2=Change, 3=Login).
     */
    public int getMessageType() {
        return this.messageType ;
    }

    /**
     * Parses the raw content string to determine the message type.
     * Updates the {@code messageType} field based on protocol prefixes.
     */
    public void analyzeMessageContent() {
        // Check for specific protocol flags at the start of the message.
        if  (this.content.startsWith("#QUIT#")){
            this.messageType = 1 ;
        } else if (this.content.startsWith("#CHANGE#")) {
            this.messageType = 2 ;
            // Update content to remove the prefix immediately for easier processing later.
            this.content = this.getPayload() ;
        } else {
            // No prefix implies a standard presence broadcast (Login/Discovery).
            this.messageType = 3 ;
        }
    }

    /**
     * Extracts the actual data payload by stripping protocol headers.
     *
     * @return The cleaned string (e.g., the nickname without "#CHANGE#").
     */
    public String getPayload() {
        if (this.messageType == 2 && this.content.startsWith("#CHANGE#")) {
            // Remove the 8-character prefix "#CHANGE#".
            return this.content.substring(8) ;
        } else if (this.messageType == 1 && this.content.startsWith("#QUIT#")) {
            // Remove the 6-character prefix "#QUIT#".
            return this.content.substring(6) ;
        }
        return this.content ;
    }

    /**
     * Creates a Contact object representing the sender of this message.
     *
     * @return A new Contact instance using the message content as the nickname.
     */
    public Contact getContact() {
        return new Contact(this.content, this.senderAddress) ;
    }

    /**
     * Returns a string representation of the UDP message.
     *
     * @return A formatted string with content and sender.
     */
    @Override
    public String toString() {
        return "UDP Message : " + "content=" + content + ", senderAddress=" + senderAddress;
    }

    /**
     * Checks equality based on content and sender address.
     *
     * @param o The object to compare.
     * @return true if both content and sender match.
     */
    @Override
    public boolean equals(Object o) {
        if (o instanceof UDPMessage) {
            UDPMessage other = (UDPMessage) o;
            return this.content.equals(other.content) && this.senderAddress.equals(other.senderAddress);
        } else {
            return false ;
        }
    }

    /**
     * Generates a hash code for the message.
     *
     * @return The hash code generated.
     */
    @Override
    public int hashCode() {
        return Objects.hash(this.content, this.senderAddress);
    }
}
