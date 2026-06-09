package utils;

import org.newdawn.slick.*;
import org.newdawn.slick.font.effects.ColorEffect;

import java.util.HashMap;
import java.util.Map;

@Deprecated
public class TextFont
{
	private record BaseFont(UnicodeFont font, int fontSize) {}
	
	private static final int CACHED_FONTS = 2;
	private static final int INITIAL_FONT_SIZE_EXPONENT = 6; // Initial Font Size = 64 = 2^6 
	private static final int MAX_FONT_SIZE = (int)Math.pow(2, INITIAL_FONT_SIZE_EXPONENT + (CACHED_FONTS - 1));
	private static final int MIN_FONT_SIZE = (int)Math.pow(2, INITIAL_FONT_SIZE_EXPONENT);
	private static final int DEFAULT_FONT_SIZE = 18;

	private final String filepath;
	private final boolean bold;
	private final boolean italic;
	
	private final Map<Integer, BaseFont> baseFonts;
	private final BaseFont maxBaseFont;
	private final BaseFont defaultBaseFont;
	
	public TextFont(TextFont font)
	{
		this.baseFonts = font.baseFonts;
		this.maxBaseFont = font.maxBaseFont;
		this.defaultBaseFont = font.defaultBaseFont;
		this.filepath = font.filepath;
		this.bold = font.bold;
		this.italic = font.italic;
	}

	private TextFont(Map<Integer, BaseFont> fonts, BaseFont maxBaseFont, String filepath, boolean bold, boolean italic) throws SlickException
	{
		this.baseFonts = fonts;
		this.maxBaseFont = maxBaseFont;
		this.filepath = filepath;
		this.bold = bold;
		this.italic = italic;

		this.loadFontSize(DEFAULT_FONT_SIZE);
		this.defaultBaseFont = this.baseFonts.get(DEFAULT_FONT_SIZE);
	}

	public static TextFont fromFile(String filepath, boolean bold, boolean italic) throws SlickException
	{
		return fromFile(filepath, bold, italic, null);
	}
	
	public static TextFont fromFile(String filepath, boolean bold, boolean italic, int[] requiredSizes) throws SlickException
	{
		Map<Integer, BaseFont> fonts = new HashMap<>();
		
		for (int i = 0; i < CACHED_FONTS; i++)
		{
			int fontSize = (int)Math.pow(2, INITIAL_FONT_SIZE_EXPONENT + i);
			
			UnicodeFont font = new UnicodeFont(filepath, fontSize, bold, italic);
			font.getEffects().add(new ColorEffect(java.awt.Color.white));
			font.addAsciiGlyphs();
			font.loadGlyphs();
			
			fonts.put(fontSize, new BaseFont(font, fontSize));
		}
		
		TextFont textFont = new TextFont(fonts, fonts.get(MAX_FONT_SIZE), filepath, bold, italic);
		
		if (requiredSizes != null)
		{
			for (int size : requiredSizes)
			{
				textFont.loadFontSize(size);
			}
		}
		
		return textFont;
	}
	
	// This function is a very efficient way to round up to powers of 2 using bit manipulation
	// the normal way would be 2^(ceil(log2(n)) however using Math.pow, ceil, and log2 all together is a lot more expensive than
	// bit manipulation.
	private static int roundUpToNearestPowerOf2(int n)
	{
		if (n <= 1) return n;
		
		n--;
		n |= n >> 1;
		n |= n >> 2;
		n |= n >> 4;
		n |= n >> 8;
		n |= n >> 16;
		
		return n + 1;
	}
	
	private BaseFont getNearestFont(int size)
	{
		if (this.baseFonts.containsKey(size))
		{
			return this.baseFonts.get(size);
		}

		int nearestFontSize = Math.clamp(roundUpToNearestPowerOf2(size), MIN_FONT_SIZE, MAX_FONT_SIZE);
		return this.baseFonts.getOrDefault(nearestFontSize, this.maxBaseFont); // Default should never happen, but just in case default to the biggest font
	}
	
	public Font getExactFont(int size)
	{
		BaseFont baseFont = this.baseFonts.get(size);
		return baseFont != null ? baseFont.font : null;
	}
	
	public void loadFontSize(int size) throws SlickException
	{
		if (!this.baseFonts.containsKey(size))
		{
			UnicodeFont font = new UnicodeFont(this.filepath, size, this.bold, this.italic);
			font.getEffects().add(new ColorEffect(java.awt.Color.white));
			font.addAsciiGlyphs();
			font.loadGlyphs();
			
			this.baseFonts.put(size, new BaseFont(font, size));
		}
	}
	
	public void drawString(Graphics g, String text, float x, float y)
	{
		g.setFont(this.defaultBaseFont.font);
		g.drawString(text, x, y);
		g.resetFont();
	}

	public void drawString(Graphics g, String text, float x, float y, int size)
	{
		BaseFont baseFont = this.getNearestFont(size);
		float scale = (float)size / baseFont.fontSize;
		
		g.setFont(baseFont.font);
		g.scale(scale, scale);
		g.drawString(text, x / scale, y / scale);
		g.resetTransform();
		g.resetFont();
	}

	public void drawStringCentered(Graphics g, String text, float x, float y)
	{
		float halfWidth = this.defaultBaseFont.font.getWidth(text) / 2f;
		float halfHeight = this.defaultBaseFont.font.getHeight(text) / 2f;
		
		g.setFont(this.defaultBaseFont.font);
		g.drawString(text, x - halfWidth, y - halfHeight);
		g.resetFont();
	}

	public void drawStringCentered(Graphics g, String text, float x, float y, int size)
	{
		BaseFont baseFont = this.getNearestFont(size);
		Font font = baseFont.font;
		
		float scale = (float)size / baseFont.fontSize;
		float halfWidth = (font.getWidth(text) * scale) / 2f;
		float halfHeight = (font.getHeight(text) * scale) / 2f;

		g.setFont(font);
		g.scale(scale, scale);
		g.drawString(text, (x - halfWidth) / scale, (y - halfHeight) / scale);
		g.resetTransform();
		g.resetFont();
	}

	public void drawShadedString(Graphics g, String text, float x, float y, int shadowSize, Color shadowColor)
	{
		Color textColor = g.getColor();

		g.setFont(this.defaultBaseFont.font);
		g.setColor(shadowColor);
		g.drawString(text, x + shadowSize, y + shadowSize);
		g.setColor(textColor);
		g.drawString(text, x, y);
		g.resetFont();
	}

	public void drawShadedString(Graphics g, String text, float x, float y, int shadowSize)
	{
		this.drawShadedString(g, text, x, y, shadowSize, Color.black);
	}

	public void drawShadedString(Graphics g, String text, float x, float y, int size, int shadowSize, Color shadowColor)
	{
		BaseFont baseFont = this.getNearestFont(size);
		Color textColor = g.getColor();

		float scale = (float)size / baseFont.fontSize;
		float scaledShadowSize = shadowSize / scale;
		float transX = x / scale;
		float transY = y / scale;

		g.setFont(baseFont.font);
		g.scale(scale, scale);
		g.setColor(shadowColor);
		g.drawString(text, transX + scaledShadowSize, transY + scaledShadowSize);
		g.setColor(textColor);
		g.drawString(text, transX, transY);
		g.resetTransform();
		g.resetFont();
	}

	public void drawShadedString(Graphics g, String text, float x, float y, int size, int shadowSize)
	{
		this.drawShadedString(g, text, x, y, size, shadowSize, Color.black);
	}

	public void drawShadedStringCentered(Graphics g, String text, float x, float y, int shadowSize, Color shadowColor)
	{
		Color textColor = g.getColor();
		
		float transX = x - (this.defaultBaseFont.font.getWidth(text) / 2f);
		float transY = y - (this.defaultBaseFont.font.getHeight(text) / 2f);

		g.setFont(this.defaultBaseFont.font);
		g.setColor(shadowColor);
		g.drawString(text, transX + shadowSize, transY + shadowSize);
		g.setColor(textColor);
		g.drawString(text, transX , transY);
		g.resetFont();
	}

	public void drawShadedStringCentered(Graphics g, String text, float x, float y, int shadowSize)
	{
		this.drawShadedStringCentered(g, text, x, y, shadowSize, Color.black);
	}

	public void drawShadedStringCentered(Graphics g, String text, float x, float y, int size, int shadowSize, Color shadowColor)
	{
		BaseFont baseFont = this.getNearestFont(size);
		Font font = baseFont.font;
		Color textColor = g.getColor();

		float scale = (float)size / baseFont.fontSize;
		float transX = (x - ((font.getWidth(text) * scale) / 2f)) / scale;
		float transY = (y - ((font.getHeight(text) * scale) / 2f)) / scale;

		g.setFont(font);
		g.scale(scale, scale);
		g.setColor(shadowColor);
		g.drawString(text, transX + shadowSize, transY + shadowSize);
		g.setColor(textColor);
		g.drawString(text, transX, transY);
		g.resetTransform();
		g.resetFont();
	}

	public void drawShadedStringCentered(Graphics g, String text, float x, float y, int size, int shadowSize)
	{
		this.drawShadedStringCentered(g, text, x, y, size, shadowSize, Color.black);
	}
	
	public float getTextWidth(String text, int size)
	{
		BaseFont baseFont = this.getNearestFont(size);
		return baseFont.font.getWidth(text) * ((float)size / baseFont.fontSize);
	}
}