package chatsystem.contacts;

public class NicknameAlreadyExists extends Exception {
    private final String nickname ;

    public NicknameAlreadyExists(String nickname) {
        this.nickname = nickname ;
    }

    @Override
    public String toString() {
        return "NicknameAlreadyExists{" +
                "nickname='" + nickname + '\'' +
                '}';
    }
}
