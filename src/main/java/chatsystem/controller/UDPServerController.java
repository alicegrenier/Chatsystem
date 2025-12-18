package chatsystem.controller;

import chatsystem.contacts.ContactList;
import chatsystem.network.UDPMessage;

public class UDPServerController {

    public static void handleContactDiscoveryMessage(UDPMessage message, ContactList contactList) {
        switch (message.getMessageType()) {
            // 0 -> default code
            // 1 -> quit Chatsystem
            // 2 -> change nickname
            // 3 -> nickname
            case 1: // quit Chatsystem -> update contact list by removing contact
                contactList.removeContact(message.getContact()) ;
            case 2: // change nickname -> update contact list by changing nickname
                contactList.changeNickname(message.getContent(), message.getSenderAddress());
            case 3: // nickname -> add to contact list
                try {
                    contactList.addContact(message.getContact());
                } catch (Exception e) {
                    System.out.println(e.getMessage()) ;
                }

        }

        /*if (message.getMessageType()) {
            //throw new ClosingChatSystem() ;
        } else {
            System.out.println("[CHATSYSTEM] " + message.content);
        }*/

        /*ContactList contacts = ContactList.getInstance();
        Contact newContact = new Contact(message.content, message.senderAddress) ;
        try {
            contacts.addContact(newContact);
        } catch (NicknameAlreadyExists e) {
            System.out.println("[CHATSYSTEM] " + e);
        } catch (IPAddressAlreadyAssigned e) {
            System.out.println("[CHATSYSTEM] " + e);
            System.out.println("Changing nickname to " + newContact.getNickname());
            contacts.changeNickname(message.content, message.senderAddress);
        }*/
    }

public void handleContactConnectionMessage(UDPMessage message) {

}

}
