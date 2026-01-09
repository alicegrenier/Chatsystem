package chatsystem.network;
import java.lang.* ;
import java.io.IOException;
import java.net.*;
import java.util.ArrayList;
import java.util.Enumeration;

/**
 * UDPClient
 * Provides utility methods to send UDP messages including broadcasting
 */
public class UDPClient {

    /** Shared UDP socket used for sending broadcast messages */
    private static DatagramSocket socket = null;

    /**
     * Sends a UDP message on the given address and port.
     */
    public static void send(InetAddress address, String message, int port) throws IOException {
        socket = new DatagramSocket() ;
        byte[] buff = message.getBytes();
        DatagramPacket packet = new DatagramPacket(buff, buff.length, address, port);
        socket.send(packet);
        socket.close();
        System.out.println("[UDP-Client] message was sent");
    }

    public static void sendLocalHost(String message, int port) throws IOException {
        UDPClient.send(InetAddress.getLocalHost(), message, port);
    }


    /**
     * Broadcasts a single message to the specified broadcast address.
     *
     * @param message  The message to send
     * @param address           The broadcast address of the network interface
     * @throws IOException      If an I/O error occurs while sending
     */
    public static void sendBroadcast(String message, InetAddress address, int port) throws IOException {

        // Create a new UDP socket
        socket = new DatagramSocket();

        // Enable broadcast mode on the socket
        socket.setBroadcast(true);

        InetAddress broadcastAddress = InetAddress.getByName("255.255.255.255");

        // Convert the message to bytes and wrap it into a UDP datagram
        byte[] buffer = message.getBytes();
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
            for (InterfaceAddress addr : networkInterface.getInterfaceAddresses()) {
                InetAddress broadcast = addr.getBroadcast();
                if (broadcast != null) {
                    broadcastList.add(broadcast);
                }
            }
        }
        return broadcastList;
    }

    /**
     * Retrieves all broadcast addresses on the local machine
     * and sends the user's nickname to each of them.
     * This effectively announces the user to all devices
     * on the local network that are listening on port 1652.
     *
     * @param message the message to broadcast
     */
    public static void broadcastAll(String message, int port) {
        try {

            // Get the list of broadcast addresses for all active interfaces
            ArrayList<InetAddress> broadcastAddresses = new ArrayList<InetAddress>(listAllBroadcastAddresses());

            // Send the nickname to every broadcast address
            for (InetAddress address : broadcastAddresses) {
                sendBroadcast(message, address, port);
            }
            System.out.println("[UDP-Client] message was broadcast");

        } catch (Exception e) {
            System.out.println("[UDP-Client] Exception raised in function broadcastAll" + e.getMessage()) ;
        }
    }

}

