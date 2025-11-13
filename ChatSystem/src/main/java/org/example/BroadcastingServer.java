package org.example;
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
 */
public class BroadcastingServer extends Thread {

    /** UDP socket used for receiving and sending datagram packets */
    private DatagramSocket socket;

    /** Boolean flag controlling teh server's main loop */
    private boolean running ;

    /** Buffer used to store incoming packet data */
    private byte[] buf = new byte[256];

    /** Reference to the list of contacts discovered */
    public ContactList theContactList ;

    /** List of pseudonyms only */
    // public ArrayList<String> namesList ;

    /**
     * Constructor: initializes the UDP socket bound to port 1652.
     * This port must match the one used by the broadcastingClient for sending.
     *
     * @throws IOException if the socket cannot be opened or bound to the port
     */
    public BroadcastingServer() throws IOException {
        socket = new DatagramSocket(1652);
        // namesList = new ArrayList<String>() ;
    }

    /**
     * Adds a new contact (identified by the received nickname)
     * to the global ContactList singleton instance.
     *
     * @param contactNickname The nickname of the contact to be added
     * @return The updated ContactList instance containing all known contacts
     */
    public synchronized static ContactList receiveContact(String contactNickname, String contactIpAddress) {
        // Retrieve the single instance of ContactList
        ContactList contactList = ContactList.getInstance() ;

        // List of nicknames in the contact list
        ArrayList<String> namesList = new ArrayList<String>() ;

        // List of IP addresses in the contact list
        ArrayList<String> ipAddressesList = new ArrayList<String>() ;

        // Adds nicknames in the names list
        // Adds ip addresses in the list
        for (Contact currentContact : contactList.getContactList()) {
            namesList.add(currentContact.getNickname()) ;
            ipAddressesList.add(currentContact.getIpAddress()) ;
        }

        // Create a new Contact object with the received nickname
        Contact contact = new Contact(contactNickname, contactIpAddress) ;

        if (namesList.contains(contact.getNickname())) {
            // Contact already in the list
            System.out.println("Contact " + contact.getNickname() + " is already in list") ;

        } else if (ipAddressesList.contains(contact.getIpAddress())) {
            // Contact already in the list under a different pseudonym

            // Retrieve old contact
            Contact oldContact = contactList.getByIpAddress(contact.getIpAddress()) ;
            System.out.println("Contact with IP address " + contact.getIpAddress() + " is already in list under nickname : " + oldContact.getNickname()) ;
            System.out.println("Changing pseudonym to " + contactNickname);

            // Retrieve index of old contact in contact list
            int index = contactList.indexOf(oldContact) ;

            // Replace old contact with new contact
            contactList.set(index, contact);

        } else {
            // Add the new contact to the list
            contactList.addContact(contact);
            System.out.println("Contact " + contact.getNickname() + " added to the list") ;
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
        try {
            running = true;

            // Main listening loop
            while (running) {

                // System.out.println("server listening");

                // Prepare a packet to receive incoming data (up to 256 bytes)
                DatagramPacket packet = new DatagramPacket(buf, buf.length);

                // Wait until a packet is received (blocking call)
                socket.receive(packet);

                // Extract sender information
                InetAddress senderAddress = packet.getAddress();
                int port = packet.getPort();

                // Convert the raw bytes into a readable string
                String received = new String(packet.getData(), 0, packet.getLength());

                // Special command: if "end" is received, stop the server
                if (received.equals("end")) {
                    System.out.println("closing server");
                    running = false;
                } else {
                    // Otherwise, interpret message as a nickname
                    // and update the shared contact list
                    theContactList = receiveContact(received, senderAddress.toString()) ;
                    System.out.println("Current contact list : " + theContactList.toString());

                }

                // System.out.println("sending packet");
                socket.send(packet);

            }

        } catch (Exception e) {
            // System.out.println("Exception raised while running BroadcastingServer" + e.getMessage());
            // When the loop ends, close the UDP socket
            socket.close();
        } finally {
            // When the loop ends, close the UDP socket
            socket.close();
        }

    }

}
