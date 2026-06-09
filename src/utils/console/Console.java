package utils.console;

import utils.console.commands.AddCommand;
import utils.console.commands.LogCommand;
import utils.console.exceptions.*;
import utils.helpers.collections.Pair;

import java.util.*;

public class Console
{
	private static final String EXPRESSION_SPLIT_REGEX = "\\s+(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)";
	
	private final Map<String, ConsoleCommand> commands;
	private final Deque<ConsoleEntry> history;
	
	public Console()
	{
		this.commands = new HashMap<>();
		this.history = new ArrayDeque<>();
		this.registerDefaultCommands();
	}
	
	public void registerCommand(ConsoleCommand command, String name)
	{
		this.commands.put(name, command);
		this.log("Registered command \"" + name + "\" to " + command.toString());
	}
	
	public void execute(String expression)
	{
		String[] tokens = expression.split(EXPRESSION_SPLIT_REGEX);
		
		ConsoleCommand command = this.commands.get(tokens[0]);
		
		if (command == null)
		{
			this.logException(new ConsoleCommandNotFoundException("Cannot recognize command \"" + tokens[0] + "\""));
			return;
		}
		
		Collection<Pair<ConsoleCommandArgument, Integer>> args = command.getArguments();
		
		if (tokens.length != args.size() + 1)
		{
			this.logException(new ConsoleNotEnoughArgumentsException("Expected " + args.size() + " arguments, got " + (tokens.length - 1) + " arguments."));
			return;
		}
		
		// Parse arguments
		ConsoleValue[] arguments = new ConsoleValue[args.size()];
		
		for (Pair<ConsoleCommandArgument, Integer> a : args)
		{
			ConsoleCommandArgument arg = a.getFirst();
			int index = a.getSecond();
			
			ConsoleValue value = ConsoleValue.parse(tokens[index + 1]);
			arguments[index] = value;
			
			if (value.getType() != arg.type())
			{
				if (arg.type() == ConsoleValue.Type.DECIMAL && value.getType() == ConsoleValue.Type.INTEGER)
				{
					arguments[index] = ConsoleValue.of((float)value.getInteger());
					continue;
				}
				
				this.logException(new ConsoleIncorrectArgumentTypeException("Argument " + index + " <" + arg.name() + "> expects type " + arg.type().toString() + ", value of type " + value.getType().toString() + " found instead."));
				return;
			}
		}

		ConsoleValue result;
		
		try
		{
			result = command.run(this, arguments);
		}
		
		catch (ConsoleException e)
		{
			this.logException(e);
			return;
		}
		
		if (result.getType() != command.getReturnType())
		{
			this.logException(new ConsoleIncorrectReturnTypeException("Command \"" + tokens[0] + "\" returns type " + command.getReturnType().toString() + ", value of type " + result.getType().toString() + " returned instead."));
			return;
		}
		
		this.logConsoleValue(result);
	}
	
	public Deque<ConsoleEntry> getHistory()
	{
		return this.history;
	}

	public void log(String message)
	{
		this.log(new ConsoleEntry(message, false, false));
	}
	
	private void logConsoleValue(ConsoleValue value)
	{
		this.log(new ConsoleEntry(value.toString(), false, true));
	}
	
	private void logException(ConsoleException exception)
	{
		String header = (exception instanceof ConsoleInternalException) ? "Internal console exception " : "Console exception ";
		this.log(new ConsoleEntry(header + exception.getClass().getSimpleName() + ": " + exception.getMessage(), true, false));
	}
	
	private void log(ConsoleEntry entry)
	{
		this.history.push(entry);
	}
	
	private void registerDefaultCommands()
	{
		this.registerCommand(new LogCommand(), "log");
		this.registerCommand(new AddCommand(), "add");
	}
}