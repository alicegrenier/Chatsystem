package chatsystem.contacts;

import chatsystem.util.database.DatabaseManager;
import java.util.* ;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Manages the list of all known contacts on the network.
 * <p>
 * This class implements the Singleton pattern to ensure a single shared instance.
 * It also implements the Observer pattern to notify the user interface or logic components of changes.
 * Thread-safety is achieved via synchronized methods and concurrent collections.
 */
public final class ContactList {

    /** The single instance of the class (Singleton). */
    private static ContactList instance ;

    /** Reference to the database manager for persistence. */
    private DatabaseManager db = DatabaseManager.getInstance() ;

    /** Thread-safe list storing Contact objects. */
    private CopyOnWriteArrayList<Contact> contactList ;

    /**
     * Interface for observers listening to changes in the contact list.
     */
    public interface Observer {
        void handleNewContact(Contact contact);
        void handleContactRemoved(Contact contact);
        void handleNicknameChanged(Contact contact, String previousNickname) ;
    }

    /** List of registered observers. */
    ArrayList<Observer> observers = new ArrayList<>() ;

    /**
     * Registers a new observer to receive updates on the contact list.
     *
     * @param observer The observer instance to add.
     */
    public void addObserver(Observer observer) {
        this.observers.add(observer) ;
    }

    /**
     * Unregisters an existing observer.
     *
     * @param obs The observer instance to remove.
     */
    public synchronized void removeObserver(Observer obs) {
        this.observers.remove(obs) ;
    }

    /**
     * Private constructor to prevent external instantiation.
     * Initializes the thread-safe empty contact list.
     */
    private ContactList() {
        this.contactList = new CopyOnWriteArrayList<>() ;
    }

    /**
     * Retrieves the singleton instance of ContactList.
     * Creates the instance if it does not yet exist.
     *
     * @return The singleton instance of ContactList.
     */
    public static ContactList getInstance() {
        if (instance == null) {
            instance = new ContactList() ;
        }
        return instance ;
    }

    /**
     * Returns a copy of the list of current contacts to prevent external modification of the internal list.
     *
     * @return A new ArrayList containing the current contacts.
     */
    public synchronized ArrayList<Contact> getContactList() {
        return new ArrayList<>(this.contactList) ;
    }

    /**
     * Adds a new contact or updates an existing one if the IP address matches.
     * Notifies observers of the change and updates the database with the new contact.
     *
     * @param newContact The contact to add or update.
     * @throws NicknameAlreadyExists If the nickname is already taken by an online user.
     */
    public synchronized void addContact(Contact newContact) throws NicknameAlreadyExists {
        Contact existing = getContactByIp(newContact.getIpAddress());

        // If the user (IP address) already exists in our list (reconnected user).
        if (existing != null) {
            existing.setNickname(newContact.getNickname());
            existing.setOnline(true);

            for (Observer obs : observers) {
                obs.handleNewContact(existing);
            }
        // A strictly new user. Check nickname uniqueness before adding.
        } else {
            if (hasNickname(newContact.getNickname())) {
                throw new NicknameAlreadyExists(newContact.getNickname());
            }

            newContact.setOnline(true);
            this.contactList.add(newContact);

            for (Observer obs : observers) {
                obs.handleNewContact(newContact);
            }
        }
        // Persist the change to the local database.
        db.upsertContact(newContact);
    }

    /**
     * Marks a contact as offline.
     * Note: Does not delete the object to preserve chat history.
     *
     * @param contact The contact to mark as removed/offline.
     */
    public synchronized void removeContact(Contact contact) {
        Contact existing = getContactByIp(contact.getIpAddress());

        if (existing != null) {
            // Logical deletion: Set flag to false instead of removing from list.
            existing.setOnline(false);

            for (Observer obs : observers) {
                obs.handleContactRemoved(existing);
            }
        }
    }

    /**
     * Loads a contact from the database during startup.
     * The contact is added silently (no observer notification) and marked offline.
     *
     * @param contact The contact loaded from the DB.
     */
    public synchronized void loadFromDB(Contact contact) {
        if (getContactByIp(contact.getIpAddress()) == null) {
            contact.setOnline(false);
            this.contactList.add(contact);
        }
    }

    /**
     * Checks if a nickname is currently used by an online user.
     *
     * @param nickname The nickname to check.
     * @return true if the nickname is taken, false otherwise.
     */
    public synchronized boolean hasNickname(String nickname) {
        for (Contact contact : this.contactList) {
            // Only checks against online users (offline users release their nickname).
            if (contact.isOnline() && contact.getNickname().equals(nickname)){
                return true;
            }
        }
        return false ;
    }

    /**
     * Checks if a specific IP address exists in the contact list.
     *
     * @param ip The IP address to search for.
     * @return true if the IP is found, false otherwise.
     */
    public synchronized boolean hasIPAddress(String ip) {
        for  (Contact contact : this.contactList) {
            if (contact.getIpAddress().equals(ip)){
                return true;
            }
        }
        return false;
    }

    /**
     * Retrieves a Contact object by its IP address.
     *
     * @param ip The IP address of the desired contact.
     * @return The Contact object if found, null otherwise.
     */
    public synchronized Contact getContactByIp(String ip) {
        for (Contact contact : this.contactList) {
            if (contact.getIpAddress().equals(ip)) {
                return contact;
            }
        }
        return null;
    }

    /**
     * Updates the nickname of the contact associated with the given IP.
     * Notifies observers of the nickname change.
     *
     * @param newNickname The new nickname to apply.
     * @param ipAddress   The IP of the contact to update.
     */
    public synchronized void changeNickname(String newNickname, String ipAddress) {
        for (Contact contact : this.contactList) {
            if (contact.getIpAddress().equals(ipAddress)){
                contact.setNickname(newNickname) ;
                for (Observer obs : this.observers) {
                    obs.handleNicknameChanged(contact, newNickname);
                }
            }
        }
    }

    /**
     * Returns the number of contacts in the list.
     *
     * @return The size of the list.
     */
    public synchronized int size() {
        return this.contactList.size() ;
    }

    /**
     * Clears all contacts from the list.
     */
    public synchronized void clear() {
        this.contactList.clear() ;
    }

    /**
     * Returns a string representation of the contact list.
     *
     * @return A formatted string of all contacts.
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
