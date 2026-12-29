package MorseApp;

import App.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;

/** Black box tests of the server, using only the protocol. */
class MorseServerTest extends ServerTest {

    @BeforeAll
    static void beforeAll() throws IOException {
        startServer(new MorseServer());
    }

    private String request(Command command, String input) throws Exception {
        channel.sendEnum(command);
        channel.sendString(input);
        return channel.receiveString("result");
    }

    @Test
    void encodes() throws Exception {
        assertEquals("... --- ...", request(Command.ENCODE, "sos"));
        assertEquals(".... .. / .---- ..---", request(Command.ENCODE, "  Hi   12 "));
    }

    @Test
    void decodes() throws Exception {
        assertEquals("SOS OK", request(Command.DECODE, "... --- ... / --- -.-"));
    }

    @Test
    void reportsBadInputAndCarriesOn() throws Exception {
        assertThrows(ErrorReportException.class, () -> request(Command.ENCODE, "#"));
        assertThrows(ErrorReportException.class, () -> request(Command.DECODE, "........."));
        assertThrows(ErrorReportException.class, () -> request(Command.ENCODE, ""));
        assertThrows(ErrorReportException.class,
                () -> request(Command.ENCODE, "a".repeat(MorseServer.MAX_LENGTH + 1)));
        assertEquals(".", request(Command.ENCODE, "e"));
    }

    @Test
    void rejectsWrongTypeAndRecovers() throws Exception {
        assertThrows(ProtocolViolationException.class, () -> channel.sendDouble(1.0));
        channel.sendEnum(Command.ENCODE);
        assertThrows(ProtocolViolationException.class, () -> channel.sendInt(1));
        assertEquals("-", request(Command.ENCODE, "t"));
    }

    @Test
    void keepsOnlyRecentHistory() throws Exception {
        for (int i = 0; i <= MorseServer.HISTORY_SIZE; i++)
            request(Command.ENCODE, String.valueOf(i));
        channel.sendEnum(Command.HISTORY);
        assertEquals(MorseServer.HISTORY_SIZE, channel.receiveInt("size"));
        assertEquals("1 => .----", channel.receiveString("entry"));
        for (int i = 1; i < MorseServer.HISTORY_SIZE; i++)
            channel.receiveString("entry");
    }
}
