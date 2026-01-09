package chatsystem.network;

import chatsystem.contacts.Contact;
import chatsystem.contacts.ContactList;

import java.net.InetAddress;
import java.util.Objects;

/**
 * UDPMessage
 */
public class UDPMessage {

    public final String content ;
    public final String senderAddress ;
    private int messageType;
    // 0 -> default code
    // 1 -> quit Chatsystem
    // 2 -> change nickname
    // 3 -> nickname


    public UDPMessage(String content, String senderAddress) {
        this.content = content ;
        this.senderAddress = senderAddress ;
        this.messageType = 0 ; // default code

    }

    public String getContent() {
        return this.content ;
    }

    public String getSenderAddress() {
        return this.senderAddress ;
    }

    public int getMessageType() {
        return this.messageType ;
    }

    public void analyzeMessageContent() {
        ContactList contacts = ContactList.getInstance() ;
        if  (this.content.equals("EXIT-CHATSYSTEM")){
            this.messageType = 1 ;
            System.out.println("[UDP-Message] message is quitting type (1)");
        } else if (contacts.hasIPAddress(this.senderAddress)) {
            this.messageType = 2 ;
            System.out.println("[UDP-Message] message is nickname changing type (2)");
        } else {
            this.messageType = 3 ;
            System.out.println("[UDP-Message] message is nickname type (3)");
        }
    }

    public Contact getContact() {
        return new Contact(this.content, this.senderAddress) ;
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
