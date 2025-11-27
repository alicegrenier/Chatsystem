package chatsystem.network;
import java.lang.* ;
import java.io.IOException;
import java.net.*;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Objects;

import static chatsystem.Main.PORT;

/**
 * UDPClient
 *
 * This class is responsible for broadcasting a user's nickname
 * over the local network using UDP packets.
 * It can find all available broadcast addresses, prompt the user
 * for their nickname, and send that nickname to all devices
 * listening on a specific UDP port (1652)
 */
public class UDPClient {

    /** Shared UDP socket used for sending broadcast messages */
    private static DatagramSocket socket = null;

    /**
     * Broadcasts a single message to the specified broadcast address.
     *
     * @param broadcastMessage  The message to send (e.g., user's nickname)
     * @param address           The broadcast address of the network interface
     * @throws IOException      If an I/O error occurs while sending
     */
    public static void broadcast(String broadcastMessage, InetAddress address, int port) throws IOException {

        // Create a new UDP socket
        socket = new DatagramSocket();

        // Enable broadcast mode on the socket
        socket.setBroadcast(true);

        // Convert the message to bytes and wrap it into a UDP datagram
        byte[] buffer = broadcastMessage.getBytes();
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length, address, port);

        // Send the UDP packet to the given broadcast address
        socket.send(packet);

        // Close the socket after sending
        socket.close();
    }

    /**
     * Scans all available network interfaces on the machine
     * and collects their corresponding broadcast addresses
     *
     * @return List of InetAddress objects representing broadcast addresses
     * @throws SocketException If a network error occurs
     */
    public static ArrayList<InetAddress> listAllBroadcastAddresses() throws SocketException {
        ArrayList<InetAddress> broadcastList = new ArrayList<InetAddress>();

        // Get all active network interfaces
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();

        while (interfaces.hasMoreElements()) {
            NetworkInterface networkInterface = interfaces.nextElement();

            // Skip loopback (localhost) and inactive interfaces
            if (networkInterface.isLoopback() || !networkInterface.isUp()) {
                continue;
            }

            // For each interface, extract its broadcast address (if any)
            networkInterface.getInterfaceAddresses().stream()
                    .map(a -> a.getBroadcast())
                    .filter(Objects::nonNull)
                    .forEach(broadcastList::add);
        }
        return broadcastList;
    }

    /**
     * Retrieves all broadcast addresses on the local machine
     * and sends the user's nickname to each of them.
     * This effectively announces the user to all devices
     * on the local network that are listening on port 1652.
     *
     * @param userNickname the nickname to broadcast
     * @throws IOException if sending a broadcast packet fails
     */
    public static void broadcastAll(String userNickname) throws IOException {
        try {

            // Get the list of broadcast addresses for all active interfaces
            ArrayList<InetAddress> broadcastAddresses = new ArrayList<InetAddress>(listAllBroadcastAddresses());

            // Send the nickname to every broadcast address
            for (InetAddress address : broadcastAddresses) {
                broadcast(userNickname, address, PORT);
            }

        } catch (Exception e) {
            System.out.println("[CLIENT] Exception raised in function broadcastAll" + e.getMessage()) ;
        }
    }


    /**
     * Releases resources associated with the client.
     * Closes the UDP socket (if open) and the input scanner.
     */
    public void close() {

        // Close the socket (in case it was still open)
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }
}

