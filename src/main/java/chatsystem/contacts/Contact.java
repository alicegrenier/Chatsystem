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


    public Contact(String initNickname, String initIpaddress) {
        this.nickname = initNickname ;
        this.ipAddress = cleanIp(initIpaddress) ;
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
        if (o == null || getClass() != o.getClass()) {
            return false  ;
        } else {
            Contact contact = (Contact) o;
            return this.nickname.equals(contact.nickname) && this.ipAddress.equals(contact.ipAddress) ;
        }
    }

    @Override
    public int hashCode() {
        int result = this.nickname.hashCode();
        result = 56 * result + this.ipAddress.hashCode();
        return result;
    }
}