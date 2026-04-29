package burp.ghostbits;

public class NonAsciiInputException extends IllegalArgumentException {
    public NonAsciiInputException(String message) {
        super(message);
    }
}
