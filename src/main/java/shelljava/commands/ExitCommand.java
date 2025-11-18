package shelljava.commands;

import shelljava.CommandContext;

public class ExitCommand implements Command {
    @Override
    public void execute(String[] args, CommandContext context) {
        int status = 0;

        if (args.length > 0) {
            try {
                status = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("exit: numeric argument required");
                status = 1;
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
