package chatsystem.contacts;

/**
 * Contact
 * Represents a single contact (user) in the local network.
 * Each Contact object stores a nickname and an IP address that uniquely identify the user.
 */
public class Contact {

    /** The nickname that identifies this contact */
    private String nickname ;

    /** unique identifier for the contact (IP address) */
    private String ipAddress ;


    public Contact(String init_nickname, String init_ipaddress) {
        this.nickname = init_nickname ;
        this.ipAddress = init_ipaddress ;
    }


    public String getNickname() {
        return this.nickname ;
    }


    public String getIpAddress() {
        return this.ipAddress ;
    }


    public void setNickname(String nickname) {
        this.nickname = nickname ;
    }


    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress ;
    }


    public String toString() {
        return "Nickname : " + this.nickname + " , IP address : " + this.ipAddress ;
    }
}