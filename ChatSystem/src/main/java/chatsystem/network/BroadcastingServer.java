package chatsystem.network;
import chatsystem.contacts.Contact;
import chatsystem.contacts.ContactList;

import java.lang.* ;
import java.io.IOException;
import java.net.*;
import java.util.* ;


/**
 * BroadcastingServer
 *
 * This class represents a UDP server that listens for broadcast messages
 * sent by clients on the local network.
 *
 * Each message received is treated as a nickname and stored in a ContactList.
 * If the server receives the message "end", it stops listening and shuts down.
 *
 * The server runs as a separate thread, allowing it to listen continuously
 * without blocking other parts of the program.
 *
 * If a received packet contains the nickname of an already-known
 * contact, the entry is ignored or updated depending on whether the
 * IP address matches an existing contact.
 */
public class BroadcastingServer extends Thread {


    /** UDP socket used for receiving and sending datagram packets */
    private DatagramSocket socket;


    /** Boolean flag controlling the server's main loop */
    private volatile boolean running = true ;


    /** Buffer used to store incoming packet data */
    private byte[] buf = new byte[256];


    /** Reference to the list of contacts discovered */
    public ContactList theContactList ;


    /**
     * Constructor: initializes the UDP socket bound to port 1652.
     * This port must match the one used by the broadcastingClient for sending.
     *
     * @throws IOException if the socket cannot be created or bound to the port
     */
    public BroadcastingServer() throws IOException {
        socket = new DatagramSocket(1652);
    }


    /**
     * Processes a received nickname and IP address and updates the contact list accordingly.
     *
     * If the nickname already exists, the contact is ignored.
     * If the IP address exists under another nickname, the nickname is updated.
     * Otherwise, a nex contact is added.
     *
     * @param contactNickname The nickname sent by the client
     * @param contactIpAddress the IP address of the sender
     * @return The updated ContactList instance containing all known contacts
     */
    public synchronized static ContactList receiveContact(String contactNickname, String contactIpAddress) {
        // Retrieve the single instance of ContactList
        ContactList contactList = ContactList.getInstance() ;


        // List of nicknames in the contact list
        ArrayList<String> namesList = new ArrayList<String>() ;


        // List of IP addresses in the contact list
        ArrayList<String> ipAddressesList = new ArrayList<String>() ;


        // Adds nicknames in the names list from the existing contact list
        // Adds ip addresses in the list from the existing contact list
        for (Contact currentContact : contactList.getContactList()) {
            namesList.add(currentContact.getNickname()) ;
            ipAddressesList.add(currentContact.getIpAddress()) ;
        }


        // Create a new Contact object with the received nickname
        Contact contact = new Contact(contactNickname, contactIpAddress) ;


        if (namesList.contains(contact.getNickname())) {
            // Pseudonym already in the list
            System.out.println("[SERVER] Contact " + contact.getNickname() + " is already in list") ;


        } else if (ipAddressesList.contains(contact.getIpAddress())) {
            // Contact already in the list under a different pseudonym


            // Retrieve old contact
            Contact oldContact = contactList.getByIpAddress(contact.getIpAddress()) ;
            System.out.println("[SERVER] Contact with IP address " + contact.getIpAddress() + " is already in the list under the nickname : " + oldContact.getNickname()) ;
            System.out.println("[SERVER] Changing pseudonym to " + contactNickname);


            // Retrieve index of old contact in contact list
            int index = contactList.indexOf(oldContact) ;


            // Replace old contact with new contact
            contactList.set(index, contact);


        } else {
            // Add the new contact to the list
            contactList.addContact(contact);
            System.out.println("[SERVER] Contact " + contact.getNickname() + " added to the list") ;
        }


        // Return the updated list (optional, mainly for display)
        return contactList ;
    }


    /**
     * Main server loop: continuously listens for incoming UDP packets
     * on port 1652 and processes each received message.
     *
     * If the received message equals "end", the server stops running.
     * Otherwise, it treats the message as a contact nickname and updates
     * the shared ContactList accordingly.
     */
    @Override
    public void run() {


        // Main listening loop
        while (running) {


            try {


                // Prepare a packet to receive incoming data (up to 256 bytes)
                DatagramPacket packet = new DatagramPacket(buf, buf.length);


                // Wait until a packet is received (blocking call)
                socket.receive(packet);


                // Extract sender information
                InetAddress senderAddress = packet.getAddress();
                int port = packet.getPort();


                // Convert the raw bytes into a readable string
                String received = new String(packet.getData(), 0, packet.getLength());


                // Interpret message as a nickname and update the shared contact list
                theContactList = receiveContact(received, senderAddress.toString());
                System.out.println("[SERVER] Current contact list : " + theContactList.toString());


                socket.send(packet);


            } catch (Exception e) {


                if (running) {
                    System.out.println("[SERVER] Exception raised while running BroadcastingServer : " + e.getMessage());
                }


            }
        }


        // When the loop ends, close the UDP socket
        socket.close();
        // System.out.println("[SERVER] socket closed in server");


    }


    /**
     * Starts or stops the server loop.
     *
     * @param state true to keep the server running, false to stop it
     */
    public void setRunning(boolean state) {
        this.running = state ;
    }




}

