package chatsystem.network;
import java.net.* ;
import java.io.* ;

public class TCPServer {

    private ServerSocket serverSocket ;

    public void start(int port) throws IOException {
        serverSocket = new ServerSocket(port) ;
        while(true){
            new ClientHandler(serverSocket.accept()).start() ;
        }

    }

    private static class ClientHandler extends Thread {
        private Socket clientSocket ;
        private PrintWriter out ;
        private BufferedReader in ;

        public ClientHandler(Socket socket) {
            this.clientSocket = socket ;
        }

        public void run() {
            try {
                out = new PrintWriter(clientSocket.getOutputStream(), true) ;
                in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream())) ;

                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    if (".".equals(inputLine)) {
                        out.println("bye");
                        break;
                    }
                    out.println(inputLine);
                }

                in.close();
                out.close();
                clientSocket.close();
            } catch (Exception e){
                System.out.println(e) ;
            }

        }
    }

    public void stop() throws IOException {
        serverSocket.close() ;
    }

}
