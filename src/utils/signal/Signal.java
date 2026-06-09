package utils.signal;

public class Signal
{
	private final SignalRegistrar registrar;
	
	public Signal()
	{
		this.registrar = new SignalRegistrar();
	}
	
	public void emit(Object source, Object data)
	{
		SignalEmission emission = new SignalEmission(source, data);
		
		for (SignalListener listener : this.registrar.getListeners())
		{
			listener.callback(emission);
		}
	}
	
	public SignalRegistrar getRegistrar()
	{
		return this.registrar;
	}
}