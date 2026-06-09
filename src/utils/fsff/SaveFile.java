// Implementation of the FSFF Version 1 Specification (spec/fsff-v1-spec.md)
package utils.fsff;

import utils.fsff.exceptions.FSFFEndEntryMarkerMissingException;
import utils.fsff.exceptions.FSFFException;
import utils.fsff.exceptions.FSFFFileSignatureMissingException;
import utils.fsff.exceptions.FSFFUnsupportedTypeException;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class SaveFile
{
	private interface DataSupplier<T>
	{
		T get() throws IOException;
	}
	
	private static final byte[] FILE_SIGNATURE = "FSFF001".getBytes(StandardCharsets.US_ASCII);
	private static final byte[] EOF_MARKER = "FSFFEOF".getBytes(StandardCharsets.US_ASCII);
	
	private final Map<String, Entry> entries;
	
	public SaveFile()
	{
		this.entries = new HashMap<>();
	}
	
	public SaveFile(SaveFile file)
	{
		this.entries = new HashMap<>(file.entries);
	}
	
	public static SaveFile fromData(DataInputStream data) throws IOException, FSFFException
	{
		SaveFile saveFile = new SaveFile();
		
		byte[] fileSignature = new byte[FILE_SIGNATURE.length];
		data.readFully(fileSignature, 0, FILE_SIGNATURE.length);
		
		if (!Arrays.equals(fileSignature, FILE_SIGNATURE))
		{
			throw new FSFFFileSignatureMissingException("File Signature \"FSFF001\" Missing");
		}
		
		int entryTableLength = data.readUnsignedShort();
		ArrayList<EntryDescription> entryTable = new ArrayList<>();
		entryTable.ensureCapacity(entryTableLength);
		
		// Read Entry Table
		for (int i = 0; i < entryTableLength; i++)
		{
			String name = readStringFromData(data);
			EntryType type = EntryType.fromByte(data.readByte());
			int length = data.readUnsignedShort();
			
			entryTable.add(new EntryDescription(name, type, length));
		}
		
		// Read Entry Data
		for (EntryDescription ed : entryTable)
		{
			Object[] values = switch (ed.type())
			{
				case INT8 -> readData(new Byte[ed.length()], data::readByte);
				case INT16 -> readData(new Short[ed.length()], data::readShort);
				case INT32 -> readData(new Integer[ed.length()], data::readInt);
				case INT64 -> readData(new Long[ed.length()], data::readLong);
				case FLOAT -> readData(new Float[ed.length()], data::readFloat);
				case DOUBLE -> readData(new Double[ed.length()], data::readDouble);
				case STRING -> readData(new String[ed.length()], () -> readStringFromData(data));
				case UINT8, UINT16, UINT32, UINT64 -> throw new FSFFUnsupportedTypeException("Unsigned types not yet supported");
				case UNKNOWN -> throw new IllegalStateException("Unknown type");
			};
			
			saveFile.entries.put(ed.name(), new Entry(ed, values.length == 1 ? values[0] : values));
			
			byte endMarker = data.readByte();
			
			if (endMarker != (byte)0xAF)
			{
				throw new FSFFEndEntryMarkerMissingException("End entry marker missing");
			}
		}
		
		return saveFile;
	}
	
	public static SaveFile fromData(byte[] data) throws IOException, FSFFException
	{
		try (DataInputStream d = new DataInputStream(new ByteArrayInputStream(data)))
		{
			return fromData(d);
		}
	}
	
	public static SaveFile fromFile(File file) throws IOException, FSFFException
	{
		try (DataInputStream d = new DataInputStream(new FileInputStream(file)))
		{
			return fromData(d);
		}
	}
	
	public static SaveFile fromFile(String filepath) throws IOException, FSFFException
	{
		try (DataInputStream d = new DataInputStream(new FileInputStream(filepath)))
		{
			return fromData(d);
		}
	}
	
	public void addEntry(Entry entry)
	{
		this.entries.put(entry.getName(), entry);
	}
	
	public void addEntries(Entry... entries)
	{
		for (Entry entry : entries)
		{
			this.addEntry(entry);
		}
	}
	
	public Entry getEntry(String name)
	{
		return this.entries.get(name);
	}
	
	public void writeToFile(String filepath) throws IOException, FSFFUnsupportedTypeException
	{
		try (DataOutputStream data = new DataOutputStream(new FileOutputStream(filepath));)
		{
			data.write(FILE_SIGNATURE, 0, FILE_SIGNATURE.length);
			
			data.writeShort(this.entries.size());
			
			// Write Entry Table
			for (Entry entry : this.entries.values())
			{
				writeBytesToFile(data, entry.getName().getBytes(StandardCharsets.US_ASCII));
				data.writeByte(0);
				data.writeByte(entry.getType().getBytecode());
				data.writeShort(entry.getLength());
			}
			
			// Write Entry Data
			for (Entry entry : this.entries.values())
			{
				if (!entry.isArray())
				{
					writeEntryDataToFile(data, entry.getType(), entry.getValue());
					return;
				}
				
				Object[] elements = (Object[])entry.getValue();

				for (Object element : elements)
				{
					writeEntryDataToFile(data, entry.getType(), element);
				}
				
				data.writeByte(0xAF);
			}
		}
	}

	// Modifies buffer, returns buffer for convince
	private static <T> T[] readData(T[] buffer, DataSupplier<T> reader) throws IOException
	{
		for (int i = 0; i < buffer.length; i++)
		{
			buffer[i] = reader.get();
		}

		return buffer;
	}

	private static String readStringFromData(DataInputStream data) throws IOException
	{
		StringBuilder stringBuilder = new StringBuilder();
		char c = data.readChar();

		while (c != (char)0)
		{
			stringBuilder.append(c);
			c = data.readChar();
		}

		return stringBuilder.toString();
	}

	private static void writeBytesToFile(DataOutputStream data, byte[] bytes) throws IOException
	{
		for (byte b : bytes)
		{
			data.writeByte(b);
		}
	}

	private static void writeEntryDataToFile(DataOutputStream data, EntryType type, Object value) throws IOException, FSFFUnsupportedTypeException
	{
		switch (type)
		{
			case INT8 -> data.writeByte((int)value);
			case INT16 -> data.writeShort((int)value);
			case INT32 -> data.writeInt((int)value);
			case INT64 -> data.writeLong((long)value);
			case STRING -> writeBytesToFile(data, ((String)value).getBytes(StandardCharsets.US_ASCII));
			case FLOAT -> data.writeFloat((float)value);
			case DOUBLE -> data.writeDouble((double)value);
			case UINT8, UINT16, UINT32, UINT64 -> throw new FSFFUnsupportedTypeException("Unsigned types not yet supported");
		}
	}
}