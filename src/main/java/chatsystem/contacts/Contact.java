package chatsystem.contacts;

/**
 * Represents a user in the local network identified by a unique IP address and a nickname.
 */
public class Contact {

    /** The display name of the contact. */
    private String nickname ;

    /** The unique identifier for the contact (IP address). */
    private String ipAddress ;

    /** The current connectivity status of the contact. */
    private boolean isOnline ;

    /**
     * Constructs a new Contact with the specified nickname and IP address.
     * The contact is marked as online by default upon creation.
     *
     * @param initNickname The initial display name.
     * @param initIpaddress The IP address string (will be cleaned).
     */
    public Contact(String initNickname, String initIpaddress) {
        this.nickname = initNickname ;
        // Clean the IP address to ensure consistent format (removes leading '/')
        this.ipAddress = cleanIp(initIpaddress) ;
        this.isOnline = true ;
    }

    /**
     * Gets the nickname of the contact.
     *
     * @return The current nickname.
     */
    public String getNickname() {
        return this.nickname ;
    }

    /**
     * Gets the IP address of the contact.
     *
     * @return The unique IP address.
     */
    public String getIpAddress() {
        return this.ipAddress ;
    }

    /**
     * Updates the nickname of the contact.
     *
     * @param nickname The new nickname to set.
     */
    public void setNickname(String nickname) {
        this.nickname = nickname ;
    }

    /**
     * Updates the IP address of the contact.
     *
     * @param ipAddress The new IP address (will be cleaned).
     */
    public void setIpAddress(String ipAddress) {
        this.ipAddress = cleanIp(ipAddress) ;
    }

    /**
     * Checks if the contact is currently online.
     *
     * @return true if online, false otherwise.
     */
    public boolean isOnline() {
        return this.isOnline ;
    }

    /**
     * Updates the online status of the contact.
     *
     * @param online The new status (true for online, false for offline).
     */
    public void setOnline(boolean online) {
        this.isOnline = online ;
    }

    /**
     * Returns a string representation of the contact.
     *
     * @return A string containing the nickname and IP address.
     */
    @Override
    public String toString() {
        return "Nickname : " + this.nickname + " , IP address : " + this.ipAddress ;
    }

    /**
     * Formats the IP string by removing the leading slash if present.
     *
     * @param ip The raw IP string.
     * @return The cleaned IP string.
     */
    private String cleanIp(String ip) {
        if (ip != null && ip.startsWith("/")) {
            return ip.substring(1) ;
        }
        return ip ;
    }

    /**
     * Compares this contact to another object based on IP address.
     * Two contacts are considered equal if they have the same IP, regardless of nickname.
     *
     * @param o The object to compare with.
     * @return true if the objects are equal, false otherwise.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false  ;
        Contact contact = (Contact) o;
        // Equality depends strictly on the unique IP address
        return ipAddress.equals(contact.ipAddress) ;
    }

    /**
     * Returns the hash code value for the contact based on the IP address.
     *
     * @return The hash code value.
     */
    @Override
    public int hashCode() {
        return ipAddress.hashCode() ;
    }
}