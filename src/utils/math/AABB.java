package utils.math;

public class AABB
{
	private final Vector2 min;
	private final Vector2 max;
	
	public AABB(Vector2 min, Vector2 max)
	{
		this.min = min.clone();
		this.max = max.clone();
	}
	
	public Vector2.View getMin()
	{
		return this.min.view();
	}
	
	public Vector2.View getMax()
	{
		return this.max.view();
	}
}