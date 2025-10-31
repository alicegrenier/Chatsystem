package org.example;
import java.lang.* ;
import java.io.IOException;
import java.net.*;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Objects;

public class BroadcastingClient {
    private static DatagramSocket socket = null;

    /*
    * Broadcasts the given message to the given broadcast address
    */
    public static void broadcast(String broadcastMessage, InetAddress address) throws IOException {
        System.out.println("client broadcasting message");
        socket = new DatagramSocket();
        socket.setBroadcast(true);

        byte[] buffer = broadcastMessage.getBytes();

        DatagramPacket packet = new DatagramPacket(buffer, buffer.length, address, 4445);
        socket.send(packet);
        socket.close();
        System.out.println("client is done with broadcast");
    }

    /*
     * Iterates through all NetworkInterfaces to find their broadcast address
     * */
    public static List<InetAddress> listAllBroadcastAddresses() throws SocketException {
        List<InetAddress> broadcastList = new ArrayList<>();
        Enumeration<NetworkInterface> interfaces
                = NetworkInterface.getNetworkInterfaces();
        while (interfaces.hasMoreElements()) {
            NetworkInterface networkInterface = interfaces.nextElement();

            if (networkInterface.isLoopback() || !networkInterface.isUp()) {
                continue;
            }

            networkInterface.getInterfaceAddresses().stream()
                    .map(a -> a.getBroadcast())
                    .filter(Objects::nonNull)
                    .forEach(broadcastList::add);
        }
        return broadcastList;
    }

    /* Broadcasts message to all broadcast addresses in the list */
    public static void broadcastAll() throws IOException {
        try {
            List<InetAddress> broadcastAddresses = new ArrayList<InetAddress>(listAllBroadcastAddresses()) ;
            for (InetAddress address : broadcastAddresses) {
                broadcast("Hello", address);
            }
            socket.close();
        } catch (Exception e) {
            System.out.println("Exception raised in function broadcastAll") ;
        }
    }

    /*public void close() {
        socket.close();
    }*/
}
