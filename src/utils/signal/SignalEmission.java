package utils.signal;

public class SignalEmission
{
	private final Object source;
	private final Object data;
	private final boolean isDataNull;
	
	protected SignalEmission(Object source, Object data)
	{
		this.source = source;
		this.data = data;
		this.isDataNull = this.data == null;
	}

	public Object getSource()
	{
		return this.source;
	}

	public Object getData()
	{
		return this.data;
	}

	public boolean isDataNull()
	{
		return this.isDataNull;
	}
}