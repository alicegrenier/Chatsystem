package chatsystem.controller;

import chatsystem.contacts.ContactList;
import chatsystem.contacts.IPAddressAlreadyAssigned;
import chatsystem.contacts.NicknameAlreadyExists;
import chatsystem.network.UDPMessage;
import chatsystem.contacts.Contact ;

public class Controller {

    public static void handleContactDiscoveryMessage(UDPMessage message) throws ClosingChatSystem{

        if (message.content.equals("q") | message.content.equals("Q")) {
            throw new ClosingChatSystem() ;
        } else {
            System.out.println("[CHATSYSTEM] " + message.content);
        }

        ContactList contacts = ContactList.getInstance();
        Contact newContact = new Contact(message.content, message.senderAddress) ;
        try {
            contacts.addContact(newContact);
        } catch (NicknameAlreadyExists e) {
            System.out.println("[CHATSYSTEM] " + e);
        } catch (IPAddressAlreadyAssigned e) {
            System.out.println("[CHATSYSTEM] " + e);
            System.out.println("Changing nickname to " + newContact.getNickname());
            contacts.changeNickname(message.content, message.senderAddress);
        }
    }

}
