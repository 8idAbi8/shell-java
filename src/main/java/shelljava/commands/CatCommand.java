package shelljava.commands;

import shelljava.CommandContext;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class CatCommand implements Command {

    @Override
    public void execute(String[] args, CommandContext context) {
        // If the user runs `cat` with no arguments → print an error (Unix-like behavior)
        if (args.length == 0) {
            context.printError("cat: missing operand");
            return;
        }

        /*
         * FileReader reads raw characters (correct for text files)
         * BufferedReader provides fast, efficient reading
         *
         * try-with-resources ensures the file is closed automatically.
         */
        for (String file : args) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                int ch;
                /* Read the file one character at a time and print it directly
                * reader.read() returns an int containing either:
                * the next Unicode character code (0–65535), or
                * -1 if the end of file (EOF) has been reached.
                *
                * Why an int and not a char?
                * Because char cannot represent -1, and Java needs a special value to indicate EOF.
                * */
                while ((ch = reader.read()) != -1) {
                    context.print(Character.toString(ch));
                }
            } catch (IOException e) {
                /* If the file doesn't exist or cannot be opened */
                context.printError("cat: " + file + ": No such file or directory");
            }
        }
    }

    @Override
    public String getName() {
        return "cat";
    }

    @Override
    public String getDescription() {
        return "cat - concatenate files and print on the standard output";
    }
}
