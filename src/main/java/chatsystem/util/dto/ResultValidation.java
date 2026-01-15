package chatsystem.util.dto;

/**
 * A Data Transfer Object (DTO) representing the outcome of a nickname validation process.
 * <p>
 * This class encapsulates the status of a nickname request (whether it is available,
 * already taken, or uninitialized) to pass this information between threads or components.
 * </p>
 */

public class ResultValidation {

    /**
     * The internal status code representing the validation result.
     * <ul>
     * <li>0: Uninitialized / Default</li>
     * <li>1: Nickname already taken</li>
     * <li>2: Nickname available</li>
     * </ul>
     */
    private final int isValid ;

    /**
     * Constructs a new ResultValidation instance with an uninitialized state.
     * Sets the internal status code to 0 by default.
     */
    public ResultValidation() {
        // Default state set to 0 (Uninitialized)
        this.isValid = 0 ;
    }

    /**
     * Constructs a new ResultValidation instance with a specific status code.
     *
     * @param isValid The status code (1 if nickname is taken, 2 if available).
     */
    public ResultValidation(int isValid) {
        this.isValid = isValid ;
    }

    /**
     * Checks if the validation result indicates that the nickname is already taken.
     *
     * @return {@code true} if the nickname is taken (status code 1), {@code false} otherwise.
     */
    public boolean isTaken()
    {
        return isValid == 1 ;
    }
}
