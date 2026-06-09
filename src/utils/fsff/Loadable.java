package utils.fsff;

import java.lang.reflect.Field;

public interface Loadable
{
	default void load(SaveFile saveFile)
	{
		Class<? extends Loadable> cls = this.getClass();
		Field[] fields = cls.getDeclaredFields();
		
		for (Field field : fields)
		{
			if (!field.isAnnotationPresent(SaveEntry.class))
			{
				return;
			}
			
			SaveEntry entryAnnotation = field.getAnnotation(SaveEntry.class);
			Entry entry = saveFile.getEntry(entryAnnotation.value());
			
			boolean originalAccessibility = field.canAccess(this);
			field.setAccessible(true);
			
			try
			{
				field.set(this, entry.getValue());
			}
			
			catch (IllegalAccessException e)
			{
				// Should never happen
				throw new RuntimeException(e);
			}
			
			field.setAccessible(originalAccessibility);
		}
	}
}