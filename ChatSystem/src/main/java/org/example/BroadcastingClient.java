package org.example;
import java.lang.* ;
import java.io.IOException;
import java.net.*;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Objects;
import java.util.Scanner ;

public class BroadcastingClient {
    private static DatagramSocket socket = null;

    /*
    * Broadcasts the given message to the given broadcast address
    */
    public static void broadcast(String broadcastMessage, InetAddress address) throws IOException {
        //System.out.println("client broadcasting message");
        socket = new DatagramSocket();
        socket.setBroadcast(true);

        byte[] buffer = broadcastMessage.getBytes();
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length, address, 1652);
        socket.send(packet);
        socket.close();
        //System.out.println("client is done with broadcast");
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

    /* Retrieves given nickname from keyboard */
    public static String retrieveNickname() {
        //System.out.println("Entering retrieveNickname");
        String nickname ;
        Scanner scanner = new Scanner(System.in) ;
        System.out.println("Please enter your nickname : ");
        nickname = scanner.nextLine() ;
        System.out.println("Given nickname : " + nickname);
        scanner.close() ;
        return nickname ;
    }

    /* Broadcasts message to all broadcast addresses in the list */
    public static void broadcastAll() throws IOException {
        try {
            //System.out.println("creating broadcast list");
            List<InetAddress> broadcastAddresses = new ArrayList<InetAddress>(listAllBroadcastAddresses());
            String userNickname = userNickname = retrieveNickname() ;
            //System.out.println("entering while");
            for (InetAddress address : broadcastAddresses) {
                System.out.println("iterating in for");
                broadcast(userNickname, address);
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
