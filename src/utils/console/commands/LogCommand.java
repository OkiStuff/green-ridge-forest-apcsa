package utils.console.commands;

import utils.console.Console;
import utils.console.ConsoleCommand;
import utils.console.ConsoleCommandArgument;
import utils.console.ConsoleValue;
import utils.console.exceptions.ConsoleException;

public class LogCommand extends ConsoleCommand
{
	public LogCommand()
	{
		super("Logs the input", ConsoleValue.Type.STRING, new ConsoleCommandArgument("logged", "Input to be logged", ConsoleValue.Type.STRING));
	}

	@Override
	protected ConsoleValue run(Console console, ConsoleValue[] args) throws ConsoleException
	{
		String input = this.getArgument(args, "logged").getString();
		return ConsoleValue.of(input);
	}
}