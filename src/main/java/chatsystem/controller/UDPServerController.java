package chatsystem.controller;

import chatsystem.contacts.Contact;
import chatsystem.contacts.ContactList;
import chatsystem.contacts.NicknameAlreadyExists;
import chatsystem.network.UDPClient;
import chatsystem.network.UDPMessage;
import chatsystem.network.UDPServer;
import chatsystem.util.database.DatabaseManager;

import java.net.InetAddress;

public class UDPServerController implements UDPServer.Observer {

    private final String myNickname ;
    private ContactList contactList ;

    public UDPServerController(String myNickname, ContactList contactList) {
        this.myNickname = myNickname ;
        this.contactList = contactList ;
    }

    public void handleUDPMessage(UDPMessage message) {
        try {
            String myIp = InetAddress.getLocalHost().getHostAddress();
            if (message.getSenderAddress().equals(myIp)) {
                return ;
            }

            System.out.println("[UDP-Server-Controller-Observer] Receievd UDP type " + message.getMessageType() + " from " + message.getSenderAddress());

            switch (message.getMessageType()) {
                case 1:
                    String ipToRemove = message.getSenderAddress() ;
                    Contact contactToRemove = contactList.getContactByIp(ipToRemove) ;

                    if (contactToRemove != null) {
                        contactList.removeContact(contactToRemove);
                        System.out.println("[UDP-Server-Controller-Observer] removing contact from contact list");
                        //Mise à jour de la Base de Données (Marquer comme offline)
                        DatabaseManager.getInstance().setContactOffline(message.getSenderAddress());
                    } else {
                        System.out.println("[UDP-Server-Controller-Observer] received QUIT from unknown IP " + ipToRemove);
                    }
                    break;

                case 2:
                    String newPseudo = message.getPayload() ;
                    System.out.println("[UDP-Server-Controller-Observer] changing nickname in contact list") ;
                    contactList.changeNickname(newPseudo, message.getSenderAddress()) ;

                    // On recrée l'objet contact à jour pour le passer à la DB
                    Contact updatedContact = new Contact(message.getContent(), message.getSenderAddress());
                    DatabaseManager.getInstance().upsertContact(updatedContact);
                    break;

                case 3:
                    try {
                        contactList.addContact(message.getContact());
                        System.out.println("[UDP-Server-Controller-Observer] adding contact to contact list");

                        DatabaseManager.getInstance().upsertContact(message.getContact());

                        System.out.println("[UDP] Contact sauvegardé en base : " + message.getContact().getNickname());
                        break ;
                    } catch (NicknameAlreadyExists e) {
                        System.out.println("[UDP-Server-Controller-Observer] nickname already in the list : " + e.getMessage());
                    } catch (Exception e) {
                        System.out.println("[UDP-Server-Controller-Observer] failed to reply " + e.getMessage());
                        // Answer to sender
                    } try {
                    InetAddress target = InetAddress.getByName(message.getSenderAddress()) ;
                    UDPClient.send(target, myNickname, 1652);
                    System.out.println("[UDP-Server-Controller-Observer] sent existence reply to " + target) ;
                    } catch (Exception e) {
                        System.out.println("[UDP-Server-Controller-Observer] failed to reply " + e.getMessage());
                    }


                    break;

                default:
                    System.out.println("[UDP-Server-Controller-Observer] unknown message type ignored");
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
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

}
