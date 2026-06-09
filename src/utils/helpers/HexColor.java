package utils.helpers;

import org.newdawn.slick.Color;

public class HexColor
{
	public static int packColor(int r, int g, int b, int a)
	{
		return (r << 24) | (g << 16) | (b << 8) | a;
	}
	
	public static int redFromHex(int hex)
	{
		return (hex >> 24) & 0xFF;
	}
	
	public static int greenFromHex(int hex)
	{
		return (hex >> 16) & 0xFF;
	}
	
	public static int blueFromHex(int hex)
	{
		return (hex >> 8) & 0xFF;
	}
	
	public static int alphaFromHex(int hex)
	{
		return hex & 0xFF;
	}
	
	public static Color colorFromHex(int hex)
	{
		return new Color(redFromHex(hex), greenFromHex(hex), blueFromHex(hex), alphaFromHex(hex));
	}
}