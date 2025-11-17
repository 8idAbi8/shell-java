package shelljava;

import shelljava.commands.ExitCommand;

public class Main {
    public static void main(String[] args) throws Exception {
        CommandContext context = new CommandContext();
        CommandRegistry registry = new CommandRegistry();

        registry.registerCommand(new ExitCommand());

        Shell shell = new Shell(registry, context);
        shell.start();
    }
}
