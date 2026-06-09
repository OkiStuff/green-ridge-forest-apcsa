package utils.console.exceptions;

public class ConsoleInternalException extends ConsoleException
{
	public ConsoleInternalException()
	{
		super();
	}

	public ConsoleInternalException(String message)
	{
		super(message);
	}

	public ConsoleInternalException(String message, Throwable cause)
	{
		super(message, cause);
	}

	public ConsoleInternalException(Throwable cause)
	{
		super(cause);
	}
}
