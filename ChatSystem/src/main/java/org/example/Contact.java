package org.example;

/**
 * Contact
 *
 * Represents a single contact (user) in the local network.
 * Each Contact object stores a nickname that identifies the user.
 *
 * This class is intentionally simple - it acts as a model object
 * for storing and retrieving user identity information.
 */
public class Contact {

    /** The nickname that identifies this contact */
    private String nickname ;

    // Optional: could later include a unique identifier (IP)
    // private int unique_identifier ;

    /**
     * Constructs a new Contact with the given nickname.
     *
     * @param init_nickname the nickname assigned to this contact
     */
    public Contact(String init_nickname) {
        this.nickname = init_nickname ;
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
     * Updates the nickname of this contact.
     *
     * @param nickname The new nickname to assign
     */
    public void setNickname(String nickname) {
        this.nickname = nickname ;
    }

    /**
     * Returns a string representation of this contact.
     * Here, it simply returns the nickname for easy display.
     *
     * @return The contact's nickname as a string
     */
    public String toString() {
        return this.nickname ;
    }
}