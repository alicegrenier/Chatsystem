package org.example;
import java.lang.* ;
import java.io.IOException;
import java.net.*;


public class UDP {

    // Contact list


    /*
    * Listens for incoming messages (contacts)
    * When a contact is received, checks the contact list to see wether the nickname is available or not
    * If available, adds the contact to the contact list
    * If unavailable, displays error message
    * */
    public static class ContactEvaluation implements Runnable {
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
                    System.out.println("Nickname received : " + nickNameReceived);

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

    public static InetAddress constructBroadcastAddress() throws IOException {
        InetAddress broadcast = null;
        try {
            broadcast = InetAddress.getByName("127.0.0.1");
            // local host address
            InetAddress hostAddress = InetAddress.getLocalHost();
            System.out.println("hostAddress récupérée : " + hostAddress.getHostAddress());
            NetworkInterface networkInterface = NetworkInterface.getByInetAddress(hostAddress);
            System.out.println("network interface récupérée");

            for (InterfaceAddress interfaceAddress : networkInterface.getInterfaceAddresses()) {
                System.out.println("on entre dans le for");
                InetAddress address = interfaceAddress.getAddress() ;
                System.out.println("adresse interface courante : " + address.getHostAddress());

                // We ignore IPv6 addresses
                if (address instanceof Inet4Address) {
                    System.out.println("IP address : " + address.getHostAddress());
                    System.out.println("Network mask : " + interfaceAddress.getNetworkPrefixLength());

                    broadcast = interfaceAddress.getBroadcast() ;

                    if (broadcast != null) {
                        System.out.println("Broadcast @ : " + broadcast.getHostAddress());
                    } else { // if null, we calculate it (for now we only say it's null
                        System.out.println("broadcast = null");
                    }

                }
            }
        } catch (Exception e) {
            System.out.println("Problem during broadcast address construction");
        }

        return broadcast ;
    }

    /*
    * Sends contact information to other users
    * */
    public static void sendContact(String contact) {
        try {
            DatagramSocket socket = new DatagramSocket(4445);
            boolean running = true;
            byte[] buf = new byte[256];

            DatagramPacket inPacket  = new DatagramPacket(buf, buf.length);

            // constructeur permettant de désigner l'hôte destinataire et son numéro de port
            InetAddress broadcastAddress = constructBroadcastAddress() ;
            DatagramPacket outPacket  = new DatagramPacket(contact.getBytes(), contact.length(), broadcastAddress, 4446) ;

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
