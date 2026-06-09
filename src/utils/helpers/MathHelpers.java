package utils.helpers;

import utils.math.DVector2;

public class MathHelpers
{
	private MathHelpers() {}
	public static final double PI_OVER_3 = Math.PI / 3;
	
	@Deprecated
	public static double magnitude(double x, double y)
	{
		return Math.sqrt((x*x) + (y*y));
	}
	
	@Deprecated
	public static double magnitude(DVector2<Double> vector)
	{
		return magnitude(vector.getX(), vector.getY());
	}
	
	public static double normalizeRange(double value, double realMin, double realMax, double rangeMin, double rangeMax)
	{
		return rangeMin + ((value - realMin) * (rangeMax - rangeMin) / (realMax - realMin));
	}
}