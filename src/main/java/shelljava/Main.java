package shelljava;

import shelljava.commands.CatCommand;
import shelljava.commands.EchoCommand;
import shelljava.commands.ExitCommand;
import shelljava.commands.TypeCommand;

public class Main {
    public static void main(String[] args) {
        CommandContext context = new CommandContext();
        CommandRegistry registry = new CommandRegistry();

        registerCommands(registry);

        Shell shell = new Shell(registry, context);
        shell.start();
    }

    private static void registerCommands(CommandRegistry registry) {
        registry.registerCommand(new ExitCommand());
        registry.registerCommand(new EchoCommand());
        registry.registerCommand(new TypeCommand(registry));
        registry.registerCommand(new CatCommand());
    }
}
