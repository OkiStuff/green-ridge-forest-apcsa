package utils.console.exceptions;

public class ConsoleArgumentNotFoundException extends ConsoleInternalException
{
	public ConsoleArgumentNotFoundException()
	{
		super();
	}

	public ConsoleArgumentNotFoundException(String message)
	{
		super(message);
	}

	public ConsoleArgumentNotFoundException(String message, Throwable cause)
	{
		super(message, cause);
	}

	public ConsoleArgumentNotFoundException(Throwable cause)
	{
		super(cause);
	}
}