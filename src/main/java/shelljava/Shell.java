package shelljava;

import shelljava.commands.Command;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/*
 * Shell class (pure REPL engine, No business logic, No command-specific code, Pure input→dispatch flow)
 * Responsible for:
 * reading input
 * parsing tokens
 * dispatching commands
 * printing errors
 *  */

public class Shell {
    private final CommandRegistry registry;
    private final CommandContext context;

    public Shell(CommandRegistry registry, CommandContext context) {
        this.registry = registry;
        this.context = context;
    }

    public void start() {
        while (true) {
            printPrompt();

            String input = getUserInput();
            String[] tokens = getTokens(input);
            String commandName = tokens[0];
            String[] commandArgs = Arrays.copyOfRange(tokens, 1, tokens.length);

            // Check if it's a builtin
            Command command = registry.getCommand(commandName);
            if (command != null) {
                command.execute(commandArgs, context);
                continue;
            }

            // Search for executable in PATH
            File executable = findInPath(commandName);
            if (executable != null) {
//                context.println("executable: " + executable);
                executeExternal(executable.getAbsolutePath(), commandName, commandArgs);
                continue;
            }

            context.println(commandName + ": command not found");
        }
    }

    private File findInPath(String commandName) {
        String pathEnv = context.getEnv("PATH");
        if (pathEnv != null && !pathEnv.isEmpty()) {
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
//                    context.println(commandName + " is " + executable.getAbsolutePath());
                    return executable;
                }
            }
        }
        return null;
    }

    /**
     * Finds the executable file in the given directory.
     * On Windows, checks for .exe, .bat, .cmd, .com extensions as well.
     */
    private File findExecutable(File directory, String commandName) {

        if (isWindows()) {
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

    private boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("win");
    }

    /**
     * Executes an external program with arguments
     */
    private void executeExternal(String executablePath, String commandName, String[] args) {
        try {
            // Build command: [executable, arg1, arg2, ...]
            List<String> command = new ArrayList<>();
            command.add(executablePath);
            for (String arg : args) {
                command.add(arg);
            }

            // Create ProcessBuilder with our command
            ProcessBuilder pb = new ProcessBuilder(command);

            // Setting Working Directory:
            // Without this, the external program would run in {command} default directory - Commands using relative paths (like ./script.sh or cat ../file.txt) wouldn't work correctly
            // The child process should run in the same directory as our shell
            // This ensures relative paths in commands work as expected
            pb.directory(new File(context.getCurrentDirectory()));

            // Configure I/O stream handling
            // inheritIO() connects the child process's streams directly to our shell's streams:
            // - stdin: allows the external program to read user input
            // - stdout: program output appears immediately in the terminal
            // - stderr: error messages appear immediately in the terminal
            // This makes the external program behave as if it's part of our shell
            // What this means:
            // When the external program writes to stdout → it appears immediately in your terminal
            // When the external program writes to stderr → it appears immediately in your terminal
            // When the external program reads from stdin → it gets input from your keyboard*/
            pb.inheritIO();

            // Start the process: launches the external program
            // start() is non-blocking (asynchronous) - it returns immediately while the program runs
            // Any errors in launching (file not found, no permissions) throw IOException
            Process process = pb.start();

            // Wait for the process to complete
            // waitFor() blocks until the external program finishes execution
            // without it, our shell would continue immediately and print the next prompt while the program is still running
            // Returns the exit code of the process
            int exitCode = process.waitFor();

            // Handle (non-zero) exit codes (optional but good practice)
            // Exit codes provide information about how the program terminated:
            // - 0: success
            // - non-zero: various error conditions (program-specific)
            // Most shells don't print anything for exit codes, but store them in $?
            if (exitCode != 0) {
                // Note: many programs use them legitimately (e.g., grep returns 1
                // when no matches are found, which is not an error condition)
            }


        } catch (InterruptedException e) {
            // This occurs if our shell's thread is interrupted while waiting
            // We should restore the interrupt status and notify the user
            Thread.currentThread().interrupt();
            context.printError(commandName + ": interrupted");

        } catch (java.io.IOException e) {
            context.printError(commandName + ": cannot execute - " + e.getMessage());

        } catch (Exception e) {
            context.println(commandName + ": execution failed - " + e.getMessage());
        }
    }

    private void printPrompt() {
        context.print("$ ");
    }

    private String getUserInput() {
        Scanner scanner = new Scanner(System.in);
        return scanner.nextLine();
    }

    private String[] getTokens(String command) {
        /*
        * trim() removes only:
            leading whitespace (at the beginning), trailing whitespace (at the end)
            It does not change internal spaces.
        * split("\\s+") splits a string into tokens where one or more whitespace characters (spaces, tabs, newlines) appear.
        * */
        return command.trim().split("\\s+");
    }
}
