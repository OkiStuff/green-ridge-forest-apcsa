package utils.fsff.exceptions;

public class FSFFUnsupportedTypeException extends FSFFException
{
	public FSFFUnsupportedTypeException()
	{
		super();
	}

	public FSFFUnsupportedTypeException(String message)
	{
		super(message);
	}

	public FSFFUnsupportedTypeException(String message, Throwable cause)
	{
		super(message, cause);
	}

	public FSFFUnsupportedTypeException(Throwable cause)
	{
		super(cause);
	}
}