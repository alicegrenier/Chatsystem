package chatsystem.contacts;

/**
 * Contact
 *
 * Represents a single contact (user) in the local network.
 * Each Contact object stores a nickname and an IP address that uniquely identify the user.
 *
 * This class is intentionally simple - it acts as a model object
 * for storing and retrieving user identity information.
 */
public class Contact {

    /** The nickname that identifies this contact */
    private String nickname ;

    /** unique identifier for the contact (IP address) */
    private String ipAddress ;

    /**
     * Constructs a new Contact with the given nickname and IP address.
     *
     * @param init_nickname the nickname assigned to this contact
     * @param init_ipaddress the IP address associated with the contact
     */
    public Contact(String init_nickname, String init_ipaddress) {
        this.nickname = init_nickname ;
        this.ipAddress = init_ipaddress ;
    }

    /**
     * Returns the nickname of this contact.
     *
     * @return The nickname string
     */
    public String getNickname() {
        return this.nickname ;
    }

    /**
     * Returns the IP address of this contact.
     *
     * @return The IP address string
     */
    public String getIpAddress() {
        return this.ipAddress ;
    }

    /**
     * Updates the nickname of this contact.
     *
     * @param nickname The new nickname to assign
     */
    public void setNickname(String nickname) {
        this.nickname = nickname ;
    }

    /**
     * Updates the IP address of this contact.
     *
     * @param ipAddress The new IP address to assign
     */
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress ;
    }

    /**
     * Returns a string representation of this contact, including the nickname
     * and the associated IP address.
     *
     * @return A formatted description of the contact
     */
    public String toString() {
        return "Nickname : " + this.nickname + " , IP address : " + this.ipAddress ;
    }
}