package util;

// A business rule was violated (the message is shown to the user)
public class RegleMetierException extends Exception {

    public RegleMetierException(String message) {
        super(message);
    }
}
