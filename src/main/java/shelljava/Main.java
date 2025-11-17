package shelljava;

import shelljava.commands.EchoCommand;
import shelljava.commands.ExitCommand;

public class Main {
    public static void main(String[] args) throws Exception {
        CommandContext context = new CommandContext();
        CommandRegistry registry = new CommandRegistry();

        registry.registerCommand(new ExitCommand());
        registry.registerCommand(new EchoCommand());

        Shell shell = new Shell(registry, context);
        shell.start();
    }
}
