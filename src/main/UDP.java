import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class UDP {

    // Contact list


    /*
    * Listens for incoming messages (contacts)
    * When a contact is received, checks the contact list to see wether the nickname is available or not
    * If available, adds the contact to the contact list
    * If unavailable, displays error message
    * */
    public static class ContactEvaluation extends Thread {
        @Override
        public void run() {
            try {
                DatagramSocket socket = new DatagramSocket(1789);
                boolean running = true;
                byte[] buf = new byte[256];

                while (running) {
                    DatagramPacket inPacket = new DatagramPacket(buf, buf.length);
                    socket.receive(inPacket);
                    // Contact received = new Contact() ;
                    // trouver comment envoyer un objet, pas forcément un string
                    String nickNameReceived = new String(inPacket.getData(), 0, inPacket.getLength());

                    /************************* Contact list exploration **********************************/

                    // contact reconstruction
                    Contact contactReceived = new Contact(nickNameReceived) ;



                    /* if (received.equals("end")) {
                        running = false;
                        continue;
                    }*/
                }
                socket.close();
            } catch (Exception e) {
                System.out.println("Problem in the server");
            }
        }
    }

    /*
    * Sends contact information to other users
    * */
    public static void sendContact(Contact contact) {
        try {
            DatagramSocket socket = new DatagramSocket(4445);
            boolean running = true;
            byte[] buf = new byte[256];
            DatagramPacket inPacket  = new DatagramPacket(buf, buf.length);

            InetAddress senderAddress = InetAddress.getByName("127.0.0.1");
            int senderPort = 1789;
            DatagramPacket outPacket = new DatagramPacket(contact.getNickname.getBytes(), contact.getNickname.length(), senderAddress, senderPort);
            // DatagramPacket outPacket = new DatagramPacket(name.getBytes(), name.length(), senderAddress, senderPort);
            socket.send(outPacket);
            socket.close();
        } catch (Exception e) {
            System.out.println("exception raised in function sendContact") ;
        }
    }
}