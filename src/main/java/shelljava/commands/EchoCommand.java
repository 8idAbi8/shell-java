package shelljava.commands;

import shelljava.CommandContext;

public class EchoCommand implements Command {

    @Override
    public void execute(String[] args, CommandContext context) throws Exception {
        context.println(String.join(" ", args));
    }

    @Override
    public String getName() {
        return "echo";
    }

    @Override
    public String getDescription() {
        return "Display the ARGs, separated by a single space character and followed by a newline," +
                " on the standard output.";
    }
}
