package utils.math;

@Deprecated
public class DVector2<T extends Number>
{
	protected T x;
	protected T y;
	
	public DVector2(T x, T y)
	{
		this.x = x;
		this.y = y;
	}
	
	public T getX()
	{
		return this.x;
	}
	
	public void setX(T x)
	{
		this.x = x;
	}
	
	public T getY()
	{
		return this.y;
	}
	
	public void setY(T y)
	{
		this.y = y;
	}
	
	public void set(T x, T y)
	{
		this.x = x;
		this.y = y;
	}
	
	public DVector2<T> clone()
	{
		return new DVector2<T>(x, y);
	}
}