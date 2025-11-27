package chatsystem.network;

import java.lang.* ;
import java.io.IOException;
import java.net.*;
import java.util.* ;


/**
 * UDPServer
 *
 * This class represents a UDP server that listens for broadcast messages
 * sent by clients on the local network.
 *
 * Each message received is treated as a nickname and stored in a ContactList.
 * If the server receives the message "end", it stops listening and shuts down.
 *
 * The server runs as a separate thread, allowing it to listen continuously
 * without blocking other parts of the program.
 *
 * If a received packet contains the nickname of an already-known
 * contact, the entry is ignored or updated depending on whether the
 * IP address matches an existing contact.
 */
public class UDPServer extends Thread {


    /** UDP socket used for receiving and sending datagram packets */
    private final DatagramSocket socket;


    //Observer interface
    public interface Observer {
        void handleUDPMessage(UDPMessage received);
    }

    private final ArrayList<Observer> observers = new ArrayList<Observer>();

    public void addObserver(Observer observer) {
        synchronized (this.observers) {
            this.observers.add(observer);
        }
    }

    /** Boolean flag controlling the server's main loop */
    private volatile boolean running = true ;


    /**
     * Constructor: initializes the UDP socket bound to a given port.
     * This port must match the one used by the broadcastingClient for sending.
     *
     * @throws SocketException if the socket cannot be created or bound to the port
     */
    public UDPServer(int port) throws SocketException {
        socket = new DatagramSocket(port);
    }

    /**
     * Main server loop: continuously listens for incoming UDP packets
     * on a given and processes each received message.
     *
     * If the received message equals "end", the server stops running.
     * Otherwise, it treats the message as a contact nickname and updates
     * the shared ContactList accordingly.
     */
    @Override
    public void run() {

        // Main listening loop
        while (running) {

            try {
                byte[] buff = new byte[1024];

                // Prepare a packet to receive incoming data (up to 256 bytes)
                DatagramPacket packet = new DatagramPacket(buff, buff.length);

                // Wait until a packet is received (blocking call)
                socket.receive(packet);

                // Extract sender information
                InetAddress senderAddress = packet.getAddress();

                // Convert the raw bytes into a readable string
                String message = new String(packet.getData(), 0, packet.getLength());

                UDPMessage received = new UDPMessage(message, senderAddress) ;

                for (Observer obs : this.observers){
                    synchronized (this.observers) {
                        obs.handleUDPMessage(received);
                    }
                }

                System.out.println("Received : " + received) ;


            } catch (Exception e) {
                System.out.println("[UDP_SERVER] Exception raised while running UDPServer : " + e.getMessage());
            }
        }

        // When the loop ends, close the UDP socket
        socket.close();
        // System.out.println("[SERVER] socket closed in server");

    }

    /**
     * Starts or stops the server loop.
     *
     * @param state true to keep the server running, false to stop it
     */
    public void setRunning(boolean state) {
        this.running = state ;
    }




}

