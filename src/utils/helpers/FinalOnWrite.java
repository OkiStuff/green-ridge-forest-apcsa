package utils.helpers;

public class FinalOnWrite<T>
{
	private T value;
	private boolean isFinal;
	
	public FinalOnWrite()
	{
		this.value = null;
		this.isFinal = false;
	}
	
	public boolean isFinal()
	{
		return this.isFinal;
	}
	
	public T get()
	{
		return this.value;
	}
	
	public void set(T value) throws IllegalStateException
	{
		if (this.isFinal)
		{
			throw new IllegalStateException("Cannot modify final variable after assignment");
		}
		
		this.value = value;
		this.isFinal = true;
	}
}
