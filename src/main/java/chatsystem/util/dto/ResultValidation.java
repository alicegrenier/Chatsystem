package chatsystem.util.dto;
import java.util.*;

public class ResultValidation {

    private final int isValid ;

    // default value = uninitialized
    public ResultValidation() {
        this.isValid = 0 ;
    }

    // initialized
    // 1 = nickname already taken ==> refresh form
    // 2 = nickname available ==> access main window
    public ResultValidation(int isValid) {
        this.isValid = isValid ;
    }

    public boolean isTaken()
    {
        return isValid == 1 ;
    }
}
