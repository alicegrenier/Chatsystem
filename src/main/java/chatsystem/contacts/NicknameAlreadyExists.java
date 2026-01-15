package chatsystem.contacts;

/**
 * Custom exception thrown when attempting to use a nickname that is already used.
 * This ensures nickname uniqueness within the active user list.
 */
public class NicknameAlreadyExists extends Exception {

    /** The specific nickname that caused the conflict. */
    private final String nickname ;

    /**
     * Constructs a new exception with the conflicting nickname.
     *
     * @param nickname The nickname that is already in use.
     */
    public NicknameAlreadyExists(String nickname) {
        this.nickname = nickname ;
    }

    /**
     * Returns a string representation of the exception details.
     *
     * @return A formatted string containing the conflicting nickname.
     */
    @Override
    public String toString() {
        return "NicknameAlreadyExists{" +
                "nickname='" + nickname + '\'' +
                '}';
    }
}
