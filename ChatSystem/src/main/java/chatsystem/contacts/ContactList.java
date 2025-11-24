package chatsystem.contacts;

import java.util.* ;

/**
 * ContactList
 *
 * Represents a list of all known contacts on the network.
 *
 * This class is implemented as a thread-safe Singleton, meaning there is only one
 * shared instance of ContactList across the entire application.
 *
 * Thread-safety is ensured by synchronizing all access methods
 * (both getters and setters) to prevent concurrent modification issues.
 */
public final class ContactList {

    /** The single instance of ContactList */
    private static ContactList instance ;

    /** Internal list storing Contact objects */
    private ArrayList<Contact> contactList ;

    /**
     * Private constructor - prevents external instantiation.
     * Initializes an empty contact list.
     */
    private ContactList() {
        this.contactList = new ArrayList<Contact>() ;
    }

    /**
     * Returns the single instance of ContactList.
     *
     * If the instance does not exist yet, it is created on first call.
     *
     * @return The singleton instance of ContactList
     */
    public static ContactList getInstance() {
        if (instance == null) {
            instance = new ContactList() ;
        }
        return instance ;
    }

    /**
     * Returns the current list of contacts.
     *
     * Synchronized to ensure safe concurrent access
     * if multiple threads try to read or modify the list.
     *
     * @return The ArrayList of Contacts objects
     */
    public synchronized ArrayList<Contact> getContactList() {
        return this.contactList ;
    }

    /**
     * Adds a new contact to the contact list.
     *
     * Synchronized to prevent concurrent write conflicts.
     *
     * @param contact The Contact object to add
     */
    public synchronized void addContact(Contact contact) {
        this.contactList.add(contact) ;
    }

    /**
     * Removes a contact from the contact list.
     *
     * Synchronized to prevent concurrent write conflicts.
     *
     * @param contact The Contact object to remove
     */
    public synchronized void removeContact(Contact contact) {
        this.contactList.remove(contact) ;
    }

    /**
     * Returns the index of the specified contact within the list.
     *
     * Synchronized to prevent concurrent write conflicts.
     *
     * @param contact The Contact object to search for
     *
     * @return The index of the first occurrence of the specified element in the list
     */
    public synchronized int indexOf(Contact contact) {
        return this.contactList.indexOf(contact) ;
    }

    /**
     * Replaces the element at the specified position in the list with the specified element.
     *
     * Synchronized to prevent concurrent write conflicts.
     *
     * @param index The index of the element to replace
     * @param contact The Contact object to remove
     */
    public synchronized void set(int index, Contact contact) {
        this.contactList.set(index, contact) ;
    }

    /**
     * Searches for the first contact with the specified IP address.
     *
     * Synchronized to prevent concurrent write conflicts.
     *
     * @param ip The IP address to search for
     *
     * @return The matching contact, or a placeholder contact if not found
     */
    public synchronized Contact getByIpAddress(String ip) {
        Contact result = new Contact("Unfound", ip);
        for (Contact currentContact : this.contactList) {
            if (currentContact.getIpAddress().equals(ip)) {
                result = currentContact ;
            }
        }
        return result ;
    }

    /**
     * Searches for the first contact with the specified nickname.
     *
     * Synchronized to prevent concurrent write conflicts.
     *
     * @param nickname The nickname to search for
     *
     * @return The matching contact, or a placeholder contact if not found
     */
    public synchronized Contact getByNickname(String nickname) {
        Contact result = new Contact(nickname, "0.0.0.0");
        for (Contact currentContact : this.contactList) {
            if (currentContact.getNickname().equals(nickname)) {
                result = currentContact ;
                break ;
            }
        }
        return result ;
    }

    /**
     * Returns the number of elements in the list.
     *
     * @return the number of elements in the list
     */
    public synchronized int size() {
        return this.contactList.size() ;
    }

    /**
     * Returns a readable string representation of all contacts in the list.
     *
     * Each contact is formatted using its toString method and separated by a semicolon.
     *
     * @return A formatted string containing all contacts
     */
    @Override
    public synchronized String toString() {
        String stringList = "[" ;
        for(Contact currentContact : this.contactList) {
            stringList = stringList + currentContact.toString() + " ; " ;
        }
        stringList = stringList + "]" ;
        return stringList ;
    }
}
