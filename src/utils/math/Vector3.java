package utils.math;

public class Vector3
{
	protected double x;
	protected double y;
	protected double z;
	// TODO: Cache unit vector

	public Vector3(double x, double y, double z)
	{
		this.x = x;
		this.y = y;
		this.z = z;
	}

	// Returns <0,0>
	public static Vector3 zero()
	{
		return new Vector3(0d, 0d, 0d);
	}

	// Returns <scalar, scalar>
	public static Vector3 uniform(double scalar)
	{
		return new Vector3(scalar, scalar, scalar);
	}

	// Returns normalized 2d vector
	public static Vector3 normalized(double x, double y, double z)
	{
		Vector3 v = new Vector3(x, y, z);
		double mag = v.magnitude();
		v.set(v.x / mag, v.y / mag, v.z / mag);

		return v;
	}

	public double getX()
	{
		return this.x;
	}

	public double getY()
	{
		return this.y;
	}

	public double getZ()
	{
		return this.z;
	}

	public void setX(double x)
	{
		this.x = x;
	}

	public void setY(double y)
	{
		this.y = y;
	}

	public void setZ(double z)
	{
		this.z = z;
	}
	
	public void set(double x, double y, double z)
	{
		this.x = x;
		this.y = y;
		this.z = z;
	}
	
	public void add(Vector3 other)
	{
		this.x += other.x;
		this.y += other.y;
		this.z += other.z;
	}
	
	public static Vector3 add(Vector3 a, Vector3 b)
	{
		return new Vector3(a.x + b.x, a.y + b.y, a.z + b.z);
	}
	
	public void scale(int scalar)
	{
		this.x *= scalar;
		this.y *= scalar;
		this.z *= scalar;
	}

	public void scale(long scalar)
	{
		this.x *= scalar;
		this.y *= scalar;
		this.z *= scalar;
	}

	public void scale(float scalar)
	{
		this.x *= scalar;
		this.y *= scalar;
		this.z *= scalar;
	}

	public void scale(double scalar)
	{
		this.x *= scalar;
		this.y *= scalar;
		this.z *= scalar;
	}
	
	public double magnitude()
	{
		return Math.sqrt((this.x * this.x) + (this.y * this.y) + (this.z * this.z));
	}
	
	public Vector3 normalize()
	{
		double mag = this.magnitude();
		return new Vector3(this.x / mag, this.y / mag, this.z / mag);
	}

	@Override
	@SuppressWarnings("MethodDoesntCallSuperMethod")
	public Vector3 clone()
	{
		return new Vector3(this.x, this.y, this.z);
	}

	@Override
	public String toString()
	{
		return "Vector3 (" + this.x + "," + this.y + "," + this.z + ")";
	}
}