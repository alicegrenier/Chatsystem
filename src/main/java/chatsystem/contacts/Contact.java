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

    private boolean isOnline ;


    public Contact(String initNickname, String initIpaddress) {
        this.nickname = initNickname ;
        this.ipAddress = cleanIp(initIpaddress) ;
        this.isOnline = true ;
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
        this.ipAddress = cleanIp(ipAddress) ;
    }

    public boolean isOnline() {
        return this.isOnline ;
    }

    public void setOnline(boolean online) {
        this.isOnline = online ;
    }


    public String toString() {
        return "Nickname : " + this.nickname + " , IP address : " + this.ipAddress ;
    }

    private String cleanIp(String ip) {
        if (ip != null && ip.startsWith("/")) {
            return ip.substring(1) ;
        }
        return ip ;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false  ;
        Contact contact = (Contact) o;
        return ipAddress.equals(contact.ipAddress) ;

    }

    @Override
    public int hashCode() {
        return ipAddress.hashCode() ;
    }
}