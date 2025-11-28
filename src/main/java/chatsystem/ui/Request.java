package chatsystem.ui;

import java.util.Scanner;

public class Request {

    private static Scanner scanner = new Scanner(System.in) ;

    public static String askForANickname() {
        System.out.println("[CLIENT] Please enter your nickname : ");
        String nickname = scanner.nextLine() ;
        return nickname ;
    }

    public static String askForNextAction() {
        System.out.println("[CLIENT] If you want to change pseudonym type c or C, if you want to quit type q or Q : ");
        String action = scanner.nextLine() ;
        return action ;
    }


}
