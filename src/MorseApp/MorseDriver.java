package MorseApp;

import App.Application;
import App.Server;
import java.io.IOException;

/** Starts a server and one client on this machine. */
public class MorseDriver {
    /**
     * @param args not used
     * @throws IOException if the connection fails
     */
    public static void main(String[] args) throws IOException {
        Server server = new MorseServer().start(Application.DEFAULT_PORT, true);
        new MorseClient().start(null, Application.DEFAULT_PORT);
        server.stop();
    }
}
