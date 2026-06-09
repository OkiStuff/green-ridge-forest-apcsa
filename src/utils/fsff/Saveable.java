package utils.fsff;

import java.lang.reflect.Field;

public interface Saveable
{
	default void save(SaveFile saveFile)
	{
		Class<? extends Saveable> cls = this.getClass();
		Field[] fields = cls.getDeclaredFields();
		
		for (Field field : fields)
		{
			if (!field.isAnnotationPresent(SaveEntry.class))
			{
				return;
			}

			SaveEntry entry = field.getAnnotation(SaveEntry.class);
			EntryType type = getEntryType(field, entry);

			boolean originalAccessibility = field.canAccess(this);
			field.setAccessible(true);

			try
			{
				saveFile.addEntry(new Entry(entry.value(), type, field.get(this), 1));
			}
			
			catch (IllegalAccessException e)
			{
				// Should never happen
				throw new RuntimeException(e);
			}

			field.setAccessible(originalAccessibility);
		}
	}

	private static EntryType getEntryType(Field field, SaveEntry entry)
	{
		Class<?> fieldType = field.getType();
		EntryType type = entry.type();

		if (fieldType.isArray())
		{
			throw new RuntimeException("Arrays are not yet supported with the SaveEntry annotation");
		}

		if (type == EntryType.UNKNOWN)
		{
			String fieldTypeName = fieldType.toString();

			// Better to match on string than do if-else-if on the `Class` object because it better supports primitives and I can use a switch
			type = switch (fieldTypeName)
			{
				case "byte", "class java.lang.Byte" -> EntryType.INT8;
				case "short", "class java.lang.Short" -> EntryType.INT16;
				case "Integer", "class java.lang.Integer" -> EntryType.INT32;
				case "long", "class java.lang.Long" -> EntryType.INT64;
				case "float", "class java.lang.Float" -> EntryType.FLOAT;
				case "double", "class java.lang.Double" -> EntryType.DOUBLE;
				case "class java.lang.String" -> EntryType.STRING;
				default -> throw new RuntimeException("Cannot infer type for field \"" + field.getName() + "\"");
			};
		}
		
		return type;
	}
}