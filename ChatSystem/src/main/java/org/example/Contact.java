package org.example;

public class Contact {

    private String nickname ;
    // private int unique_identifier ;

    public Contact(String init_nickname) {
        this.nickname = init_nickname ;
    }

    public String getNickname() {
        return this.nickname ;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname ;
    }

    public String toString() {
        return this.nickname ;
    }
}