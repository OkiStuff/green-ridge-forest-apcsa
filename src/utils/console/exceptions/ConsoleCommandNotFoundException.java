package utils.console.exceptions;

public class ConsoleCommandNotFoundException extends ConsoleException
{
	public ConsoleCommandNotFoundException()
	{
		super();
	}

	public ConsoleCommandNotFoundException(String message)
	{
		super(message);
	}

	public ConsoleCommandNotFoundException(String message, Throwable cause)
	{
		super(message, cause);
	}

	public ConsoleCommandNotFoundException(Throwable cause)
	{
		super(cause);
	}
}