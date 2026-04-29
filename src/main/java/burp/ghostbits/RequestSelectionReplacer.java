package burp.ghostbits;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class RequestSelectionReplacer {
    private final GhostBitsEncoder encoder;

    public RequestSelectionReplacer(GhostBitsEncoder encoder) {
        if (encoder == null) {
            throw new IllegalArgumentException("Encoder must not be null.");
        }
        this.encoder = encoder;
    }

    public byte[] replaceSelection(byte[] requestBytes, int selectionStart, int selectionEnd) {
        if (requestBytes == null) {
            throw new IllegalArgumentException("Request bytes must not be null.");
        }
        if (selectionStart < 0 || selectionEnd < selectionStart || selectionEnd > requestBytes.length) {
            throw new IllegalArgumentException("Invalid selection range.");
        }

        String selectedAscii = readAsciiSelection(requestBytes, selectionStart, selectionEnd);
        String ghostBits = encoder.encodeAsciiToGhostBits(selectedAscii);
        byte[] replacementBytes = ghostBits.getBytes(StandardCharsets.UTF_8);

        byte[] prefix = Arrays.copyOfRange(requestBytes, 0, selectionStart);
        byte[] suffix = Arrays.copyOfRange(requestBytes, selectionEnd, requestBytes.length);

        byte[] result = new byte[prefix.length + replacementBytes.length + suffix.length];
        System.arraycopy(prefix, 0, result, 0, prefix.length);
        System.arraycopy(replacementBytes, 0, result, prefix.length, replacementBytes.length);
        System.arraycopy(suffix, 0, result, prefix.length + replacementBytes.length, suffix.length);
        return result;
    }

    private String readAsciiSelection(byte[] requestBytes, int start, int end) {
        char[] chars = new char[end - start];
        for (int i = start; i < end; i++) {
            int value = requestBytes[i] & 0xFF;
            if (value > 0x7F) {
                throw new NonAsciiInputException(
                    "Selection contains non-ASCII bytes. Only ASCII is supported."
                );
            }
            chars[i - start] = (char) value;
        }
        return new String(chars);
    }
}
