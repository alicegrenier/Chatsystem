package chatsystem.network;
import java.io.BufferedReader;
import java.io.IOException;
import java.net.Socket ;
import java.io.PrintWriter ;
import java.io.InputStreamReader ;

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
        //On initialise les flux ici
        this.out = new PrintWriter(socket.getOutputStream(), true);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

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
                System.out.println("Erreur de lecture session : " + e.getMessage());
            }
        } finally {
            closeSession() ;
        }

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
