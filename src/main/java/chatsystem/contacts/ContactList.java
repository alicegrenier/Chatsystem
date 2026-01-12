package chatsystem.contacts;

import java.util.* ;

/**
 * ContactList
 * Represents a list of all known contacts on the network.
 * This class is implemented as a thread-safe Singleton, meaning there is only one
 * shared instance of ContactList across the entire application.
 * Thread-safety is ensured by synchronizing all access methods
 * (both getters and setters) to prevent concurrent modification issues.
 */
public final class ContactList {

    /** The single instance of ContactList */
    private static ContactList instance ;

    /** Internal list storing Contact objects */
    private ArrayList<Contact> contactList ;


    public interface Observer {
        void handleNewContact(Contact contact);
        void handleContactRemoved(Contact contact);
        void handleNicknameChanged(Contact contact, String previousNickname) ;
    }

    ArrayList<Observer> observers = new ArrayList<Observer>() ;

    public void addObserver(Observer observer) {
        this.observers.add(observer) ;
    }

    public synchronized void removeObserver(Observer obs) {
        this.observers.remove(obs) ;
    }

    /**
     * Private constructor - prevents external instantiation.
     * Initializes an empty contact list.
     */
    private ContactList() {
        this.contactList = new ArrayList<Contact>() ;
    }

    /**
     * Returns the single instance of ContactList.
     * If the instance does not exist yet, it is created on first call.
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
     * Synchronized to ensure safe concurrent access
     * if multiple threads try to read or modify the list.
     * @return The ArrayList of Contacts objects
     */
    public synchronized ArrayList<Contact> getContactList() {
        return new ArrayList<>(this.contactList) ;
    }

    /**
     * Adds a new contact to the contact list.
     * Synchronized to prevent concurrent write conflicts.
     * @param contact The Contact object to add
     */
    /*public synchronized void addContact(Contact contact) throws NicknameAlreadyExists, IPAddressAlreadyAssigned{
        if (hasNickname(contact.getNickname())) {
            throw new NicknameAlreadyExists(contact.getNickname());
        } else if (hasIPAddress(contact.getIpAddress())) {
            throw new IPAddressAlreadyAssigned(contact.getIpAddress());
        } else {
            this.contactList.add(contact) ;
            for (Observer obs : this.observers) {
                obs.handleNewContact(contact);
            }
        }

    }*/

    public synchronized void addContact(Contact contact) throws NicknameAlreadyExists {
        if (hasNickname(contact.getNickname())) {
            throw new NicknameAlreadyExists(contact.getNickname());
        } else if (hasIPAddress(contact.getIpAddress()) && !hasNickname(contact.getNickname())) {
            changeNickname(contact.getNickname(), contact.getIpAddress());
        } else if (hasIPAddress(contact.getIpAddress()) && hasNickname(contact.getNickname())) {
            throw new NicknameAlreadyExists(contact.getNickname());
        } else {
            this.contactList.add(contact) ;
            for (Observer obs : this.observers) {
                obs.handleNewContact(contact);
            }
        }

    }

    public synchronized void removeContact(Contact contact) {

        this.contactList.remove(contact) ;
        for(Observer obs : this.observers) {
            obs.handleContactRemoved(contact) ;
        }
    }

    public synchronized boolean hasNickname(String nickname) {
        for (Contact contact : this.contactList) {
            if (contact.getNickname().equals(nickname)){
                return true;
            }
        }
        return false ;
    }

    public synchronized boolean hasIPAddress(String ip) {
        for  (Contact contact : this.contactList) {
            if (contact.getIpAddress().equals(ip)){
                return true ;
            }
        }
        return false ;
    }

    public synchronized Contact getContactByIp(String ip) {
        for (Contact contact : this.contactList) {
            if (contact.getIpAddress().equals(ip)) {
                return contact;
            }
        }
        return null;
    }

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

    public synchronized int size() {
        return this.contactList.size() ;
    }

    public synchronized void clear() {
        this.contactList.clear() ;
    }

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
