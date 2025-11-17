package shelljava.commands;

import shelljava.CommandContext;

/*
 * Single Responsibility: commands only do one job.
 * Open/Closed Principle: new commands don’t modify existing code.
 * Metadata (getName & getDescription) helps implement automatic help.
 * */

public interface Command {
    void execute(String[] args, CommandContext context) throws Exception;
    String getName();
    String getDescription();
}
