package chatsystem.network;
import org.junit.Test ;
import org.junit.Before ;
import org.junit.Assert ;

import java.io.IOException;
import java.util.ArrayList;

public class UDPTests {

    private static final int TEST_PORT = 1856 ;

    @Test
    public void SendReceiveTest() throws IOException {
        ArrayList<String> receivedMessages =  new ArrayList<String>();
        UDPServer server = new UDPServer(TEST_PORT) ;
        server.addObserver(new UDPServer.Observer() {
            @Override
            public void handleUDPMessage(UDPMessage msg){
                System.out.println("received " + msg.content);
                receivedMessages.add(msg.content);
            }
        }) ;
        server.start();

        UDPClient.broadcastAll("alice", TEST_PORT);
        UDPClient.broadcastAll("bob", TEST_PORT);
    }
}
