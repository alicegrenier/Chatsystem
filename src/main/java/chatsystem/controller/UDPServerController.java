package chatsystem.controller;

import chatsystem.contacts.Contact;
import chatsystem.contacts.ContactList;
import chatsystem.contacts.NicknameAlreadyExists;
import chatsystem.network.NetworkUtils;
import chatsystem.network.UDPClient;
import chatsystem.network.UDPMessage;
import chatsystem.network.UDPServer;
import chatsystem.util.database.DatabaseManager;

import java.net.InetAddress;

public class UDPServerController implements UDPServer.Observer {

    private String myNickname ;
    private ContactList contactList ;

    public UDPServerController(String myNickname, ContactList contactList) {
        this.myNickname = myNickname ;
        this.contactList = contactList ;
    }

    public void handleUDPMessage(UDPMessage message) {
        try {
            // CORRECTION ICI : Utiliser NetworkUtils pour avoir la vraie IP LAN
            String myIp = NetworkUtils.getMyLanIP();

            // On ignore nos propres messages (Broadcast envoyé par nous-mêmes)
            if (message.getSenderAddress().equals(myIp)) {
                return ;
            }

            System.out.println("[UDP-Server] Received type " + message.getMessageType() + " from " + message.getSenderAddress());

            switch (message.getMessageType()) {
                case 1: // QUIT
                    String ipToRemove = message.getSenderAddress() ;
                    Contact contactToRemove = contactList.getContactByIp(ipToRemove) ;

                    if (contactToRemove != null) {
                        contactList.removeContact(contactToRemove);
                        System.out.println("[UDP-Server] removing contact");
                        DatabaseManager.getInstance().setContactOffline(message.getSenderAddress());
                    }
                    break;

                case 2: // CHANGE
                    String newPseudo = message.getPayload() ;
                    contactList.changeNickname(newPseudo, message.getSenderAddress()) ;

                    Contact updatedContact = new Contact(newPseudo, message.getSenderAddress());
                    DatabaseManager.getInstance().upsertContact(updatedContact);
                    break;

                case 3: // NEW CONTACT (Hello)
                    // 1. Sauvegarde en Base de Données (On le fait en premier pour être sûr)
                    try {
                        DatabaseManager.getInstance().upsertContact(message.getContact());
                        System.out.println("[UDP] Contact sauvegardé en base : " + message.getContact().getNickname());
                    } catch (Exception e) {
                        System.out.println("[UDP] Erreur sauvegarde DB : " + e.getMessage());
                    }

                    // 2. Ajout à la liste en mémoire (Affichage GUI)
                    try {
                        contactList.addContact(message.getContact());
                        System.out.println("[UDP-Server] adding contact to list");
                    } catch (NicknameAlreadyExists e) {
                        System.out.println("[UDP-Server] Nickname exists implies contact updated or duplicate ignored: " + e.getMessage());
                    } catch (Exception e) {
                        System.out.println("[UDP-Server] Error adding to list: " + e.getMessage());
                    }

                    // 3. Réponse (J'existe aussi !)
                    try {
                        InetAddress target = InetAddress.getByName(message.getSenderAddress()) ;
                        UDPClient.send(target, myNickname, 1652);
                        System.out.println("[UDP-Server] sent existence reply to " + target) ;
                    } catch (Exception e) {
                        System.out.println("[UDP-Server] failed to reply " + e.getMessage());
                    }
                    break; // Break à la fin !

                default:
                    System.out.println("[UDP-Server] unknown message type ignored");
                    break ;
            }
        } catch (Exception e) {
            System.out.println("[UDP-Server] Global error: " + e.getMessage());
        }
    }

    public static void handleContactDiscoveryMessage(UDPMessage message, ContactList contactList, String myNickname) {
        System.out.println("[UDP SERVER CONTROLLER] handling contact discovery message type " + message.getMessageType());
        switch (message.getMessageType()) {
            // 0 -> default code
            // 1 -> quit Chatsystem
            // 2 -> change nickname
            // 3 -> nickname
            case 1: // quit Chatsystem -> update contact list by removing contact
                String ipToRemove = message.getSenderAddress() ;
                Contact contactToRemove = contactList.getContactByIp(ipToRemove) ;

                if (contactToRemove != null) {
                    contactList.removeContact(contactToRemove);
                    System.out.println("[UDP-Server-Controller-Observer] removing contact from contact list");
                } else {
                    System.out.println("[UDP-Server-Controller-Observer] received QUIT from unknown IP " + ipToRemove);
                }
                break ;
            case 2: // change nickname -> update contact list by changing nickname
                contactList.changeNickname(message.getPayload(), message.getSenderAddress()) ;
                System.out.println("[UDP SERVER CONTROLLER] changing nickname in contact list") ;
                break ;
            case 3: // nickname -> add to contact list
                try {
                    contactList.addContact(message.getContact());
                    System.out.println("[UDP SERVER CONTROLLER] adding contact to contact list");
                } catch (NicknameAlreadyExists e) {
                    System.out.println("[UDP SERVER CONTROLLER] nickname already in the list : " + e.getMessage());
                } catch (Exception e) {
                    System.out.println(e.getMessage()) ;
                    // Answer to sender
                } try {
                    InetAddress senderAddress = InetAddress.getByName(message.getSenderAddress()) ;
                UDPClient.send(senderAddress, myNickname, 1652);
                } catch (Exception e) {
                    System.out.println("[UDP SERVER CONTROLLER] error while answering to sender " + e.getMessage());
                }
                break ;
            default:
                System.out.println("[UDP SERVER CONTROLLER] Unknow message type") ;

        }
    }

    public void setMyNickname(String newNickname) {
        this.myNickname = newNickname ;
        System.out.println("[UDP-Server-Controller] Identity updated to " + newNickname) ;
    }

}
