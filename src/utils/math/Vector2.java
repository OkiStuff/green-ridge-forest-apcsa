package utils.math;

// TODO: Move to immutability
public class Vector2
{
	public static class View
	{
		private final Vector2 vector;
		
		private View(Vector2 vector)
		{
			this.vector = vector;
		}
		
		public double getX()
		{
			return this.vector.getX();
		}
		
		public double getY()
		{
			return this.vector.getY();
		}
		
		public double magnitude()
		{
			return this.vector.magnitude();
		}
		
		public Vector2 normalized()
		{
			return this.vector.normalize();
		}

		public Vector2 cloneVector()
		{
			return this.vector.clone();
		}
	}
	
	protected double x;
	protected double y;
	protected double magnitude;
	protected Vector2 unitVector;
	// TODO: Cache unit vector

	public Vector2(double x, double y)
	{
		this.x = x;
		this.y = y;
		this.unitVector = null;
		this.invalidateCaches();
	}
	
	// This method converts a deprecated Vector2 to the new Vector2. However, this method is also
	// Considered deprecated since it has deprecated dependencies
	@Deprecated
	public static <T extends Number> Vector2 fromDeprecated(DVector2<T> vector)
	{
		return new Vector2((Double)vector.x, (Double)vector.y);
	}
	
	// Returns <0,0>
	public static Vector2 zero()
	{
		return new Vector2(0d, 0d);
	}
	
	// Returns <scalar, scalar>
	public static Vector2 uniform(double scalar)
	{
		return new Vector2(scalar, scalar);
	}
	
	// Returns normalized 2d vector
	public static Vector2 normalized(double x, double y)
	{
		Vector2 v = new Vector2(x, y);
		double mag = v.magnitude();
		v.set(v.x / mag, v.y / mag);
		
		return v;
	}
	
	// Returns <cos(θ), sin(θ)>
	public static Vector2 trigonometric(double theta)
	{
		return new Vector2(Math.cos(theta), Math.sin(theta));
	}

	// Returns <xcos(θ), xsin(θ)>
	public static Vector2 trigonometric(double theta, double scalar)
	{
		return new Vector2(Math.cos(theta) * scalar, Math.sin(theta) * scalar);
	}
	
	public double getX()
	{
		return this.x;
	}

	public double getY()
	{
		return this.y;
	}

	public void setX(double x)
	{
		this.x = x;
		this.invalidateCaches();
	}

	public void setY(double y)
	{
		this.y = y;
		this.invalidateCaches();
	}
	
	public void set(double x, double y)
	{
		this.x = x;
		this.y = y;
		this.invalidateCaches();
	}
	
	public void add(Vector2 other)
	{
		this.x += other.x;
		this.y += other.y;
		this.invalidateCaches();
	}

	public static Vector2 add(Vector2 a, Vector2 b)
	{
		return new Vector2(a.x + b.x, a.y + b.y);
	}

	public static Vector2 add(Vector2.View a, Vector2 b)
	{
		return add(a.vector, b);
	}

	public static Vector2 add(Vector2 a, Vector2.View b)
	{
		return add(a, b.vector);
	}

	public static Vector2 add(Vector2.View a, Vector2.View b)
	{
		return add(a.vector, b.vector);
	}
	
	public void subtract(Vector2 other)
	{
		this.x -= other.x;
		this.y -= other.y;
		this.invalidateCaches();
	}
	
	public static Vector2 subtract(Vector2 a, Vector2 b)
	{
		return new Vector2(a.x - b.x, a.y - b.y);
	}
	
	public static Vector2 subtract(Vector2.View a, Vector2 b)
	{
		return subtract(a.vector, b);
	}

	public static Vector2 subtract(Vector2 a, Vector2.View b)
	{
		return subtract(a, b.vector);
	}

	public static Vector2 subtract(Vector2.View a, Vector2.View b)
	{
		return subtract(a.vector, b.vector);
	}

	// TODO: Make these chaining
	public void scale(int scalar)
	{
		this.x *= scalar;
		this.y *= scalar;

		// Only invalidate magnitude cache when scalar is positive
		if (scalar > 0) this.magnitude = Float.NEGATIVE_INFINITY;
		else this.invalidateCaches();
	}

	public void scale(long scalar)
	{
		this.x *= scalar;
		this.y *= scalar;
		
		// Only invalidate magnitude cache when scalar is positive
		if (scalar > 0L) this.magnitude = Float.NEGATIVE_INFINITY;
		else this.invalidateCaches();
	}

	public void scale(float scalar)
	{
		this.x *= scalar;
		this.y *= scalar;

		// Only invalidate magnitude cache when scalar is positive
		if (scalar > 0f) this.magnitude = Float.NEGATIVE_INFINITY;
		else this.invalidateCaches();
	}

	public void scale(double scalar)
	{
		this.x *= scalar;
		this.y *= scalar;

		// Only invalidate magnitude cache if scalar is positive
		if (scalar > 0d) this.magnitude = Float.NEGATIVE_INFINITY;
		else this.invalidateCaches();
	}
	
	public void rotate(double theta)
	{
		double xr = this.x * Math.cos(theta) - this.y * Math.sin(theta);
		this.y = this.x * Math.sin(theta) + this.y * Math.cos(theta);
		this.x = xr;
	}
	
	public static Vector2 rotate(Vector2 a, double theta)
	{
		return new Vector2(a.x * Math.cos(theta) - a.y * Math.sin(theta), a.x * Math.sin(theta) + a.y * Math.cos(theta));
	}

	public static Vector2 rotate(Vector2.View a, double theta)
	{
		return rotate(a.vector, theta);
	}
	
	public void clamp(Vector2 min, Vector2 max)
	{
		this.x = Math.clamp(this.x, min.x, max.x);
		this.y = Math.clamp(this.y, min.y, max.y);
		this.invalidateCaches();
	}
	
	public void clamp(Vector2.View min, Vector2 max)
	{
		this.clamp(min.vector, max);
	}

	public void clamp(Vector2 min, Vector2.View max)
	{
		this.clamp(min, max.vector);
	}

	public void clamp(Vector2.View min, Vector2.View max)
	{
		this.clamp(min.vector, max.vector);
	}
	
	public Vector2 project(Vector2 plane)
	{
		Vector2 planeNormal = plane.normalize();
		Vector2 projection = planeNormal.clone();
		projection.scale(this.dot(planeNormal));
		
		return Vector2.subtract(this, projection);
	}
	
	public Vector2 project(Vector2.View plane)
	{
		return this.project(plane.vector);
	}
	
	public double cross(Vector2 other)
	{
		return this.x * other.y - this.y * other.x;
	}
	
	public double cross(Vector2.View other)
	{
		return this.cross(other.vector);
	}
	
	public double magnitude()
	{
		if (this.magnitude == Float.NEGATIVE_INFINITY)
		{
			this.magnitude = Math.sqrt((this.x * this.x) + (this.y * this.y));
		}
		
		return this.magnitude;
	}
	
	public Vector2 normalize()
	{
		if (this.unitVector == null || this.unitVector.x == Float.NEGATIVE_INFINITY)
		{
			double mag = this.magnitude();
			this.unitVector = (this.unitVector == null) ? Vector2.zero() : this.unitVector;
			this.unitVector.set(this.x / mag, this.y / mag);
		}
		
		return this.unitVector.clone();
	}

	public double dot(Vector2 other)
	{
		return (this.x * other.x) + (this.y * other.y);
	}

	public static double dot(Vector2 a, Vector2 b)
	{
		return (a.x * b.x) + (a.y * b.y);
	}
	
	public static double dot(Vector2.View a, Vector2 b)
	{
		return dot(a.vector, b);
	}

	public static double dot(Vector2 a, Vector2.View b)
	{
		return dot(a, b.vector);
	}

	public static double dot(Vector2.View a, Vector2.View b)
	{
		return dot(a.vector, b.vector);
	}
	
	public double distance(double x, double y)
	{
		return Math.sqrt(
				((x - this.x) * (x - this.x)) +
				((y - this.y) * (y - this.y))
		);
	}
	
	public double distance(Vector2 other)
	{
		return this.distance(other.x, other.y);
	}
	
	public double distance(Vector2.View other)
	{
		return this.distance(other.vector);
	}
	
	public View view()
	{
		return new View(this);
	}
	
	@Override
	@SuppressWarnings("MethodDoesntCallSuperMethod")
	public Vector2 clone()
	{
		return new Vector2(this.x, this.y);
	}

	@Override
	public String toString()
	{
		return "Vector2 (" + this.x + "," + this.y + ")";
	}

	@Override
	public boolean equals(Object obj)
	{
		return (this == obj) || (obj instanceof Vector2 v && v.x == this.x && v.y == this.y);
	}

	private void invalidateCaches()
	{
		this.magnitude = Float.NEGATIVE_INFINITY;
		
		if (this.unitVector != null)
		{
			this.unitVector.setX(Float.NEGATIVE_INFINITY);
		}
	}
}