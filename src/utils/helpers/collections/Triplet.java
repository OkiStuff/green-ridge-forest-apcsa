package utils.helpers.collections;

public class Triplet<T, U, V>
{
	private final T first;
	private final U second;
	private final V third;

	public Triplet(T first, U second, V third)
	{
		this.first = first;
		this.second = second;
		this.third = third;
	}

	public Triplet(Triplet<T, U, V> triplet)
	{
		this.first = triplet.first;
		this.second = triplet.second;
		this.third = triplet.third;
	}

	public T getFirst()
	{
		return this.first;
	}

	public U getSecond()
	{
		return this.second;
	}
	
	public V getThird()
	{
		return this.third;
	}
}
