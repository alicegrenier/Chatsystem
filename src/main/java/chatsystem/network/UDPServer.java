package chatsystem.network;

import java.io.IOException;
import java.lang.* ;
import java.net.*;
import java.util.* ;

/**
 * UDPServer
 * Creates a UDP server that once started listens indefinitely on a given port.
 */
public class UDPServer extends Thread {

    /** UDP socket used for receiving UDP packets*/
    private DatagramSocket socket;

    /** Interface that observers of the UDP server must implement */
    public interface Observer {

        /**Method that is called each time a message is received*/
        void handleUDPMessage(UDPMessage received);
    }

    //List of Observers
    private final ArrayList<Observer> observers = new ArrayList<Observer>();

    public void addObserver(Observer observer) {
        synchronized (this.observers) {
            this.observers.add(observer);
        }
    }

    /** Boolean flag controlling the server's main loop */
    private boolean running = true ; //volatile ?


    /**
     * Constructor: initializes the UDP socket bound to a given port.
     *
     * @param port the port to use for the new socket
     * @throws SocketException if the socket cannot be created or bound to the port
     */
    public UDPServer(int port) throws SocketException {
        /*try {*/
            // InetAddress bindInterface = findInterface() ;
            // socket = new DatagramSocket(port, bindInterface);
            socket = new DatagramSocket(port);
            System.out.println("[UDP-Server] server intialized on port " + port);
       /* } catch (Exception e) {
            System.out.println("[UDP-Server] Could not find any interface");
        }*/
    }

    /**
     * Main server loop: continuously listens for incoming UDP packets
     * on a given and processes each received message.
     * If the received message equals "end", the server stops running.
     * Otherwise, it treats the message as a contact nickname and updates
     * the shared ContactList accordingly.
     */
    @Override
    public void run() {

        // Main listening loop
        while (running) {

            try {

                //New buffer
                byte[] buff = new byte[1024];

                // Prepare a packet to receive incoming data (up to 256 bytes)
                DatagramPacket packet = new DatagramPacket(buff, buff.length);

                // Wait until a packet is received (blocking call)
                socket.receive(packet);
                System.out.println("[UDP-Server] receiving packet");
                // Convert the raw bytes into a readable string
                String content = new String(packet.getData(), 0, packet.getLength());

                //System.out.println("Received : " + content) ;

                // Extract sender information
                InetAddress senderAddress = packet.getAddress();
                String senderIp = senderAddress.getHostAddress() ;

                // Create a UDPMessage object from the packet received
                UDPMessage receivedMessage = new UDPMessage(content, senderIp) ;
                System.out.println("[UDP-Server] creating UDP message");
                // Analyze message content
                receivedMessage.analyzeMessageContent();
                System.out.println("[UDP-Server] message content was analyzed");
                //Handle the received packet from the observers
                synchronized (this.observers) {
                    for (Observer obs : this.observers){
                        obs.handleUDPMessage(receivedMessage);
                        // notify
                        System.out.println("[UDP-Server] received packet handled by observer");
                    }
                }

            } catch (IOException e) {
                System.out.println("[UDP_SERVER] Exception raised while running UDPServer : " + e.getMessage());
            }
        }

        // When the loop ends, close the UDP socket
        socket.close();
        System.out.println("[UDP-Server] socket closed in server");

    }



    private InetAddress findInterface() throws SocketException, UnknownHostException {
        List<NetworkInterface> interfaces = Collections.list(NetworkInterface.getNetworkInterfaces());
        for  (NetworkInterface networkInterface : interfaces) {
            if (networkInterface.isLoopback() || !networkInterface.isUp() || networkInterface.isVirtual()) continue ;

            for (InetAddress address : Collections.list(networkInterface.getInetAddresses())) {
                if (address instanceof Inet4Address) {
                    return address ;
                }
            }
        }
        return InetAddress.getByName("0.0.0.0");
    }


    /**
     * Starts or stops the server loop.
     *
     * @param state true to keep the server running, false to stop it
     */
    public void setRunning(boolean state) {
        this.running = state ;
        System.out.println("[UDP-Server] closing server...");
        if(this.socket != null && !this.socket.isClosed()) {
            this.socket.close() ;
            System.out.println("[UDP-Server] closing socket...");
        }

    }
}

