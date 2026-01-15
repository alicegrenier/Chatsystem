package chatsystem.network;
import java.lang.* ;
import java.io.IOException;
import java.net.*;
import java.util.ArrayList;
import java.util.Enumeration;

/**
 * Utility class for sending UDP datagrams.
 * <p>
 * This class provides static methods to send unicast messages and broadcast messages
 * for discovering or announcing presence on the local network.
 */
public class UDPClient {

    /** UDP socket used for sending broadcast messages */
    private static DatagramSocket socket = null;

    /**
     * Sends an unicast UDP message to a specific IP address and port.
     * <p>
     * A temporary socket is created and closed for each transmission.
     * </p>
     * @param address The destination IP address.
     * @param message The text message to send.
     * @param port    The destination port.
     * @throws IOException If the socket cannot be opened or the packet cannot be sent.
     */
    public static void send(InetAddress address, String message, int port) throws IOException {
        socket = new DatagramSocket() ;
        byte[] buff = message.getBytes();
        DatagramPacket packet = new DatagramPacket(buff, buff.length, address, port);
        socket.send(packet);
        socket.close();
    }

    /**
     * Broadcasts a single message to a specific broadcast address.
     * <p>
     * Explicitly enables the `SO_BROADCAST` option on the socket to allow transmission.
     * </p>
     * @param message The message to send.
     * @param address The specific broadcast address of a network interface.
     * @param port    The destination port (usually the discovery port e.g. UDPServer port).
     * @throws IOException If an I/O error occurs while sending.
     */
    public static void sendBroadcast(String message, InetAddress address, int port) throws IOException {

        // Create a new UDP socket.
        socket = new DatagramSocket();

        // Enable broadcast mode on the socket (required for 255.255.255.255 traffic).
        socket.setBroadcast(true);

        // Convert the message to bytes and wrap it into a UDP datagram.
        byte[] buffer = message.getBytes();
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length, address, port);

        // Send the UDP packet to the given broadcast address.
        socket.send(packet);

        // Close the socket immediately after sending to release the port.
        socket.close();
    }

    /**
     * Scans all available network interfaces on the machine
     * and collects their corresponding broadcast addresses.
     *
     * @return A list of {@link InetAddress} objects representing valid broadcast addresses.
     * @throws SocketException If a network error occurs during interface enumeration.
     */
    public static ArrayList<InetAddress> listAllBroadcastAddresses() throws SocketException {
        ArrayList<InetAddress> broadcastList = new ArrayList<>();

        // Get all active network interfaces (e.g., Wi-Fi, Ethernet)
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();

        while (interfaces.hasMoreElements()) {
            NetworkInterface networkInterface = interfaces.nextElement();

            // Skip loopback (127.0.0.1) and inactive/down interfaces.
            if (networkInterface.isLoopback() || !networkInterface.isUp()) {
                continue;
            }

            // Iterate over IP addresses assigned to this interface to find the broadcast address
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
     * Broadcasts a message to all discovered broadcast addresses on the machine.
     * <p>
     * This ensures the message reaches other users regardless of which network interface
     * (Wi-Fi, Ethernet, etc.) connects them. This is typically used for presence announcements.
     *
     * @param message The message to broadcast (e.g., nickname announcement).
     * @param port    The port to broadcast to.
     */
    public static void broadcastAll(String message, int port) {
        try {
            // Retrieve all valid broadcast addresses from active interfaces.
            ArrayList<InetAddress> broadcastAddresses = new ArrayList<>(listAllBroadcastAddresses());

            // Sequentially send the message to every broadcast address found.
            for (InetAddress address : broadcastAddresses) {
                sendBroadcast(message, address, port);
            }
        } catch (Exception e) {
            System.out.println("[UDP-Client] Exception raised in function broadcastAll" + e.getMessage()) ;
        }
    }
}

