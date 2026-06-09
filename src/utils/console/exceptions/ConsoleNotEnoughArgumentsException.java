package utils.console.exceptions;

public class ConsoleNotEnoughArgumentsException extends ConsoleException
{
	public ConsoleNotEnoughArgumentsException()
	{
		super();
	}

	public ConsoleNotEnoughArgumentsException(String message)
	{
		super(message);
	}

	public ConsoleNotEnoughArgumentsException(String message, Throwable cause)
	{
		super(message, cause);
	}

	public ConsoleNotEnoughArgumentsException(Throwable cause)
	{
		super(cause);
	}
}