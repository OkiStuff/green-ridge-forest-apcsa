package utils.helpers;

import dev.pikostudios.muzzle.bridge.Applet;
import dev.pikostudios.muzzle.bridge.Input;

public class InputHelper
{
	private static final boolean[] pressed = new boolean[1024];
	
	private InputHelper()
	{
	}
	
	public static boolean isKeyPressed(Applet applet, int code)
	{
		if (pressed[code])
		{
			boolean released = Input.keyReleased(applet, code);
			
			if (released)
			{
				pressed[code] = false;
			}
			
			return released;
		}
		
		if (Input.keyPressed(applet, code))
		{
			pressed[code] = true;
			return false;
		}
		
		return false;
	}
}
