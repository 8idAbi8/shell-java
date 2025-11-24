package shelljava;

/* shell environment
 * Lets commands interact with the shell state
 * Commands shouldn’t know about internal Shell logic — they operate through a well-defined context
 * */

import java.util.HashMap;
import java.util.Map;

public class CommandContext {

    private String currentDirectory;
    private final Map<String, String> env = new HashMap<>();

    public CommandContext() {
        currentDirectory = System.getProperty("user.dir");
        env.put("PATH", System.getenv("PATH"));
    }

    public String getCurrentDirectory() {
        return currentDirectory;
    }

    public void setCurrentDirectory(String path) {
        this.currentDirectory = path;
    }

    public String getEnv(String key) {
        return env.get(key);
    }

    public void setEnv(String key, String value) {
        env.put(key, value);
    }

    public void println(String text) {
        System.out.println(text);
    }

    public void print(String text) {
        System.out.print(text);
    }

    public void printError(String error) {
        System.err.println(error);
    }
}
