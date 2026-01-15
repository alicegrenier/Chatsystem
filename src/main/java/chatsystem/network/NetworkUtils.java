package chatsystem.network;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;

/**
 * Utility class for retrieving network configuration details.
 * <p>
 * Provides static methods to identify the machine's identity on the local area network.
 */
public class NetworkUtils {

    /**
     * Retrieves the first valid IPv4 address of the local machine on the active network interface.
     * <p>
     * This method filters out loopback addresses (e.g., 127.0.0.1) and inactive interfaces
     * to find the actual IP used for LAN communication.
     *
     * @return The IPv4 address as a string, or "127.0.0.1" if no valid LAN IP is found.
     */
    public static String getMyLanIP() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();

                // Skip loopback interfaces (localhost) and interfaces that are currently down/inactive.
                if (iface.isLoopback() || !iface.isUp()) {
                    continue;
                }

                Enumeration<InetAddress> addresses = iface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress address = addresses.nextElement();

                    // Filter for IPv4 addresses only (ignoring IPv6 to ensure compatibility).
                    if (address instanceof Inet4Address) {
                        return address.getHostAddress();
                    }
                }
            }
        } catch (SocketException e) {
            e.printStackTrace();
        }
        // Fallback to localhost if no active LAN connection is detected.
        return "127.0.0.1";
    }
}