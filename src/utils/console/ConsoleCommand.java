package utils.console;

import utils.console.exceptions.ConsoleArgumentNotFoundException;
import utils.console.exceptions.ConsoleException;
import utils.helpers.collections.Pair;

import java.util.*;

public abstract class ConsoleCommand
{
	private final Map<String, Pair<ConsoleCommandArgument, Integer>> arguments;
	private final ConsoleValue.Type returnType;
	private final String description;
	
	public ConsoleCommand(String description, ConsoleValue.Type returnType, ConsoleCommandArgument... arguments)
	{
		this.description = description;
		this.returnType = returnType;
		this.arguments = new LinkedHashMap<>(); // LinkedHashMap because we want to preserve order
		
		for (int i = 0; i < arguments.length; i++)
		{
			this.arguments.put(arguments[i].name(), new Pair<>(arguments[i], i));
		}
	}
	
	// First in pair is the argument, second in pair is it's index in argument list
	public Collection<Pair<ConsoleCommandArgument, Integer>> getArguments()
	{
		return this.arguments.values();
	}
	
	public ConsoleValue.Type getReturnType()
	{
		return this.returnType;
	}
	
	public String getDescription()
	{
		return this.description;
	}
	
	protected ConsoleValue getArgument(ConsoleValue[] args, String name) throws ConsoleArgumentNotFoundException
	{
		Pair<ConsoleCommandArgument, Integer> argument = this.arguments.get(name);
		
		if (argument == null)
		{
			throw new ConsoleArgumentNotFoundException("No argument by name \"" + name + "\" found.");
		}
		
		return args[argument.getSecond()];
	}

	protected abstract ConsoleValue run(Console console, ConsoleValue[] args) throws ConsoleException;
}