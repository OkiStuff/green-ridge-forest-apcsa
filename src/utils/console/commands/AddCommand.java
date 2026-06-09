package utils.console.commands;

import utils.console.Console;
import utils.console.ConsoleCommand;
import utils.console.ConsoleCommandArgument;
import utils.console.ConsoleValue;
import utils.console.exceptions.ConsoleException;

public class AddCommand extends ConsoleCommand
{
	public AddCommand()
	{
		super("Adds two numbers", ConsoleValue.Type.DECIMAL, new ConsoleCommandArgument("x", "Number to be added with y", ConsoleValue.Type.DECIMAL), new ConsoleCommandArgument("y", "Number to be added with x", ConsoleValue.Type.DECIMAL));
	}

	@Override
	protected ConsoleValue run(Console console, ConsoleValue[] args) throws ConsoleException
	{
		float x = this.getArgument(args, "x").getDecimal();
		float y = this.getArgument(args, "y").getDecimal();
		return ConsoleValue.of(x + y);
	}
}