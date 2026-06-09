package utils.helpers;

import java.util.function.Consumer;

public class ActionOnUpdate<T>
{
	private T value;
	private final Consumer<T> action;
	
	public ActionOnUpdate(T value, Consumer<T> action)
	{
		this.value = value;
		this.action = action;
	}

	public T get()
	{
		return this.value;
	}

	public void set(T value)
	{
		this.value = value;
		this.action.accept(value);
	}
}
