package shelljava;

import shelljava.commands.Command;

import java.util.Arrays;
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

            Command command = registry.getCommand(commandName);

            if (command == null) {
                System.out.println(commandName + ": command not found");
                continue;
            }

            try {
                command.execute(commandArgs, context);
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printPrompt() {
        System.out.print("$ ");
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
