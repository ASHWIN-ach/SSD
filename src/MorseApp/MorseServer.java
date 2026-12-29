package MorseApp;

import App.*;
import java.io.IOException;
import java.util.*;

/** Serves translation requests and keeps a history for each connection. */
public class MorseServer extends Server {

    /** Longest accepted input, which keeps replies within the channel's string limit. */
    public static final int MAX_LENGTH = 2000;
    /** Number of translations remembered. */
    public static final int HISTORY_SIZE = 5;

    private final Translator translator = new MorseCodec();

    @Override
    public void applyLogic(DataChannel channel) throws IOException, ErrorReportException {
        Deque<String> history = new ArrayDeque<>();   // local, so clients never share it

        while (true) {
            try {
                Command command = channel.receiveEnum(Command.class, "command");
                if (command == Command.HISTORY)
                    sendHistory(channel, history);
                else
                    translate(channel, command, history);
            } catch (ProtocolViolationException e) {
                outputln(e.getMessage());   // carry on with the next request
            }
        }
    }

    private void translate(DataChannel channel, Command command, Deque<String> history)
            throws IOException, ProtocolViolationException, ErrorReportException {
        String input = channel.receiveString("text to translate");
        if (input.length() > MAX_LENGTH) {
            channel.sendErrorMessage("Input is longer than " + MAX_LENGTH + " characters");
            return;
        }
        try {
            String result = command == Command.ENCODE ? translator.encode(input) : translator.decode(input);
            if (history.size() == HISTORY_SIZE)
                history.removeFirst();
            history.addLast(input + " => " + result);
            channel.sendString(result);
        } catch (IllegalArgumentException e) {
            channel.sendErrorMessage(e.getMessage());
        }
    }

    private void sendHistory(DataChannel channel, Deque<String> history)
            throws IOException, ProtocolViolationException {
        channel.sendInt(history.size());
        for (String entry : history)
            channel.sendString(entry);
    }
}
