package utils.helpers.collections;

import utils.math.DVector2;
import utils.math.Vector2;

public class Pair<T, U>
{
	private final T first;
	private final U second;
	
	public Pair(T first, U second)
	{
		this.first = first;
		this.second = second;
	}
	
	public Pair(Pair<T, U> pair)
	{
		this.first = pair.first;
		this.second = pair.second;
	}
	
	@Deprecated
	public static <T extends Number> Pair<T, T> fromDeprecatedVector2(DVector2<T> vector)
	{
		return new Pair<>(vector.getX(), vector.getY());
	}
	
	public static Pair<Double, Double> fromVector2(Vector2 vector)
	{
		return new Pair<>(vector.getX(), vector.getY());
	}
	
	public T getFirst()
	{
		return this.first;
	}

	public U getSecond()
	{
		return this.second;
	}
}
