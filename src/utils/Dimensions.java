package utils;

import utils.math.DVector2;

public class Dimensions
{
	private final float width;
	private final float height;
	
	public Dimensions(float width, float height)
	{
		this.width = width;
		this.height = height;
	}
	
	public Dimensions(Dimensions dimensions)
	{
		this.width = dimensions.width;
		this.height = dimensions.height;
	}
	
	public Dimensions(DVector2<Float> dimensions)
	{
		this.width = dimensions.getX();
		this.height = dimensions.getY();
	}
	
	public float getHeight()
	{
		return this.height;
	}
	
	public float getWidth()
	{
		return this.width;
	}
	
	public DVector2<Float> asVector2()
	{
		return new DVector2<>(this.width, this.height);
	}
	
	public Dimensions add(float n)
	{
		return new Dimensions(this.width + n, this.height + n);
	}
	
	public Dimensions add(float width, float height)
	{
		return new Dimensions(this.width + width, this.height + height);
	}
	
	public Dimensions add(Dimensions other)
	{
		return new Dimensions(this.width + other.width, this.height + other.height);
	}
	
	public Dimensions scale(float scalar)
	{
		return new Dimensions(this.width * scalar, this.height * scalar);
	}

	@SuppressWarnings("MethodDoesntCallSuperMethod")
	public Dimensions clone()
	{
		return new Dimensions(this);
	}
}