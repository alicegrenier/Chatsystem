package chatsystem.contacts;

public class IPAddressAlreadyAssigned extends Exception{
    private String ipAddress;

    public IPAddressAlreadyAssigned(String ipAddress){
        this.ipAddress = ipAddress;
    }

    @Override
    public String toString() {
        return "IPAddressAlreadyAssigned{" +
                "ipAddress='" + ipAddress + '\'' +
                '}';
    }
}
