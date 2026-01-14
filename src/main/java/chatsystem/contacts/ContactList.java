package chatsystem.contacts;

import chatsystem.util.database.DatabaseManager;

import java.util.* ;
import java.util.concurrent.CopyOnWriteArrayList;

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

    private DatabaseManager db = DatabaseManager.getInstance() ;

    /** Internal list storing Contact objects */
    private CopyOnWriteArrayList<Contact> contactList ;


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
        this.contactList = new CopyOnWriteArrayList<>() ;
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


    public synchronized void addContact(Contact newContact) throws NicknameAlreadyExists {
        Contact existing = getContactByIp(newContact.getIpAddress());
        if (existing != null) {
            String oldNick = existing.getNickname();
            existing.setNickname(newContact.getNickname());
            existing.setOnline(true);

            for (Observer obs : observers) {
                obs.handleNewContact(existing);
            }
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
        db.upsertContact(newContact);
    }



    public synchronized void removeContact(Contact contact) {
        Contact existing = getContactByIp(contact.getIpAddress());

        if (existing != null) {
            existing.setOnline(false);

            for (Observer obs : observers) {
                obs.handleContactRemoved(existing);
            }
        }
    }


    // Méthode pour charger la DB au démarrage sans déclencher d'alerte
    public synchronized void loadFromDB(Contact c) {
        if (getContactByIp(c.getIpAddress()) == null) {
            c.setOnline(false);
            this.contactList.add(c);
        }
    }



    public synchronized boolean hasNickname(String nickname) {
        for (Contact contact : this.contactList) {
            if (contact.isOnline() &&
                    contact.getNickname().equals(nickname)){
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
