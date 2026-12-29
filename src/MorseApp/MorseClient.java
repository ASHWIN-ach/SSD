package MorseApp;

import App.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.Scanner;

/** Menu driven client for the Morse code server. */
public class MorseClient extends Client {

    @Override
    public void applyLogic(DataChannel channel) throws IOException, ProtocolViolationException, ErrorReportException {
        while (true) {
            int choice = showMenu(new String[]{"Text to Morse", "Morse to text", "Encode a text file", "History", "Quit"});
            try {
                switch (choice) {
                    case 1 -> request(channel, Command.ENCODE, ask("Text:"));
                    case 2 -> request(channel, Command.DECODE, ask("Morse (use / between words):"));
                    case 3 -> encodeFile(channel, ask("File path:"));
                    case 4 -> showHistory(channel);
                    default -> { return; }
                }
            } catch (ErrorReportException e) {
                outputln("Error: " + e.getMessage());
            }
        }
    }

    private String ask(String question) {
        outputln(question);
        outputPrompt();
        return new Scanner(System.in).nextLine();
    }

    private void request(DataChannel channel, Command command, String input)
            throws IOException, ProtocolViolationException, ErrorReportException {
        if (input.length() > MorseServer.MAX_LENGTH) {
            outputln("Error: input is too long");
            return;
        }
        channel.sendEnum(command);
        channel.sendString(input);
        outputln(channel.receiveString("translation"));
    }

    private void encodeFile(DataChannel channel, String path)
            throws IOException, ProtocolViolationException, ErrorReportException {
        String text;
        try {
            text = Files.readString(Path.of(path));
        } catch (IOException | InvalidPathException e) {
            outputln("Error: could not read " + path);
            return;
        }
        request(channel, Command.ENCODE, text);
    }

    private void showHistory(DataChannel channel)
            throws IOException, ProtocolViolationException, ErrorReportException {
        channel.sendEnum(Command.HISTORY);
        int count = channel.receiveInt("history size");
        if (count == 0)
            outputln("No history yet");
        for (int i = 0; i < count; i++)
            outputln(channel.receiveString("history entry"));
    }
}
