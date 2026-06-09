package utils.signal;

import java.util.ArrayList;

public class SignalRegistrar
{
	private final ArrayList<SignalListener> listeners;
	
	protected SignalRegistrar()
	{
		this.listeners = new ArrayList<>();
	}
	
	public void registerListener(SignalListener listener)
	{
		this.listeners.add(listener);
	}
	
	public void deregisterListener(SignalListener listener)
	{
		this.listeners.remove(listener);
	}
	
	protected ArrayList<SignalListener> getListeners()
	{
		return this.listeners;
	}
}