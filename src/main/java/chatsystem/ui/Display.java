package chatsystem.ui;

import chatsystem.contacts.*;

public class Display implements ContactList.Observer{

    public static void initialize() {
        System.out.println("[DISPLAYER] Welcome to your Chatsystem app") ;
        Display display = new Display() ;
        ContactList.getInstance().addObserver(display) ;
    }

    public void displayContactList() {
        System.out.println("[DISPLAYER] Current contact list : ") ;
        for (Contact contact : ContactList.getInstance().getContactList()) {
            System.out.println(" " + contact.toString()) ;
        }
    }

    public void handleNewContact(Contact contact) {
        System.out.println("[DISPLAYER] New contact : " + contact.getNickname());
        displayContactList();
    }

    public void handleNicknameChanged(Contact contact, String previousNickname) {
        System.out.println("[DISPLAYER] Contact changed : " +
                contact.getNickname() +
                " (was previously : " +
                previousNickname + ")") ;
        displayContactList();
    }

    public boolean checkNicknameAvailability(String nickname) {
        if(ContactList.getInstance().hasNickname(nickname)) { // Nickname already in the list
            return false ;
        } else { // Nickname not in the list
            return true ;
        }
    }
}
