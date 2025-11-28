package chatsystem.network;

import java.util.Objects;

/**
 * UDPMessage
 */
public class UDPMessage {

    public final String content ;
    public final String senderAddress ;
    //public final int messageType;


    public UDPMessage(String content, String senderAddress) {
        this.content = content ;
        this.senderAddress = senderAddress ;
        //this.messageType = messageType ;
    }

    public String getContent() {
        return this.content ;
    }

    public String getSenderAddress() {
        return this.senderAddress ;
    }


    @Override
    public String toString() {
        return "UDP Message : " + "content=" + content + ", senderAddress=" + senderAddress;
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof UDPMessage) {
            UDPMessage other = (UDPMessage) o;
            return this.content.equals(other.content) && this.senderAddress.equals(other.senderAddress);
        } else {
            return false ;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.content, this.senderAddress);
    }
}
