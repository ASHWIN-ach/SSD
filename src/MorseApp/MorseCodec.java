package MorseApp;

import java.util.*;

/** International Morse code. Letters are separated by a space, words by " / ". */
public class MorseCodec implements Translator {

    private static final String SYMBOLS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789.,?'!/()&:;=+-\"@";
    private static final String[] CODES = (
            ".- -... -.-. -.. . ..-. --. .... .. .--- -.- .-.. -- -. --- .--. --.- .-. ... - ..- ...- .-- -..- -.-- --.. "
            + "----- .---- ..--- ...-- ....- ..... -.... --... ---.. ----. "
            + ".-.-.- --..-- ..--.. .----. -.-.-- -..-. -.--. -.--.- .-... ---... -.-.-. -...- .-.-. -....- .-..-. .--.-.").split(" ");

    private final Map<Character, String> toCode = new HashMap<>();
    private final Map<String, Character> toSymbol = new HashMap<>();

    /** Builds both lookup tables. */
    public MorseCodec() {
        for (int i = 0; i < CODES.length; i++) {
            toCode.put(SYMBOLS.charAt(i), CODES[i]);
            toSymbol.put(CODES[i], SYMBOLS.charAt(i));
        }
    }

    @Override
    public String encode(String text) {
        requireContent(text);
        List<String> words = new ArrayList<>();
        for (String word : text.strip().toUpperCase(Locale.ROOT).split("\\s+")) {
            List<String> letters = new ArrayList<>();
            for (char c : word.toCharArray()) {
                String code = toCode.get(c);
                if (code == null)
                    throw new IllegalArgumentException("Unsupported character: " + c);
                letters.add(code);
            }
            words.add(String.join(" ", letters));
        }
        return String.join(" / ", words);
    }

    @Override
    public String decode(String morse) {
        requireContent(morse);
        List<String> words = new ArrayList<>();
        for (String word : morse.strip().split("\\s*/\\s*")) {
            StringBuilder letters = new StringBuilder();
            for (String code : word.split("\\s+")) {
                Character c = toSymbol.get(code);
                if (c == null)
                    throw new IllegalArgumentException("Unknown Morse sequence: '" + code + "'");
                letters.append(c.charValue());
            }
            words.add(letters.toString());
        }
        return String.join(" ", words);
    }

    private void requireContent(String s) {
        if (s == null || s.isBlank())
            throw new IllegalArgumentException("Input is empty");
    }
}
