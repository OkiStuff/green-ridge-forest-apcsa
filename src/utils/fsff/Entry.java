package utils.fsff;

public class Entry
{
	private final String name;
	private final EntryType type;
	private final Object value;
	private final int length;
	
	protected Entry(EntryDescription description, Object value)
	{
		this.name = description.name();
		this.type = description.type();
		this.length = description.length();
		this.value = value;
	}
	
	protected Entry(String name, EntryType type, Object value, int length)
	{
		this.name = name;
		this.type = type;
		this.value = value;
		this.length = length;
	}
	
	public Entry(String name, byte value)
	{
		this.name = name;
		this.type = EntryType.INT8;
		this.value = value;
		this.length = 1;
	}

	public Entry(String name, short value)
	{
		this.name = name;
		this.type = EntryType.INT16;
		this.value = value;
		this.length = 1;
	}
	
	public Entry(String name, int value)
	{
		this.name = name;
		this.type = EntryType.INT32;
		this.value = value;
		this.length = 1;
	}

	public Entry(String name, long value)
	{
		this.name = name;
		this.type = EntryType.INT64;
		this.value = value;
		this.length = 1;
	}
	
	public Entry(String name, String value)
	{
		this.name = name;
		this.type = EntryType.STRING;
		this.value = value;
		this.length = 1;
	}

	public Entry(String name, float value)
	{
		this.name = name;
		this.type = EntryType.FLOAT;
		this.value = value;
		this.length = 1;
	}

	public Entry(String name, double value)
	{
		this.name = name;
		this.type = EntryType.DOUBLE;
		this.value = value;
		this.length = 1;
	}

	public Entry(String name, byte[] value)
	{
		this.name = name;
		this.type = EntryType.INT8;
		this.value = value;
		this.length = value.length;
	}

	public Entry(String name, short[] value)
	{
		this.name = name;
		this.type = EntryType.INT16;
		this.value = value;
		this.length = value.length;
	}

	public Entry(String name, int[] value)
	{
		this.name = name;
		this.type = EntryType.INT32;
		this.value = value;
		this.length = value.length;
	}

	public Entry(String name, long[] value)
	{
		this.name = name;
		this.type = EntryType.INT64;
		this.value = value;
		this.length = value.length;
	}

	public Entry(String name, String[] value)
	{
		this.name = name;
		this.type = EntryType.STRING;
		this.value = value;
		this.length = value.length;
	}

	public Entry(String name, float[] value)
	{
		this.name = name;
		this.type = EntryType.FLOAT;
		this.value = value;
		this.length = value.length;
	}

	public Entry(String name, double[] value)
	{
		this.name = name;
		this.type = EntryType.DOUBLE;
		this.value = value;
		this.length = value.length;
	}
	
	public EntryType getType()
	{
		return this.type;
	}

	public Object getValue()
	{
		return this.value;
	}

	public String getName()
	{
		return this.name;
	}

	public int getLength()
	{
		return this.length;
	}
	
	public boolean isArray()
	{
		return this.length > 1;
	}
}