package utils;

import org.newdawn.slick.Image;

@Deprecated
public class ImageDrawer
{
	public static void drawImageCentered(Image image, float x, float y, float scale)
	{
		float halfWidth = (image.getWidth() * scale) / 2;
		float halfHeight = (image.getHeight() * scale) / 2;
		image.draw(x - halfWidth, y - halfHeight, scale);
	}
	
	public static float getScaledImageWidth(Image image, float scale)
	{
		return image.getWidth() * scale;
	}
	
	public static float getScaledImageHeight(Image image, float scale)
	{
		return image.getHeight() * scale;
	}
}