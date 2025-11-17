package shelljava.commands;

import shelljava.CommandContext;

public class ExitCommand implements Command {
    @Override
    public void execute(String[] args, CommandContext context) throws Exception {
        int status = 0; // default exit code

        // Check if user provided a status code
        if (args.length > 0) {
            try {
                status = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("exit: numeric argument required");
                status = 1; // invalid argument
            }
        }

        System.exit(status);
    }

    @Override
    public String getName() {
        return "exit";
    }

    @Override
    public String getDescription() {
        return "Exits the shell with a status of N. " +
                "If N is omitted, the exit status is that of the last command executed.";
    }
}
