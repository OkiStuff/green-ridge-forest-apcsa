package utils.strings;

import java.util.HashMap;
import java.util.Map;

public class StringDatabase
{
	private final Map<String, String> strings;
	
	public StringDatabase()
	{
		this.strings = new HashMap<>();
	}
	
	public void load(String filepath)
	{
		throw new RuntimeException("TODO");
	}
	
	public String get(String id)
	{
		return this.strings.getOrDefault(id, id);
	}
}