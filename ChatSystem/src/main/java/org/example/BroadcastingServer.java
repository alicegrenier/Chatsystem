package org.example;
import java.lang.* ;
import java.io.IOException;
import java.net.*;
import java.util.* ;

public class BroadcastingServer extends Thread {

    private DatagramSocket socket;
    private boolean running;
    private byte[] buf = new byte[256];

    public BroadcastingServer() throws IOException {
        socket = new DatagramSocket(4445);
    }

    @Override
    public void run() {

        try {
            running = true;

            while (running) {
                System.out.println("server listening");
                DatagramPacket packet = new DatagramPacket(buf, buf.length);
                socket.receive(packet);

                InetAddress address = packet.getAddress();
                int port = packet.getPort();
                packet = new DatagramPacket(buf, buf.length, address, port);
                System.out.println("retreiving received packet");
                String received = new String(packet.getData(), 0, packet.getLength());
                System.out.println("Message received : " + received);

                if (received.equals("Hello")) {
                    System.out.println("closing server");
                    running = false;
                    continue;
                }
                System.out.println("sending packet");
                socket.send(packet);
            }
            System.out.println("closing socket");
            socket.close();
        } catch (Exception e) {
            System.out.println("Exception raised while running BroadcastingServer");
        }

    }
}
