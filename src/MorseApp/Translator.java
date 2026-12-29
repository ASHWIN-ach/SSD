package MorseApp;

/** A two-way text translator. */
public interface Translator {
    /**
     * @param text plain text
     * @return the encoded form
     * @throws IllegalArgumentException if the text cannot be encoded
     */
    String encode(String text);

    /**
     * @param code encoded text
     * @return the plain text
     * @throws IllegalArgumentException if the code cannot be decoded
     */
    String decode(String code);
}
