package utils.fsff.exceptions;

public class FSFFFileSignatureMissingException extends FSFFException
{
	public FSFFFileSignatureMissingException()
	{
		super();
	}

	public FSFFFileSignatureMissingException(String message)
	{
		super(message);
	}

	public FSFFFileSignatureMissingException(String message, Throwable cause)
	{
		super(message, cause);
	}

	public FSFFFileSignatureMissingException(Throwable cause)
	{
		super(cause);
	}
}
