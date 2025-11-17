package shelljava;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        while (true) {
            printPrompt();
            String input = getUserInput();
            System.out.println(input + ": command not found");
        }
    }

    private static void printPrompt() {
        System.out.print("$ ");
    }

    private static String getUserInput() {
        Scanner scanner = new Scanner(System.in);
        return scanner.nextLine();
    }

    private static String[] getTokens(String command) {
        /*
        * trim() removes only:
            leading whitespace (at the beginning), trailing whitespace (at the end)
            It does not change internal spaces.
        * split("\\s+") splits a string into tokens where one or more whitespace characters (spaces, tabs, newlines) appear.
        * */
        return command.trim().split("\\s+");
    }
}
