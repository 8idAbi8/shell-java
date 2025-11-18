package shelljava.commands;

import shelljava.CommandContext;
import shelljava.CommandRegistry;

public class TypeCommand implements Command {
    private final CommandRegistry registry;

    public TypeCommand(CommandRegistry registry) {
        this.registry = registry;
    }

    @Override
    public void execute(String[] args, CommandContext context) {
        if (args.length > 0) {
            String name = args[0];

            if (registry.hasCommand(name)) {
                context.println(name + " is a shell builtin");
            } else {
                context.println(name + ": not found");
            }
        }
    }

    @Override
    public String getName() {
        return "type";
    }

    @Override
    public String getDescription() {
        return "Display information about command type.";
    }
}
