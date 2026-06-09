package utils.helpers;

import java.util.function.Consumer;

public class Reference<T>
{
	private T value;
	private final Consumer<T> onWrite;
	
	protected Reference(T value, Consumer<T> onWrite)
	{
		this.value = value;
		this.onWrite = onWrite;
	}

	public static <T> Reference<T> of(T value, Consumer<T> onWrite)
	{
		return new Reference<>(value, onWrite);
	}	
	
	public T getValue()
	{
		return this.value;
	}

	public void setValue(T value)
	{
		this.value = value;
		this.onWrite.accept(value);
	}
	
	public void updateValue(T value)
	{
		this.value = value;
	}
}