package chatsystem.network;

import java.io.IOException;
import java.lang.* ;
import java.net.*;
import java.util.* ;

/**
 * A dedicated thread that listens indefinitely for incoming UDP packets on a specific port.
 * <p>
 * This class implements the Observer pattern, allowing other components (like controllers)
 * to register as listeners and react to incoming UDP messages without tight coupling.
 */
public class UDPServer extends Thread {

    /** The UDP socket used for receiving packets. */
    private DatagramSocket socket;

    /**
     * Interface to be implemented by classes that wish to be notified
     * of incoming UDP messages.
     */
    public interface Observer {

        /**
         * Called whenever a valid UDP packet is received.
         *
         * @param received The UDPMessage object.
         */
        void handleUDPMessage(UDPMessage received);
    }

    /** List of registered observers to notify upon message receipt. */
    private final ArrayList<Observer> observers = new ArrayList<>();

    /**
     * Registers a new observer to the server.
     * Synchronized to allow safe addition of observers while the server is running.
     *
     * @param observer The observer instance to add.
     */
    public void addObserver(Observer observer) {
        synchronized (this.observers) {
            this.observers.add(observer);
        }
    }

    /** Flag controlling the main execution loop. */
    private boolean running = true ; //volatile ?

    /**
     * Initializes the UDP server by binding a socket to the specified port.
     *
     * @param port The port number to listen on.
     * @throws SocketException If the socket cannot be opened or bound (e.g., port already in use).
     */
    public UDPServer(int port) throws SocketException {
        socket = new DatagramSocket(port);
    }

    /**
     * The main execution loop of the thread.
     * Continuously receives, parses, and dispatches UDP packets until stopped.
     */
    @Override
    public void run() {

        // Main listening loop.
        while (running) {

            try {
                // Buffer size of 1024 bytes is sufficient for small signaling messages.
                byte[] buff = new byte[1024];

                // Prepare a packet to receive incoming data.
                DatagramPacket packet = new DatagramPacket(buff, buff.length);

                // Blocking call: wait until a packet is received.
                socket.receive(packet);

                // Convert the raw bytes into a readable string.
                String content = new String(packet.getData(), 0, packet.getLength());

                // Extract sender's IP address.
                InetAddress senderAddress = packet.getAddress();
                String senderIp = senderAddress.getHostAddress() ;

                // Encapsulate data into a UDPMessage object.
                UDPMessage receivedMessage = new UDPMessage(content, senderIp) ;

                // Parse the message content (identify flags like #QUIT#, #CHANGE#)
                receivedMessage.analyzeMessageContent();

                // Dispatch the parsed message to all registered observers
                synchronized (this.observers) {
                    for (Observer obs : this.observers){
                        obs.handleUDPMessage(receivedMessage);
                    }
                }
            } catch (IOException e) {
                // Log errors but keep running unless explicitly stopped (or socket closed)
                System.out.println("[UDP_SERVER] Exception raised while running UDPServer : " + e.getMessage());
            }
        }
        // Cleanup: Ensure socket is closed when loop terminates
        socket.close();
    }

    /**
     * Stops the server loop and closes the socket.
     *
     * @param state Pass 'false' to stop the server.
     */
    public void setRunning(boolean state) {
        this.running = state ;

        // Closing the socket forces socket.receive() to throw an exception, breaking the blocking call
        if(this.socket != null && !this.socket.isClosed()) {
            this.socket.close() ;
        }

    }
}

