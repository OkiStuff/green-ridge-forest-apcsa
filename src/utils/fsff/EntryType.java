package utils.fsff;

public enum EntryType
{
	UNKNOWN(0x00, 1),
	INT8(0x01, 1),
	INT16(0x03, 2),
	INT32(0x05, 4),
	INT64(0x07, 8),
	
	// Unsigned integers not yet supported until I figure out how to do unsigned ints in Java
	UINT8(0x02, 1),
	UINT16(0x04, 2),
	UINT32(0x06, 4),
	UINT64(0x08, 8),
	
	STRING(0x09, 1),
	
	FLOAT(0x0A, 4),
	DOUBLE(0x0B, 8);
	
	private final int bytecode;
	private final int size;
	
	EntryType(int bytecode, int size)
	{
		this.bytecode = bytecode;
		this.size = size;
	}

	public static EntryType fromByte(byte value)
	{
		return switch (value)
		{
			case 0x01 -> INT8;
			case 0x03 -> INT16;
			case 0x05 -> INT32;
			case 0x07 -> INT64;
			case 0x02 -> UINT8;
			case 0x04 -> UINT16;
			case 0x06 -> UINT32;
			case 0x08 -> UINT64;
			case 0x09 -> STRING;
			case 0x0A -> FLOAT;
			case 0x0B -> DOUBLE;
			default -> throw new IllegalArgumentException("Unknown type byte: " + value);
		};
	}

	public int getBytecode()
	{
		return this.bytecode;
	}

	public int getSize()
	{
		return this.size;
	}
	
	public int getSize(int length)
	{
		return this.getSize() * length;
	}
}