package shelljava;

/* shell environment
 * Lets commands interact with the shell state
 * Commands shouldn’t know about internal Shell logic — they operate through a well-defined context
 * */

public class CommandContext {

    private String currentDirectory = System.getProperty("user.dir");

    public String getCurrentDirectory() {
        return currentDirectory;
    }

    public void setCurrentDirectory(String path) {
        this.currentDirectory = path;
    }

    public void println(String text) {
        System.out.println(text);
    }

    public void print(String text) {
        System.out.print(text);
    }
}
