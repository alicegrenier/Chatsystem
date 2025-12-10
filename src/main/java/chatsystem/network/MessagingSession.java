package chatsystem.network;
import java.io.BufferedReader;
import java.io.IOException;
import java.net.Socket ;
import java.io.PrintWriter ;
import java.io.InputStreamReader ;

public class MessagingSession extends Thread{

    Socket socket ;
    MessageListener listener ;
    PrintWriter out ;
    boolean isRunning = true ;

    //Constructor taking an already connected MessagingSession
    public MessagingSession(Socket socket, MessageListener listener) {
        this.socket = socket ;
        this.listener = listener ;
    }

    @Override
    public void run() {
        try {
            out =  new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader((new InputStreamReader(socket.getInputStream()))) ;

            String message ;

            while(isRunning && (message = in.readLine()) != null) {
                if (listener != null) {
                    listener.onMessageReceived(message);
                }
            }

        } catch (IOException e) {
            System.out.println("Erreur dans la session : " + e.getMessage());
        } finally {
            closeSession() ;
        }

    }

    public void sendMessage(String message) {
        if (out  != null) {
            out.println(message);
        }
    }

    public void closeSession() {
        isRunning = false ;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
            if (listener != null) {
                listener.onConnectionClosed();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
