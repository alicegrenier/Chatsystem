package chatsystem.network;

import java.net.InetAddress;

public class UDPMessage {

    public final String content ;
    public final InetAddress senderAddress ;

    public UDPMessage(String content, InetAddress senderAddress) {
        this.content = content ;
        this.senderAddress = senderAddress ;
    }
}
