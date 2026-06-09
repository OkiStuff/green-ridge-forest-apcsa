package utils.helpers;

public class Gate<T>
{
	private final T reference;
	private boolean opened;
	
	public Gate(T reference)
	{
		this.reference = reference;
		this.opened = false;
	}
	
	public Gate(Gate<T> gate)
	{
		this.reference = gate.reference;
		this.opened = gate.opened;
	}
	
	public boolean isOpened()
	{
		return this.opened;
	}
	
	public T get() throws IllegalStateException
	{
		if (!this.opened)
		{
			throw new IllegalStateException("Cannot get reference from closed gate");
		}
		
		return this.reference;
	}
	
	public void open()
	{
		this.opened = true;
	}
	
	public void close()
	{
		this.opened = false;
	}
}