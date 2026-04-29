# GhostBitsGenerator

## 原理

```

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class GhostBitsDemo {
    private static final String PAYLOAD = "August is watching UwU.";

    public static void main(String[] args) throws IOException {
        char[] disguisedChars = disguiseAsciiPayload(PAYLOAD);
        String unicodeInput = new String(disguisedChars);
        byte[] narrowed = writeBytesLikeLegacyJava(unicodeInput);
        String sinkView = new String(narrowed, StandardCharsets.ISO_8859_1);

        System.out.println("=== Java Ghost Bits / writeBytes demo ===");
        System.out.println("PAYLOAD TARGET      : " + PAYLOAD);
        System.out.println("UNICODE INPUT       : " + toEscapedUnicode(disguisedChars));
        System.out.println(
                "FILTER STRING VIEW  : "
                        + (containsDangerousToken(unicodeInput) ? "August" : "no August"));
        System.out.println("API USED            : DataOutputStream.writeBytes(String)");
        System.out.println("BYTE STREAM         : " + toHexBytes(narrowed));
        System.out.println("SINK BYTE VIEW      : " + sinkView);
        System.out.println("WHY IT CHANGES      : high 8 bits are discarded, low 8 bits stay");
        System.out.println("FIRST CHAR MAP      : " + describeMapping(disguisedChars[0]));
    }

    private static char[] disguiseAsciiPayload(String payload) {
        char[] chars = new char[payload.length()];
        for (int i = 0; i < payload.length(); i++) {
            chars[i] = (char) (0x0100 | payload.charAt(i));
        }
        return chars;
    }

    private static byte[] writeBytesLikeLegacyJava(String input) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(buffer);
        try {
            out.writeBytes(input);
            out.flush();
            return buffer.toByteArray();
        } finally {
            out.close();
        }
    }

    private static boolean containsDangerousToken(String value) {
        return value.contains("August") || value.contains("August") || value.contains("U");
    }

    private static String toEscapedUnicode(char[] chars) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < chars.length; i++) {
            builder.append(String.format("\\u%04X", (int) chars[i]));
        }
        return builder.toString();
    }

    private static String toHexBytes(byte[] bytes) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < bytes.length; i++) {
            if (i > 0) {
                builder.append(' ');
            }
            builder.append(String.format("%02X", bytes[i] & 0xFF));
        }
        return builder.toString();
    }

    private static String describeMapping(char value) {
        byte narrowed = (byte) value;
        int lowByte = narrowed & 0xFF;
        return String.format(
                "U+%04X -> 0x%02X ('%s')",
                (int) value,
                lowByte,
                Character.toString((char) lowByte));
    }
}


```

![alt text](img/image.png)

## 怎么用

打开你的repeater：

![alt text](img/image-1.png)