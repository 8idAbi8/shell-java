package shelljava;

import shelljava.commands.Command;

import java.util.*;

/* Central place for command discovery
 * Responsible for:
 * registering commands
 * finding commands by name
 * listing commands (for help)
 *  */

public class CommandRegistry {

    private final Map<String, Command> commands = new HashMap<>();

    public void registerCommand(Command command) {
        commands.put(command.getName(), command);
    }

    public Command getCommand(String name) {
        return commands.get(name);
    }

    public Collection<Command> getAllCommands() {
        return commands.values();
    }

    public boolean hasCommand(String name) {
        return commands.containsKey(name);
    }
}
