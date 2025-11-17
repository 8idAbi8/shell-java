import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        printPrompt();

        String input = getUserInput();

        System.out.println(input + ": command not found");
    }

    private static void printPrompt() {
        System.out.print("$ ");
    }

    private static String getUserInput() {
        Scanner scanner = new Scanner(System.in);
        return scanner.nextLine();
    }
}
