package org.example;
import java.util.* ;

public final class ContactList {

    private static ContactList instance ;
    private ArrayList<Contact> contactList ;

    private ContactList() {
        this.contactList = new ArrayList<Contact>() ;
    }

    public static ContactList getInstance() {
        if (instance == null) {
            instance = new ContactList() ;
        }
        return instance ;
    }

    // synchronized pour les getteurs et les setteurs
    public synchronized ArrayList<Contact> getContactList() {
        return this.contactList ;
    }

    public synchronized void addContact(Contact contact) {
        this.contactList.add(contact) ;
    }

    @Override
    public synchronized String toString() {
        String stringList = "" ;
        for(Contact currentContact : this.contactList) {
            stringList = stringList + currentContact.toString() + " ; " ;
        }
        return stringList ;
    }
}
