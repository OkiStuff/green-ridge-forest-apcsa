package utils.console.exceptions;

public class ConsoleException extends Exception
{
	public ConsoleException()
	{
		super();
	}

	public ConsoleException(String message)
	{
		super(message);
	}

	public ConsoleException(String message, Throwable cause)
	{
		super(message, cause);
	}
	
	public ConsoleException(Throwable cause)
	{
		super(cause);
	}
}