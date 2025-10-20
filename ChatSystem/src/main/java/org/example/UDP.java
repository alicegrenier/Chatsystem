package org.example;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.NetworkInterface

public class UDP {

    // Contact list


    /*
    * Listens for incoming messages (contacts)
    * When a contact is received, checks the contact list to see wether the nickname is available or not
    * If available, adds the contact to the contact list
    * If unavailable, displays error message
    * */
    public static class ContactEvaluation extends Runnable {
        @Override
        public void run() {
            try {
                DatagramSocket socket = new DatagramSocket(4446);
                // DatagramSocket socket = new DatagramSocket(1789);
                boolean running = true;
                byte[] buf = new byte[256];

                while (running) {
                    DatagramPacket inPacket = new DatagramPacket(buf, buf.length);
                    socket.receive(inPacket);
                    // Contact received = new Contact() ;
                    // trouver comment envoyer un objet, pas forcément un string
                    String nickNameReceived = new String(inPacket.getData(), 0, inPacket.getLength());
                    System.out.println("Nickname received : %s\n", nickNameReceived);

                    /************************* Contact list exploration **********************************/

                    // contact reconstruction
                    // Contact contactReceived = new Contact(nickNameReceived) ;



                    if (nickNameReceived.equals("end")) {
                        running = false;
                        continue;
                    }
                }
                socket.close();
            } catch (Exception e) {
                System.out.println("Problem in the server");
            }
        }
    }

    public static InetAddress constructBroadcastAddress(){
        InetAddress hostAddress = InetAddress.getHostAddress().getBroadcast() ;
        // short mask = InterfaceAddress.getNetworkPrefixLength()
        // retrieves the network which the host is on
        // NetworkInterface networkInterface = NetworkInterface.getByInetAdress(hostAddress) ;

        // checks that a network was found
        /*if (networkInterface == null) {
            System.out.println("Unreachable network") ;
            exit 1 ;
        }
        // searches through the adresses associated with this network interface
        for (InterfaceAdress)*/

        return hostAddress ;
    }

    /*
    * Sends contact information to other users
    * */
    public static void sendContact(String contact) {
        try {
            DatagramSocket socket = new DatagramSocket(4445);
            boolean running = true;
            byte[] buf = new byte[256];

            // InetAddress senderAddress = InetAddress.getByName("127.0.0.1");
            // int senderPort = 1789;

            DatagramPacket inPacket  = new DatagramPacket(buf, buf.length);

            // destinataire : adresse de broadcast
            InetAddress broadcastAddress = InetAddress.getHostAddress().getBroadcast() ;
            // InetAddress group = InetAdress.getByName("??????????????") ;

            // constructeur permettant de désigner l'hôte destinataire et son numéro de port
            DatagramPacket outPacket  = new DatagramPacket(contact.getNickname.getBytes(), contact.getNickname.length(), broadcastAddress, 4446) ;
            // DatagramPacket outPacket = new DatagramPacket(contact.getNickname.getBytes(), contact.getNickname.length(), senderAddress, senderPort);
            // DatagramPacket outPacket = new DatagramPacket(name.getBytes(), name.length(), senderAddress, senderPort);

            socket.send(outPacket);
            socket.close();

        } catch (Exception e) {
            System.out.println("exception raised in function sendContact") ;
        }
    }

    /* In the main method, start a greeter server thread
     * In the same main, use the sendName method to send several messages to the server.*/
    public static void main(String[] args) throws IOException {
        ContactEvaluation test = new ContactEvaluation();
        new Thread(test).start() ;
        // test.start();
        sendContact("Alice");
        sendContact("Claire");
        sendContact("end");
    }
}
}