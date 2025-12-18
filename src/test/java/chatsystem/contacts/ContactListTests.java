package chatsystem.contacts;

import org.junit.Test;
import org.junit.Before ;
import java.util.ArrayList;

public class ContactListTests {


    /*@Before
    public void clearContactList() {
        ContactList.getInstance().clear() ;
    }

    @Test
    public void contactAdditionTest(){
        ContactList contactsInstance = ContactList.getInstance();
        //ArrayList<Contact> listOfContacts = contactsInstance.getContactList() ;

        assert !contactsInstance.hasNickname("alice") ;
        Contact alice = new Contact("alice", "123.0.0.1") ;
        contactsInstance.addContact(alice);

        assert contactsInstance.hasNickname("alice") ;
        assert !contactsInstance.hasNickname("bob") ;
        Contact bob = new Contact("bob", "123.0.0.2") ;
        contactsInstance.addContact(bob);
        assert contactsInstance.hasNickname("bob") ;
        assert contactsInstance.hasNickname("alice") ;
    }

    void contactDuplicationTest(){
        ContactList contactsInstance = ContactList.getInstance();
        Contact alice = new Contact("alice", "123.0.0.1") ;
        contactsInstance.addContact(alice);
        assert  contactsInstance.hasNickname("alice") ;

        try {
            contactsInstance.addContact(alice);
        } catch (Exception e){
            System.err.println(e.getMessage());
        }
    }*/

}
