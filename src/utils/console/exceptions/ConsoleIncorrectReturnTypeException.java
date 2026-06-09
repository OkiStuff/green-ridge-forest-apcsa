package utils.console.exceptions;

public class ConsoleIncorrectReturnTypeException extends ConsoleInternalException
{
	public ConsoleIncorrectReturnTypeException()
	{
		super();
	}

	public ConsoleIncorrectReturnTypeException(String message)
	{
		super(message);
	}

	public ConsoleIncorrectReturnTypeException(String message, Throwable cause)
	{
		super(message, cause);
	}

	public ConsoleIncorrectReturnTypeException(Throwable cause)
	{
		super(cause);
	}
}