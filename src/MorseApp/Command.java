package MorseApp;

/** The requests a client can make. Sent as an enum message, so the order is part of the protocol. */
public enum Command {
    /** Text to Morse. Followed by one string. */
    ENCODE,
    /** Morse to text. Followed by one string. */
    DECODE,
    /** Lists this connection's recent translations. No payload. */
    HISTORY
}
