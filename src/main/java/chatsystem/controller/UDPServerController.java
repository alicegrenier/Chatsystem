package chatsystem.controller;

import chatsystem.contacts.ContactList;
import chatsystem.network.UDPMessage;
import chatsystem.network.UDPServer;

public class UDPServerController {

    /*private ContactList contactList ;

    public UDPServerController(ContactList contactList) {
        this.contactList = contactList ;
    }*/

    public static void handleContactDiscoveryMessage(UDPMessage message, ContactList contactList) {
        System.out.println("[UDP SERVER CONTROLLER] handling contact discovery message");
        switch (message.getMessageType()) {
            // 0 -> default code
            // 1 -> quit Chatsystem
            // 2 -> change nickname
            // 3 -> nickname
            case 1: // quit Chatsystem -> update contact list by removing contact
                contactList.removeContact(message.getContact()) ;
                System.out.println("[UDP SERVER CONTROLLER] removing contact from contact list") ;
                break ;
            case 2: // change nickname -> update contact list by changing nickname
                contactList.changeNickname(message.getContent(), message.getSenderAddress()) ;
                System.out.println("[UDP SERVER CONTROLLER] changing nickname in contact list") ;
                break ;
            case 3: // nickname -> add to contact list
                try {
                    contactList.addContact(message.getContact());
                    System.out.println("[UDP SERVER CONTROLLER] adding contact to contact list");
                } catch (Exception e) {
                    System.out.println(e.getMessage()) ;
                }
                break ;
            default:
                System.out.println("[UDP SERVER CONTROLLER] Unknow message type") ;

        }
    }

}
