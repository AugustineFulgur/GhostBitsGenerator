package burp.ghostbits;

public class GhostBitsEncoder {
    public String encodeAsciiToGhostBits(String asciiText) {
        if (asciiText == null) {
            throw new IllegalArgumentException("Input must not be null.");
        }

        StringBuilder out = new StringBuilder(asciiText.length());
        for (int i = 0; i < asciiText.length(); i++) {
            char ch = asciiText.charAt(i);
            if (ch > 0x7F) {
                throw new NonAsciiInputException(
                    "Selection contains non-ASCII characters. Only ASCII is supported."
                );
            }
            out.append((char) (0x0100 | ch));
        }
        return out.toString();
    }
}
