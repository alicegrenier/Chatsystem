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

/**
 * Controller responsible for processing incoming UDP packets.
 * <p>
 * This class implements the {@link UDPServer.Observer} interface to react to
 * network events (User Login, Logout, Nickname Change). It updates the
 * local {@link ContactList} and the {@link DatabaseManager}, and handles
 * protocol responses.
 * </p>
 */
public class UDPServerController implements UDPServer.Observer {

    /** The nickname of the local user, included in reply packets. */
    private String myNickname ;
    /** Reference to the shared model containing active contacts. */
    private ContactList contactList ;

    /**
     * Constructs a new UDP controller.
     *
     * @param myNickname  The initial nickname of the local user.
     * @param contactList The shared contact list model to update.
     */
    public UDPServerController(String myNickname, ContactList contactList) {
        this.myNickname = myNickname ;
        this.contactList = contactList ;
    }

    /**
     * Callback triggered whenever the UDPServer receives a valid packet.
     * <p>
     * This method filters out self-sent packets, identifies the message type
     * (QUIT, CHANGE, LOGIN), and executes the appropriate business logic.
     * </p>
     *
     * @param message The parsed UDP message containing content and sender info.
     */
    public void handleUDPMessage(UDPMessage message) {
        try {
            // Retrieve the LAN IP to correctly filter self-broadcasts
            String myIp = NetworkUtils.getMyLanIP();

            // Ignore messages originating from the local machine
            if (message.getSenderAddress().equals(myIp)) {
                return ;
            }

            switch (message.getMessageType()) {
                case 1: // QUIT
                    String ipToRemove = message.getSenderAddress() ;
                    Contact contactToRemove = contactList.getContactByIp(ipToRemove) ;

                    if (contactToRemove != null) {
                        // Remove from active memory list and mark as offline in DB
                        contactList.removeContact(contactToRemove);
                        DatabaseManager.getInstance().setContactOffline(message.getSenderAddress());
                    }
                    break;

                case 2: // CHANGE NICKNAME
                    // Retrieve pseudo from "#CHANGE#pseudo" string message
                    String newPseudo = message.getPayload() ;
                    // Update in memory
                    contactList.changeNickname(newPseudo, message.getSenderAddress()) ;

                    // Persist the change (Upsert ensures we don't create duplicates)
                    Contact updatedContact = new Contact(newPseudo, message.getSenderAddress());
                    DatabaseManager.getInstance().upsertContact(updatedContact);
                    break;

                case 3: // NEW CONTACT (Login Broadcast)
                    // Persist to Database first to ensure data integrity
                    try {
                        DatabaseManager.getInstance().upsertContact(message.getContact());
                    } catch (Exception e) {
                        System.out.println("[UDP-Server-Controller] Error upserting contact to DB : " + e.getMessage());
                    }

                    // Add to the in-memory ContactList (triggers UI updates via Observers)
                    try {
                        contactList.addContact(message.getContact());
                    } catch (NicknameAlreadyExists e) {
                        System.out.println("[UDP-Server-Controller] Nickname exists implies contact updated or duplicate ignored: " + e.getMessage());
                    } catch (Exception e) {
                        System.out.println("[UDP-Server-Controller] Error adding to list: " + e.getMessage());
                    }

                    // Send unicast reply: tell the new user "I am here too"
                    try {
                        InetAddress target = InetAddress.getByName(message.getSenderAddress()) ;
                        UDPClient.send(target, myNickname, 1652);
                    } catch (Exception e) {
                        System.out.println("[UDP-Server-Controller] failed to reply " + e.getMessage());
                    }
                    break;

                default:
                    System.out.println("[UDP-Server-Controller] unknown message type ignored");
                    break ;
            }
        } catch (Exception e) {
            System.out.println("[UDP-Server-Controller] Global error: " + e.getMessage());
        }
    }

    /**
     * Static utility to handle messages specifically during the initial discovery phase.
     * <p>
     * Used by the BroadcastWorker to process responses when checking nickname availability.
     * </p>
     *
     * @param message     The received UDP message.
     * @param contactList The temporary contact list used during discovery.
     * @param myNickname  The nickname being requested.
     */
    public static void handleContactDiscoveryMessage(UDPMessage message, ContactList contactList, String myNickname) {
        switch (message.getMessageType()) {
            // 0 -> default code
            // 1 -> quit Chatsystem
            // 2 -> change nickname
            // 3 -> nickname (Login)
            case 1: // QUIT
                String ipToRemove = message.getSenderAddress() ;
                Contact contactToRemove = contactList.getContactByIp(ipToRemove) ;

                if (contactToRemove != null) {
                    contactList.removeContact(contactToRemove);
                } else {
                    System.out.println("[UDP-Server-Controller-Observer] received QUIT from unknown IP " + ipToRemove);
                }
                break ;

            case 2: // CHANGE NICKNAME
                contactList.changeNickname(message.getPayload(), message.getSenderAddress()) ;
                break ;
            case 3: // LOGIN (Another user signals presence)
                try {
                    contactList.addContact(message.getContact());
                } catch (NicknameAlreadyExists e) {
                    System.out.println("[UDP-Server-Controller] Nickname already in contact list : " + e.getMessage());
                } catch (Exception e) {
                    System.out.println(e.getMessage()) ;
                }
                // Always reply to ensure the other user sees us
                try {
                    InetAddress senderAddress = InetAddress.getByName(message.getSenderAddress()) ;
                    UDPClient.send(senderAddress, myNickname, 1652);
                } catch (Exception e) {
                    System.out.println("[UDP-Server-Controller] Error while answering to sender " + e.getMessage());
                }
                break ;
            default:
                System.out.println("[UDP-Server-Controller] Unknow message type") ;

        }
    }

    /**
     * Updates the local nickname used in responses.
     * <p>
     * This is called when the user successfully changes their nickname in the menu,
     * ensuring subsequent UDP replies contain the new name.
     * </p>
     * @param newNickname The new nickname to use.
     */
    public void setMyNickname(String newNickname) {
        this.myNickname = newNickname ;
        System.out.println("[UDP-Server-Controller] Identity updated to " + newNickname) ;
    }

}
