package utils.console;

public class ConsoleValue
{
	public enum Type
	{
		INTEGER,
		DECIMAL,
		BOOLEAN,
		STRING,
		NONE,
	}
	
	private int integer;
	private float decimal;
	private boolean bool;
	private String string;
	
	private final Type type;
	
	private ConsoleValue(Type type)
	{
		this.type = type;
	}
	
	public static ConsoleValue of(int value)
	{
		ConsoleValue v = new ConsoleValue(Type.INTEGER);
		v.integer = value;
		return v;
	}

	public static ConsoleValue of(float value)
	{
		ConsoleValue v = new ConsoleValue(Type.DECIMAL);
		v.decimal = value;
		return v;
	}

	public static ConsoleValue of(boolean value)
	{
		ConsoleValue v = new ConsoleValue(Type.BOOLEAN);
		v.bool = value;
		return v;
	}

	public static ConsoleValue of(String value)
	{
		ConsoleValue v = new ConsoleValue(Type.STRING);
		v.string = value;
		return v;
	}
	
	public static ConsoleValue none()
	{
		return new ConsoleValue(Type.NONE);
	}
	
	public static ConsoleValue parse(String expression)
	{
		if (expression.startsWith("\""))
		{
			return of(expression.substring(1, expression.length() - 1));
		}
		
		try
		{
			return of(Integer.parseInt(expression));
		}
		
		catch (NumberFormatException exception)
		{
			return of(Float.parseFloat(expression));
		}
	}
	
	public Type getType()
	{
		return this.type;
	}

	public int getInteger()
	{
		return this.integer;
	}

	public float getDecimal()
	{
		return this.decimal;
	}

	public boolean getBool()
	{
		return this.bool;
	}

	public String getString()
	{
		return this.string;
	}
	
	@Override
	public boolean equals(Object obj)
	{
		return this == obj || (obj instanceof ConsoleValue v && this.getType() == v.getType() && this.getInteger() == v.getInteger() && this.getDecimal() == v.getDecimal() && this.getBool() == v.getBool() && this.getString().equals(v.getString()));
	}

	@Override
	public String toString()
	{
		return switch (this.getType())
		{
			case INTEGER -> "" + this.getInteger();
			case DECIMAL -> "" + this.getDecimal();
			case BOOLEAN -> this.getBool() ? "true" : "false";
			case STRING -> this.getString();
			case NONE -> "(none)";
		};
	}
}