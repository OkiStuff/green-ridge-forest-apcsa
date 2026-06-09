package utils.muzzle;

import dev.pikostudios.muzzle.bridge.Applet;
import dev.pikostudios.muzzle.bridge.Rectangle;
import dev.pikostudios.muzzle.bridge.Tint;

@Deprecated
public class Line
{
	public static void draw(Applet applet, float x1, float y1, float y2, Tint tint)
	{
		Rectangle.draw(applet, x1, y1, 1, y2 - y1, tint);
	}
}