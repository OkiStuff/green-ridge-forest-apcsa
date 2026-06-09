package utils.fsff.exceptions;

public class FSFFException extends Exception
{
	public FSFFException()
	{
		super();
	}
	
	public FSFFException(String message)
	{
		super(message);
	}
	
	public FSFFException(String message, Throwable cause)
	{
		super(message, cause);
	}
	
	public FSFFException(Throwable cause)
	{
		super(cause);
	}
}