package utils.console.exceptions;

public class ConsoleIncorrectArgumentTypeException extends ConsoleException
{
	public ConsoleIncorrectArgumentTypeException()
	{
		super();
	}

	public ConsoleIncorrectArgumentTypeException(String message)
	{
		super(message);
	}

	public ConsoleIncorrectArgumentTypeException(String message, Throwable cause)
	{
		super(message, cause);
	}

	public ConsoleIncorrectArgumentTypeException(Throwable cause)
	{
		super(cause);
	}
}