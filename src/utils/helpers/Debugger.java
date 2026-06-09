package utils.helpers;

import java.lang.management.ManagementFactory;
import java.util.List;

public class Debugger
{
	public static boolean isDebuggerAttached()
	{
		List<String> arguments = ManagementFactory.getRuntimeMXBean().getInputArguments();
		for (String arg : arguments)
		{
			if (arg.contains("jdwp"))
			{
				// JDWP is used for Java Debugging, common in IntelliJ
				return true;
			}
		}
		return false;
	}
}