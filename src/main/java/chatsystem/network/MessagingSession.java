package chatsystem.network;
import java.io.BufferedReader;
import java.io.IOException;
import java.net.Socket ;
import java.io.PrintWriter ;
import java.io.InputStreamReader ;

/**
 * MessagingSession class is responsible handling a messaging session between two users in a separate thread.
 * It is created either by TCPClient or TCPServer when new connections are initialized.
 * MessagingSession handles messages received and sent by users during a messaging session.
 */
public class MessagingSession extends Thread{

    private Socket socket ;
    private MessageListener listener ;
    private PrintWriter out ;
    private BufferedReader in;
    private volatile boolean isRunning = true ;

    //Constructor taking an already connected MessagingSession
    public MessagingSession(Socket socket, MessageListener listener) throws IOException {
        this.socket = socket ;
        this.listener = listener ;
        //Initializing messages flows here
        this.out = new PrintWriter(socket.getOutputStream(), true);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

    //Setting a correct listener for the session (What to do when receiving a message, when the session is closed)
    public void setListener(MessageListener listener) {
        this.listener = listener;
    }

    @Override
    public void run() {
        try {
            String message ;

            while(isRunning && (message = in.readLine()) != null) {
                if (listener != null) {
                    listener.onMessageReceived(message);
                }
            }

        } catch (IOException e) {
            if(isRunning) {
                System.out.println("Error during session : " + e.getMessage());
            }
        } finally {
            closeSession() ;
        }

    }

    public Socket getSocket() {
        return this.socket;
    }

    public void sendMessage(String message) {
            out.println(message) ;
    }

    public void closeSession() {
        isRunning = false ;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
            //Properly closing messages flows
            if(out != null) out.close();
            if(in != null) in.close();
            if (listener != null) {
                listener.onConnectionClosed();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
