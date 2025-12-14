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
    private final Scanner scanner;

    public Shell(CommandRegistry registry, CommandContext context) {
        this.registry = registry;
        this.context = context;
        scanner = new Scanner(System.in);
    }

    public void start() {
        while (true) {
            printPrompt();

            String input = getUserInput();
            if (input == null || input.trim().isEmpty()) {  // Handle empty input
                continue;
            }

            String[] tokens = getTokens(input);
            if (tokens.length == 0) {
                continue;
            }

            String commandName = tokens[0];
            String[] commandArgs = Arrays.copyOfRange(tokens, 1, tokens.length);  // safe, even with no args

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
                executeExternal(executable.getAbsolutePath(), tokens);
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

    /**
     * Executes an external program with arguments
     */
    private void executeExternal(String executablePath, String[] tokens) {

        List<String> command = new ArrayList<>();
        String commandName = tokens[0];
        ProcessBuilder pb;

        // Build command: [executable, arg1, arg2, ...] and Create ProcessBuilder with our command
        if (isWindows()) {
            String[] windowsTokens = tokens.clone();
            windowsTokens[0] = executablePath;
            pb = new ProcessBuilder(windowsTokens);
        } else {
            // Linux / macOS → use exec -a to set argv[0] correctly

            // /bin/sh -c "exec -a NEW_ARGV0 program arg1 arg2"
            // /bin/sh -c "..." - Starts a new shell (/bin/sh) that executes the command string given after -c
            command.add("/bin/sh");  // starts a new shell (POSIX shell)
            command.add("-c");       // -c tells the shell to read commands from the following string instead of from a file or interactively.

            // Build: exec -a commandName fullPath arg1 arg2 ...
            // exec -a NEW_ARGV0 program arg1 arg2 ... is the magic:
            // exec - replaces the shell with your program (so no extra shell stays running) ;  replaces the current process with a new program (no fork, same PID)
            // -a NEW_ARGV0 - Sets the first argument (argv[0]) that the program sees to NEW_ARGV0 instead of the actual program name
            // program (absolute path of the executable) - The actual executable to run
            // arg1 arg2 ... - Arguments passed to the program (these become argv[1], argv[2], etc.)
            StringBuilder commandLine = new StringBuilder();
            commandLine.append("exec -a ").append(commandName).append(" ").append(executablePath);

            for (int i = 1; i < tokens.length; i++) {
                commandLine.append(" ").append(tokens[i]);
            }

            command.add(commandLine.toString());

            pb = new ProcessBuilder(command);
        }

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

        try {
            // Start the process: launches the external program
            // start() is non-blocking (asynchronous) - it returns immediately while the program runs
            // Any errors in launching (file not found, no permissions) throw IOException
            Process process = pb.start();
//            context.println("[DEBUG] Process started, waiting...");
//            long childPID = process.pid();  // Java 9+
//            System.err.println("[DEBUG] Spawned process PID: " + childPID);
//            System.err.println("[DEBUG] Shell PID: " + ProcessHandle.current().pid());

            // Wait for the process to complete
            // waitFor() blocks until the external program finishes execution
            // without it, our shell would continue immediately and print the next prompt while the program is still running
            // Returns the exit code of the process
            int exitCode = process.waitFor();
//            System.err.println("[DEBUG] Process exited with code: " + exitCode);
//            System.err.println("[DEBUG] Process " + childPID + " exited with code: " + exitCode);

            // Optionally store: context.setLastExitCode(exitCode);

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
        }
    }

    /**
     * Shell Command Parser (Tokenizer/Lexer)
     * Parses a command line into tokens, following shell-like rules
     * for single quotes.
     * <p>
     * What this method does:
     * ---------------------
     * - Text inside single quotes is treated as literal text.
     * - Whitespace inside single quotes is preserved.
     * - Whitespace outside quotes separates tokens.
     * - Quoted and unquoted text next to each other form one token. (quotes only change interpretation, not token boundaries)
     */
    private String[] getTokens(String input) {
        List<String> tokens = new ArrayList<>();  // List that will contain all extracted tokens
        StringBuilder current = new StringBuilder();  // This StringBuilder holds the characters of the token, currently being constructed
        boolean inSingleQuotes = false;  // Flag indicating whether we are inside a single-quoted section
        boolean inDoubleQuotes = false;  // Flag indicating whether we are inside a double-quoted section

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            // Handle single quotes
            if (c == '\'' && !inDoubleQuotes) {
                // Entering or exiting single-quoted mode.
                // If we encounter a single quote, toggle quote state
                inSingleQuotes = !inSingleQuotes;
                // The quote character itself is NOT included in the token (Because quotes are control characters, not data, they are instructions, not content)
                // it's only included when inside double quotes
                if (!inDoubleQuotes)
                    continue;  // move on to the next character
            }

            if (c == '\"' && !inSingleQuotes) {
                inDoubleQuotes = !inDoubleQuotes;
                continue;
            }

            /* Handle whitespace characters
             * Whitespace only acts as a delimiter when we are NOT inside single quotes && NOT inside double quotes.
             * (A delimiter is something that ends one argument and starts the next; In a shell, spaces normally separate arguments)
             *  */
            // If we are NOT inside quotes and encounter whitespace
            if ( Character.isWhitespace(c) && !inSingleQuotes && !inDoubleQuotes) {
                // Finish the current token (if any)
                // This whitespace marks the end of a token,
                // but only if the buffer actually contains characters
                if (!current.isEmpty()) {
                    tokens.add(current.toString());
                    current.setLength(0);   // clear the buffer
                }
                // Ignore extra spaces/tabs between tokens
                continue;
            }

            /* Handle normal characters
             * Any character that reaches this point is part of the current token,
             * whether we are inside quotes or not. */
            current.append(c);
        }

        // Add the last token if the input does not end with whitespace.
        /* End of input
         * If there is an unfinished token, add it to the list.
         *
         * (An UNFINISHED TOKEN means:
         *   We have collected characters into currentToken, but we never hit
         *   whitespace that told us to “close” it).
         * Tokens usually end because of whitespace, the last token ends because input ends; That’s the “unfinished token”.
         * ex: ls -l
         *  "ls" → space → token saved
         *  "-l" → end of input
         * There is no space after -l, so it never got “closed”.
         * That’s why we must add it after the loop ends.
         * */
        if (!current.isEmpty()) {
            tokens.add(current.toString());
        }

        return tokens.toArray(new String[0]);  // Convert the list to an array
    }

    private void printPrompt() {
        context.print("$ ");
    }

    private String getUserInput() {
        return scanner.nextLine();
    }

    private boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("win");
    }
}
