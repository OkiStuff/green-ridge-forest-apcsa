package utils.helpers;

import org.newdawn.slick.Color;

import java.util.List;

public class Random
{
	private static final java.util.Random RANDOM_NUMBER_GENERATOR = new java.util.Random();

	// Generates a random integer between min (inclusive) and max (exclusive)
	public static int random(int min, int max)
	{
		return RANDOM_NUMBER_GENERATOR.nextInt(min, max);
	}

	// Generates a random integer between 0 (inclusive) and max (exclusive)
	public static int random(int max)
	{
		return RANDOM_NUMBER_GENERATOR.nextInt(max);
	}

	// Generates a random long between min (inclusive) and max (exclusive)
	public static long random(long min, long max)
	{
		return RANDOM_NUMBER_GENERATOR.nextLong(min, max);
	}

	// Generates a random long between 0 (inclusive) and max (exclusive)
	public static long random(long max)
	{
		return RANDOM_NUMBER_GENERATOR.nextLong(max);
	}

	// Generates a random float between min (inclusive) and max (exclusive)
	public static float random(float min, float max)
	{
		return RANDOM_NUMBER_GENERATOR.nextFloat(min, max);
	}

	// Generates a random float between 0 (inclusive) and max (exclusive)
	public static float random(float max)
	{
		return RANDOM_NUMBER_GENERATOR.nextFloat(max);
	}

	// Generates a random double between min (inclusive) and max (exclusive)
	public static double random(double min, double max)
	{
		return RANDOM_NUMBER_GENERATOR.nextDouble(min, max);
	}

	// Generates a random double between 0 (inclusive) and max (exclusive)
	public static double random(double max)
	{
		return RANDOM_NUMBER_GENERATOR.nextDouble(max);
	}

	public static boolean randomBoolean()
	{
		return RANDOM_NUMBER_GENERATOR.nextBoolean();
	}

	// Returns a character between '!' and 'z'
	public static char randomCharacter()
	{
		return (char)RANDOM_NUMBER_GENERATOR.nextInt('!', 'z');
	}

	public static String randomString(long length)
	{
		return RANDOM_NUMBER_GENERATOR.ints(length, '!', 'z')
				.mapToObj(c -> (char)c)
				.collect(StringBuilder::new, StringBuilder::append, (__, ___) -> {})
				.toString();
	}

	// Color with each channel randomized between 0 (inclusive) and 255 (inclusive)
	public static Color randomColor()
	{
		return new Color(
				RANDOM_NUMBER_GENERATOR.nextInt(256),
				RANDOM_NUMBER_GENERATOR.nextInt(256),
				RANDOM_NUMBER_GENERATOR.nextInt(256)
		);
	}

	// Color with each channel randomized between min (inclusive) and 255 (inclusive)
	public static Color randomColor(int min)
	{
		return new Color(
				RANDOM_NUMBER_GENERATOR.nextInt(min, 256),
				RANDOM_NUMBER_GENERATOR.nextInt(min, 256),
				RANDOM_NUMBER_GENERATOR.nextInt(min, 256)
		);
	}

	// Color with each channel randomized between min (inclusive) and max (inclusive)
	public static Color randomColor(int min, int max)
	{
		return new Color(
				RANDOM_NUMBER_GENERATOR.nextInt(min, max + 1),
				RANDOM_NUMBER_GENERATOR.nextInt(min, max + 1),
				RANDOM_NUMBER_GENERATOR.nextInt(min, max + 1)
		);
	}

	// Color with each channel randomized between [r,g,b]min (inclusive) and [r,g,b]max (inclusive)
	public static Color randomColor(int rMin, int gMin, int bMin)
	{
		return new Color(
				RANDOM_NUMBER_GENERATOR.nextInt(rMin, 256),
				RANDOM_NUMBER_GENERATOR.nextInt(gMin, 256),
				RANDOM_NUMBER_GENERATOR.nextInt(bMin, 256)
		);
	}

	// Get random element, equal chance for all elements
	public static <T> T randomElement(T[] elements)
	{
		int index = RANDOM_NUMBER_GENERATOR.nextInt(elements.length);
		return elements[index];
	}

	// Get random element, equal chance for all elements
	public static <T> T randomElement(List<T> elements)
	{
		int index = RANDOM_NUMBER_GENERATOR.nextInt(elements.size());
		return elements.get(index);
	}
}