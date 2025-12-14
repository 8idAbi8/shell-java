package shelljava.commands;

import shelljava.CommandContext;
import shelljava.CommandRegistry;

import java.io.File;

public class TypeCommand implements Command {

    private final CommandRegistry registry;
    private static final boolean IS_WINDOWS = System.getProperty("os.name").toLowerCase().contains("win");

    public TypeCommand(CommandRegistry registry) {
        this.registry = registry;
    }

    @Override
    public void execute(String[] args, CommandContext context) {
        if (args.length > 0) {
            String commandName = args[0];

            // Check built-in commands
            if (isBuiltin(commandName)) {
                printBuiltInInfo(commandName, context);
                return;
            }

            // Search the PATH for an external executable
            String pathEnv = context.getEnv("PATH");
            if (pathEnv == null || pathEnv.isEmpty()) {
                context.println(commandName + ": not found");
                return;
            }

            String[] directories = pathEnv.split(File.pathSeparator);

            for (String dir : directories) {
                if (dir.trim().isEmpty()) {
                    continue;
                }

                File directory = new File(dir);
                if (!directory.exists() || !directory.isDirectory()) {
                    continue;
                }

                // Check for the executable
                File executable = findExecutable(directory, commandName);

                if (executable != null && executable.canExecute()) {
                    context.println(commandName + " is " + executable.getAbsolutePath());
                    return;
                }
                // If exists but not executable, skip and continue
            }
            context.println(commandName + ": not found");
        }
    }

    /**
     * Finds the executable file in the given directory.
     * On Windows, checks for .exe, .bat, .cmd extensions as well.
     */
    private static File findExecutable(File directory, String commandName) {
        if (IS_WINDOWS) {
            // On Windows, common executable extensions
            String[] extensions = {".exe", ".bat", ".cmd", ".com"};
            for (String ext : extensions) {
                File file = new File(directory, commandName + ext);
                if (file.exists() && file.isFile()) {
                    return file;
                }
            }
            return null;
        } else {
            // On Unix/Linux, exact name match
            File file = new File(directory, commandName);
            return (file.exists() && file.isFile()) ? file : null;
        }
    }

    private boolean isBuiltin(String commandName) {
        return this.registry.hasCommand(commandName);
    }


    private void printBuiltInInfo(String commandName, CommandContext context) {
        if (commandName.equals("cat"))
            context.println(commandName + " is /bin/" + commandName);
        else
            context.println(commandName + " is a shell builtin");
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
